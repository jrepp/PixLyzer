import os
import subprocess
import urllib.request
import zipfile
from enum import Enum
from pathlib import Path

import ujson

DOWNLOAD_UNTIL_VERSION = "1.14.4-pre7"
SKIP_VERSIONS = ["19w35a", "19w34a"]
HASH_FOLDER = os.path.abspath("data/hash/") + "/"
ASSETS_HASH_INDEX_FILE = os.path.abspath("data/index")
OUT_FOLDER = os.path.abspath("data/version/") + "/"
LOGS_FOLDER = os.path.abspath("data/logs/") + "/"
DATA_FOLDER = os.path.abspath("data/data/") + "/"

MC_REMAPPER_EXECUTABLE = "/home/moritz/Games/Minecraft/MC-Remapper/build/install/MC-Remapper/bin/MC-Remapper"
JAVA_PATH = "/usr/lib/jvm/java-8-openjdk-amd64/bin/java"
ADDITIONAL_CLASSPATH = "/home/moritz/kotlin-stdlib-1.4.30.jar"

VERSION_MANIFEST_URL = "https://launchermeta.mojang.com/mc/game/version_manifest.json"

failedVersionIds = []
partlyFailedVersionIds = []

print("Starting PixLyzer generator")
print("Downloading version manifest")
VERSION_MANIFEST = ujson.loads(urllib.request.urlopen(VERSION_MANIFEST_URL).read().decode("utf-8"))

rawExecutionMode = input("Enter execution mode (generate, cherry-pick, generate-start-at) [generate]: ")


class ExecutionModes(Enum):
    GENERATE = 0
    GENERATE_START_WITH = 1
    CHERRY_PICK = 2


executionMode = ExecutionModes.GENERATE


def searchVersion(versionId):
    global VERSION_MANIFEST
    for version in VERSION_MANIFEST["versions"]:
        if version["id"] == versionId:
            return version
    raise Exception("Unknown version: %s" % versionId)


class CherryPickOperators(Enum):
    EQUALS = 0
    LESS = 1
    GREATER = 2


cherryPickCommit = ""
versionToCherryPick = ""
cherryPickOperator = CherryPickOperators.EQUALS

startWithVersion = ""


def detectExecutionMode():
    global executionMode, cherryPickCommit, versionToCherryPick, cherryPickOperator, startWithVersion
    if rawExecutionMode == "generate" or rawExecutionMode == "":
        executionMode = ExecutionModes.GENERATE
    elif rawExecutionMode == "generate-start-at":
        executionMode = ExecutionModes.GENERATE_START_WITH
        startWithVersion = input("Enter version to start with: ")
        searchVersion(startWithVersion)
    elif rawExecutionMode == "cherry-pick":
        executionMode = ExecutionModes.CHERRY_PICK
        cherryPickCommit = input("Enter commit to cherry-pick: ")
        versionToCherryPick = input("Enter versions to cherry-pick (<1.15.2, ...): ")
        if versionToCherryPick.startswith("<"):
            cherryPickOperator = CherryPickOperators.LESS
            versionToCherryPick = versionToCherryPick = versionToCherryPick[1:]
        elif versionToCherryPick.startswith(">"):
            cherryPickOperator = CherryPickOperators.GREATER
            versionToCherryPick = versionToCherryPick = versionToCherryPick[1:]
        searchVersion(versionToCherryPick)

    else:
        print("Unknown execution mode: %s" % rawExecutionMode)
        exit(2)


detectExecutionMode()


def runAndWait(command):
    process = subprocess.Popen(command, cwd=r'../', shell=True, stdout=subprocess.PIPE, stderr=subprocess.PIPE)
    exitCode = process.wait()
    if exitCode != 0:
        print(process.stdout.read().decode('utf-8'))
        print(process.stderr.read().decode('utf-8'))
    return exitCode


def getVersionJson(version):
    # check cache
    global DATA_FOLDER
    path = DATA_FOLDER + version["id"] + "/" + version["id"] + ".json"
    if not os.path.isfile(path):
        # download
        print("Debug: Downloading %s.json" % version["id"])
        Path(path).parent.mkdir(parents=True, exist_ok=True)
        urllib.request.urlretrieve(version["url"], path)

    return ujson.load(open(path))


def checkDeobfuscatedJar(jarBasePath, jarType, version, versionJson):
    jarPath = jarBasePath + jarType + ".jar"

    if not os.path.isfile(jarPath):
        mojangJarPath = jarBasePath + jarType + "_mojang.jar"
        if not os.path.isfile(mojangJarPath):
            print("Downloading mojang %s jar for %s" % (jarType, version["id"]))
            urllib.request.urlretrieve(versionJson["downloads"][jarType]["url"], mojangJarPath)

        mojangMappingsPath = jarBasePath + jarType + "_mappings.txt"
        if not os.path.isfile(mojangMappingsPath):
            print("Downloading mojang %s mappings for %s" % (jarType, version["id"]))
            urllib.request.urlretrieve(versionJson["downloads"][jarType + "_mappings"]["url"], mojangMappingsPath)

        # deobfuscate
        print("Deobfuscating %s jar for %s" % (jarType, version["id"]))
        global MC_REMAPPER_EXECUTABLE

        deobfuscateProcess = subprocess.Popen('%s \"%s\" \"%s\" --output-name \"%s\"' % (MC_REMAPPER_EXECUTABLE, mojangJarPath, mojangMappingsPath, jarPath), cwd=r'.', shell=True, stdout=subprocess.PIPE, stderr=subprocess.PIPE)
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
            zipIn = zipfile.ZipFile(jarPath, 'r')
            zipOut = zipfile.ZipFile(jarPath + ".tmp", 'w')
            for item in zipIn.infolist():
                buffer = zipIn.read(item.filename)
                if not item.filename.startswith("META-INF"):
                    zipOut.writestr(item, buffer)

            zipOut.close()
            zipIn.close()

            os.remove(jarPath)
            os.rename(jarPath + ".tmp", jarPath)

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


stopCherryPicking = cherryPickOperator == CherryPickOperators.LESS

startWorking = executionMode == ExecutionModes.GENERATE

for version in VERSION_MANIFEST["versions"]:
    if executionMode == ExecutionModes.CHERRY_PICK:
        if version["id"] == versionToCherryPick:
            startWorking = True
    elif executionMode == ExecutionModes.GENERATE_START_WITH:
        if version["id"] == startWithVersion:
            startWorking = True

    if not startWorking:
        continue

    if version["id"] in SKIP_VERSIONS:
        print("Skipping %s" % version["id"])
        continue

    if cherryPickOperator == CherryPickOperators.GREATER:
        if version["id"] == versionToCherryPick:
            stopCherryPicking = True
            print("Stop cherry picking.")
    elif cherryPickOperator == CherryPickOperators.LESS:
        if version["id"] == versionToCherryPick:
            stopCherryPicking = False
            print("Start cherry picking.")

    if version["id"] == DOWNLOAD_UNTIL_VERSION:
        print("Breaking at %s" % version["id"])
        break

    versionJson = getVersionJson(version)

    checkDeobfuscatedJars(version, versionJson)

    # checkout correct branch, add jars to maven, build and run in maven
    if runAndWait('git checkout version-%s' % version["id"].replace(" ", "-")) != 0:
        print("WARN: No branch not found (%s). Skipping this version" % version["id"].replace(" ", "-"))
        continue

    if executionMode == ExecutionModes.CHERRY_PICK and not stopCherryPicking:
        print("Cherry-picking commit %s for %s" % (cherryPickCommit, version["id"]))
        if runAndWait("git cherry-pick --strategy=recursive -X theirs %s" % cherryPickCommit) != 0:
            print("Failed to cherry-pick commit %s for %s" % (cherryPickCommit, version["id"]))
            break

    # build
    if runAndWait('mvn clean verify') != 0:
        print("Can not compile for %s" % version["id"])
        break

    # execute
    if runAndWait("%s -classpath \"%s:%s:%s:%s\" de.bixilon.pixlyzer.PixLyzer %s %s %s" % (JAVA_PATH, ADDITIONAL_CLASSPATH, DATA_FOLDER + version["id"] + "/" + version["id"] + "_client.jar", DATA_FOLDER + version["id"] + "/" + version["id"] + "_server.jar", "target/classes", OUT_FOLDER + version["id"], HASH_FOLDER, ASSETS_HASH_INDEX_FILE)) != 0:
        print("PixLyzer did not run successfully for %s" % version["id"])
        break

    print("Done generating %s" % version["id"])

runAndWait('git checkout master')

print("Done with downloading and generating all data")
