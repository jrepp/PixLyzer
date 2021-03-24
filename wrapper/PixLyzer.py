import os
import subprocess
import urllib.request
from datetime import datetime
from pathlib import Path

import ujson

# ToDo: "19w35a", "19w34a", "19w11b", "19w11a", "19w09a", "19w08b", "19w08a", "19w07a", "19w06a", "19w05a", "19w04b", "19w04a", "19w03c", "19w03b", "19w03a", "19w02a", "18w50a", "18w49a", "18w48b" "18w48a", "18w47b", "18w47a", "18w46a", "18w45a", "18w44a", "18w43c", "18w43b"
VERSIONS_DO_GENERATE = ["1.14.4-pre7", "1.14.4-pre6", "1.14.4-pre5", "1.14.4-pre4", "1.14.4-pre3", "1.14.4-pre2", "1.14.4-pre1", "1.14.3", "1.14.3", "1.14.3-pre4",
                        "1.14.3-pre3", "1.14.3-pre2", "1.14.3-pre1", "1.14.2", "1.14.2 Pre-Release 4", "1.14.2 Pre-Release 3", "1.14.2 Pre-Release 2", "1.14.2 Pre-Release 1", "1.14.1",
                        "1.14.1 Pre-Release 2", "1.14.1 Pre-Release 1", "1.14", "1.14 Pre-Release 5", "1.14 Pre-Release 4", "1.14 Pre-Release 3", "1.14 Pre-Release 2", "1.14 Pre-Release 1",
                        "19w14b", "19w14a", "3D Shareware v1.34", "19w13b", "19w13a", "19w12b", "19w12a"]

HASH_FOLDER = os.path.abspath("data/hash/") + "/"
ASSETS_HASH_INDEX_FILE = os.path.abspath("data/index")
OUT_FOLDER = os.path.abspath("data/version/") + "/"
DATA_FOLDER = os.path.abspath("data/data/") + "/"

JAVA_PATH = "/usr/lib/jvm/graalvm-ce-java8-21.0.0.2//bin/java"
ADDITIONAL_CLASSPATH = "/home/moritz/kotlin-stdlib-1.4.30.jar:/home/moritz/Games/Minecraft/PixLyzer/wrapper/data/objenesis-tck-3.1.jar"

VERSION_MANIFEST_URL = "https://launchermeta.mojang.com/mc/game/version_manifest.json"

COMPILE_VERSION = "19w35a"

failedVersionIds = []
partlyFailedVersionIds = []

print("Starting PixLyzer-yarn generator")
print("Downloading version manifest")
VERSION_MANIFEST = ujson.loads(urllib.request.urlopen(VERSION_MANIFEST_URL).read().decode("utf-8"))


def searchVersion(versionId):
    global VERSION_MANIFEST
    for versionEntry in VERSION_MANIFEST["versions"]:
        if versionEntry["id"] == versionId:
            return versionEntry
    raise Exception("Unknown version: %s" % versionId)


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
    path = DATA_FOLDER + versionId + "_yarn/" + versionId + ".json"
    if not os.path.isfile(path):
        # download
        print("Debug: Downloading %s.json" % versionEntry["id"])
        Path(path).parent.mkdir(parents=True, exist_ok=True)
        urllib.request.urlretrieve(versionEntry["url"], path)

    return ujson.load(open(path))


def checkServerJar(jarBasePath, version, versionJson):
    jarPath = jarBasePath + ".jar"

    if not os.path.isfile(jarPath):
        mojangJarPath = jarBasePath + "_server_mojang.jar"
        if not os.path.isfile(mojangJarPath):
            print("Downloading mojang server jar for %s" % (version["id"]))
            urllib.request.urlretrieve(versionJson["downloads"]["server"]["url"], mojangJarPath + ".tmp")
            os.rename(mojangJarPath + ".tmp", mojangJarPath)


def checkDeobfuscatedClientJar(jarBasePath, version, versionJson):
    yarnJarPath = jarBasePath + "-named.jar"
    if not os.path.isfile(yarnJarPath):
        raise Exception("Yarn jar does not exist for %s. You must generate it first!" % version["id"])


def checkJars(version, versionJson):
    global DATA_FOLDER
    jarBasePath = DATA_FOLDER + version["id"] + "_yarn/" + version["id"]
    checkDeobfuscatedClientJar(jarBasePath, version, versionJson)
    checkServerJar(jarBasePath, version, versionJson)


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

    checkJars(compileVersion, getVersionJson(compileVersion))
    if runAndWait('mvn clean verify') != 0:
        raise Exception("Can not compile PixLyzer")
    print("PixLyzer is now compiled")


compilePixLyzer()

for version in VERSION_MANIFEST["versions"]:
    if version["id"] not in VERSIONS_DO_GENERATE:
        continue

    versionJson = getVersionJson(version)

    checkJars(version, versionJson)

    versionStartTime = datetime.now()
    print("Generating data for %s" % version["id"])
    # execute
    if runAndWait("%s -classpath \"%s:%s:%s:%s\" de.bixilon.pixlyzer.PixLyzer \"%s\" \"%s\" \"%s\"" % (JAVA_PATH, ADDITIONAL_CLASSPATH, DATA_FOLDER + version["id"] + "_yarn/" + version["id"] + "-named.jar", DATA_FOLDER + version["id"] + "_yarn/" + version["id"] + "_server_mojang.jar", "target/classes", OUT_FOLDER + version["id"], HASH_FOLDER, ASSETS_HASH_INDEX_FILE)) != 0:
        print("PixLyzer did not run successfully for %s" % version["id"])
        break

    print("Done generating %s in %s" % (version["id"], (datetime.now() - versionStartTime)))

print("Done with downloading and generating all data")
