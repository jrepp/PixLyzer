import os
import subprocess
import urllib.request
import zipfile
from datetime import datetime
from pathlib import Path

import ujson

DOWNLOAD_UNTIL_VERSION = "1.14.4-pre7"
SKIP_VERSIONS = ["19w35a", "19w34a"]
HASH_FOLDER = os.path.abspath("data/hash/") + "/"
ASSETS_HASH_INDEX_FILE = os.path.abspath("data/index")
OUT_FOLDER = os.path.abspath("data/version/") + "/"
DATA_FOLDER = os.path.abspath("data/data/") + "/"

MC_REMAPPER_EXECUTABLE = "/home/moritz/Games/Minecraft/MC-Remapper/build/install/MC-Remapper/bin/MC-Remapper"
JAVA_PATH = "/usr/lib/jvm/graalvm-ce-java11-21.0.0.2/bin/java"
ADDITIONAL_CLASSPATH = "/home/moritz/kotlin-stdlib-1.4.30.jar:/home/moritz/Games/Minecraft/PixLyzer/wrapper/data/objenesis-tck-3.1.jar"

VERSION_MANIFEST_URL = "https://launchermeta.mojang.com/mc/game/version_manifest.json"

COMPILE_VERSION = "21w08a"

failedVersionIds = []
partlyFailedVersionIds = []

print("Starting PixLyzer generator")
print("Downloading version manifest")
VERSION_MANIFEST = ujson.loads(urllib.request.urlopen(VERSION_MANIFEST_URL).read().decode("utf-8"))


def searchVersion(versionId):
    global VERSION_MANIFEST
    for versionEntry in VERSION_MANIFEST["versions"]:
        if versionEntry["id"] == versionId:
            return versionEntry
    raise Exception("Unknown version: %s" % versionId)


startWithVersion = input("Enter version to start with: ")
if startWithVersion == "":
    startWithVersion = VERSION_MANIFEST["versions"][0]["id"]
    print("No version provided, starting with %s" % startWithVersion)
searchVersion(startWithVersion)


def runAndWait(command):
    process = subprocess.Popen(command, cwd=r'../', shell=True, stdout=subprocess.PIPE, stderr=subprocess.PIPE)
    exitCode = process.wait()
    if exitCode != 0:
        print(process.stdout.read().decode('utf-8'))
        print(process.stderr.read().decode('utf-8'))
    return exitCode


def getVersionJson(versionEntry):
    # check cache
    global DATA_FOLDER
    versionId = versionEntry["id"]
    path = DATA_FOLDER + versionId + "/" + versionId + ".json"
    if not os.path.isfile(path):
        # download
        print("Debug: Downloading %s.json" % versionEntry["id"])
        Path(path).parent.mkdir(parents=True, exist_ok=True)
        urllib.request.urlretrieve(versionEntry["url"], path)

    return ujson.load(open(path))


def checkDeobfuscatedJar(jarBasePath, jarType, version, versionJson):
    jarPath = jarBasePath + jarType + ".jar"

    if not os.path.isfile(jarPath):
        mojangJarPath = jarBasePath + jarType + "_mojang.jar"
        if not os.path.isfile(mojangJarPath):
            print("Downloading mojang %s jar for %s" % (jarType, version["id"]))
            urllib.request.urlretrieve(versionJson["downloads"][jarType]["url"], mojangJarPath + ".tmp")
            os.rename(mojangJarPath + ".tmp", mojangJarPath)

        mojangMappingsPath = jarBasePath + jarType + "_mappings.txt"
        if not os.path.isfile(mojangMappingsPath):
            print("Downloading mojang %s mappings for %s" % (jarType, version["id"]))
            urllib.request.urlretrieve(versionJson["downloads"][jarType + "_mappings"]["url"], mojangMappingsPath + ".tmp")
            os.rename(mojangMappingsPath + ".tmp", mojangMappingsPath)

        # deobfuscate
        print("Deobfuscating %s jar for %s" % (jarType, version["id"]))
        global MC_REMAPPER_EXECUTABLE

        deobfuscateProcess = subprocess.Popen('%s \"%s\" \"%s\" --output-name \"%s\"' % (MC_REMAPPER_EXECUTABLE, mojangJarPath, mojangMappingsPath, jarPath + ".tmp"), cwd=r'.', shell=True, stdout=subprocess.PIPE, stderr=subprocess.PIPE)
        exitCode = deobfuscateProcess.wait()
        if exitCode != 0:
            print("Could not deobfuscate %s jar for %s" % (jarType, version["id"]))
            print()
            print(deobfuscateProcess.stdout.read().decode('utf-8'))
            print(deobfuscateProcess.stderr.read().decode('utf-8'))
            exit(5)
        else:
            # delete mojang jars
            print("Deleting META-INF folder")
            zipIn = zipfile.ZipFile(jarPath + ".tmp", 'r')
            zipOut = zipfile.ZipFile(jarPath + ".tmp2", 'w')
            for item in zipIn.infolist():
                buffer = zipIn.read(item.filename)
                if not item.filename.startswith("META-INF"):
                    zipOut.writestr(item, buffer)

            zipOut.close()
            zipIn.close()

            os.remove(jarPath + ".tmp")
            os.rename(jarPath + ".tmp2", jarPath)

            print("Deleting %s jar and mappings for %s" % (jarType, version["id"]))
            os.remove(mojangJarPath)
            os.remove(mojangMappingsPath)


def checkDeobfuscatedJars(version, versionJson):
    global DATA_FOLDER
    jarBasePath = DATA_FOLDER + version["id"] + "/" + version["id"] + "_"
    checkDeobfuscatedJar(jarBasePath, "client", version, versionJson)
    checkDeobfuscatedJar(jarBasePath, "server", version, versionJson)


def replaceInFile(file, search, replace):
    with open(file, "rt") as fin:
        with open(file, "wt") as fout:
            for line in fin:
                fout.write(line.replace(search, replace))


def compilePixLyzer():
    print("Compiling PixLyzer...")
    compileVersion = {}
    # TODO WTF
    searched = searchVersion(COMPILE_VERSION)
    for versionEntry in searched:
        compileVersion[versionEntry] = searched[versionEntry]

    checkDeobfuscatedJars(compileVersion, getVersionJson(compileVersion))
    if runAndWait('mvn clean verify') != 0:
        raise Exception("Can not compile PixLyzer")
    print("PixLyzer is now compiled")


compilePixLyzer()

startWorking = False

for version in VERSION_MANIFEST["versions"]:
    if version["id"] == startWithVersion:
        startWorking = True

    if not startWorking:
        continue

    if version["id"] in SKIP_VERSIONS:
        print("Skipping %s" % version["id"])
        continue

    if version["id"] == DOWNLOAD_UNTIL_VERSION:
        print("Breaking at %s" % version["id"])
        break

    versionJson = getVersionJson(version)

    checkDeobfuscatedJars(version, versionJson)

    versionStartTime = datetime.now()
    print("Generating data for %s" % version["id"])
    # execute
    if runAndWait("%s -classpath \"%s:%s:%s:%s\" de.bixilon.pixlyzer.PixLyzer %s %s %s" % (JAVA_PATH, ADDITIONAL_CLASSPATH, DATA_FOLDER + version["id"] + "/" + version["id"] + "_client.jar", DATA_FOLDER + version["id"] + "/" + version["id"] + "_server.jar", "target/classes", OUT_FOLDER + version["id"], HASH_FOLDER, ASSETS_HASH_INDEX_FILE)) != 0:
        print("PixLyzer did not run successfully for %s" % version["id"])
        break

    print("Done generating %s in %s" % (version["id"], (datetime.now() - versionStartTime)))

print("Done with downloading and generating all data")
