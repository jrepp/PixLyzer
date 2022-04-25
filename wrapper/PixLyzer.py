import os
import shutil
import subprocess
import sys
import urllib.request
import zipfile
from datetime import datetime
from pathlib import Path

import minecraft_launcher_lib
import ujson

# ToDo: "19w11b", "19w11a", "19w09a", "19w08b", "19w08a", "19w07a", "19w06a", "19w05a", "19w04b", "19w04a", "19w03c", "19w03b", "19w03a", "19w02a", "18w50a", "18w49a", "18w48b" "18w48a", "18w47b", "18w47a", "18w46a", "18w45a", "18w44a", "18w43c", "18w43b"

DOWNLOAD_UNTIL_VERSION = "18w43b"
SKIP_VERSIONS = ["1.14.2 Pre-Release 1"]

HASH_FOLDER = os.path.abspath("data/hash/") + "/"
JSON_ASSETS_HASH_INDEX_FILE = os.path.abspath("data/json_index")
MBF_ASSETS_HASH_INDEX_FILE = os.path.abspath("data/mbf_index")
OUT_FOLDER = os.path.abspath("data/version/") + "/"
DATA_FOLDER = os.path.abspath("data/data/") + "/"
DEPENDENCIES_FOLDER = DATA_FOLDER + "dependencies/"

if not os.path.isdir(DATA_FOLDER):
    os.mkdir(DATA_FOLDER)

JAVA_PATH = "java"
TINY_REMAPPER_DOWNLOAD_PATH = "https://maven.fabricmc.net/net/fabricmc/tiny-remapper/0.7.0/tiny-remapper-0.7.0-fat.jar"
TINY_REMAPPER_PATH = DATA_FOLDER + "tiny-remapper-0.7.0-fat.jar"

OBJENSIS_PATH = DATA_FOLDER + "objenesis-tck-3.2.jar"
OBJENSIS_DOWNLOAD_PATH = "https://repo1.maven.org/maven2/org/objenesis/objenesis/3.2/objenesis-3.2.jar"

KOTLIN_STD_LIB_PATH = DATA_FOLDER + "kotlin-stdlib-1.6.21.jar"
KOTLIN_STD_LIB_DOWNLOAD_PATH = "https://repo1.maven.org/maven2/org/jetbrains/kotlin/kotlin-stdlib/1.6.21/kotlin-stdlib-1.6.21.jar"

JACKSON_CORE_LIB_PATH = DATA_FOLDER + "jackson-core-1.13.2.jar"
JACKSON_CORE_LIB_DOWNLOAD_PATH = "https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-core/2.13.2/jackson-core-2.13.2.jar"
JACKSON_DATABIND_LIB_PATH = DATA_FOLDER + "jackson-databind-1.13.2.2.jar"
JACKSON_DATABIND_LIB_DOWNLOAD_PATH = "https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-databind/2.13.2.2/jackson-databind-2.13.2.2.jar"
JACKSON_ANNOTATIONS_LIB_PATH = DATA_FOLDER + "jackson-annotations-1.13.2.jar"
JACKSON_ANNOTATIONS_LIB_DOWNLOAD_PATH = "https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-annotations/2.13.2/jackson-annotations-2.13.2.jar"

ZSTD_LIB_PATH = DATA_FOLDER + "zstd-jni-1.5.0-2.jar"
ZSDT_LIB_DOWNLOAD_PATH = "https://repo1.maven.org/maven2/com/github/luben/zstd-jni/1.5.0-2/zstd-jni-1.5.0-2.jar"

MBF_KOTLIN_LIB_PATH = DATA_FOLDER + "mbf-kotlin-cc331b8c.jar"
MBF_KOTLIN_LIB_DOWNLOAD_PATH = "https://jitpack.io/com/gitlab/Bixilon/mbf-kotlin/cc331b8c/mbf-kotlin-cc331b8c.jar"

ADDITIONAL_CLASSPATH = KOTLIN_STD_LIB_PATH + ":" + OBJENSIS_PATH + ":" + JACKSON_CORE_LIB_PATH + ":" + JACKSON_DATABIND_LIB_PATH + ":" + JACKSON_ANNOTATIONS_LIB_PATH + ":" + ZSTD_LIB_PATH + ":" + MBF_KOTLIN_LIB_PATH

VERSION_MANIFEST_URL = "https://launchermeta.mojang.com/mc/game/version_manifest.json"
YARN_MANIFEST_URL = "https://maven.fabricmc.net/net/fabricmc/yarn/versions.json"

TINY_MAPPINGS_BASE_URL = "https://maven.fabricmc.net/net/fabricmc/yarn/"
INTERMEDIARY_BASE_URL = "https://maven.fabricmc.net/net/fabricmc/intermediary/"

COMPILE_VERSION = "22w16b"

MAJOR_VERSIONS = [COMPILE_VERSION, "1.18.2", "1.17.1", "1.16.5", "1.15.2", "1.14.4"]

failedVersionIds = []
partlyFailedVersionIds = []

DOWNLOAD_AND_MAP_ONLY_MODE = False  # Used for mappings, then building (in ci pipelines)
ONLY_VERSION_TO_DO = ""
DONT_COMPILE = False
ONLY_MAJOR_VERSIONS = False

if "--only-map" in sys.argv:
    DOWNLOAD_AND_MAP_ONLY_MODE = True
if "--dont-compile" in sys.argv:
    DONT_COMPILE = True

for arg in sys.argv:
    if arg.startswith("--only-version="):
        ONLY_VERSION_TO_DO = arg[len("--only-version="):]

if ONLY_VERSION_TO_DO == "":
    if "--major-only" in sys.argv:
        ONLY_MAJOR_VERSIONS = True

print("Starting PixLyzer-yarn generator")
print("Settings: ")
print("  Only map:      %s" % DOWNLOAD_AND_MAP_ONLY_MODE)
print("  Only version:  %s" % ONLY_VERSION_TO_DO)
print("  Don't compile: %s" % DONT_COMPILE)
print("Downloading version manifest")
VERSION_MANIFEST = ujson.loads(urllib.request.urlopen(VERSION_MANIFEST_URL).read().decode("utf-8"))

YARN_MANIFEST = ujson.loads(urllib.request.urlopen(YARN_MANIFEST_URL).read().decode("utf-8"))


def searchVersion(versionId):
    global VERSION_MANIFEST
    for versionEntry in VERSION_MANIFEST["versions"]:
        if versionEntry["id"] == versionId:
            return versionEntry
    raise Exception("Unknown version: %s" % versionId)


startWithVersion = VERSION_MANIFEST["versions"][0]["id"]
if ONLY_VERSION_TO_DO == "" and not ONLY_MAJOR_VERSIONS:
    startWithVersion = input("Enter version to start with: ")
    if startWithVersion == "":
        startWithVersion = VERSION_MANIFEST["versions"][0]["id"]
        print("No version provided, starting with %s" % startWithVersion)

searchVersion(startWithVersion)


def runAndWait(command):
    process = subprocess.Popen(command, cwd=r'../', shell=True)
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

    json = ujson.load(open(path))

    del json["arguments"]
    del json["logging"]

    return json


def checkFile(filename, url, versionId):
    if not os.path.isfile(filename):
        print("Downloading %s for  %s" % (filename, versionId))
        urllib.request.urlretrieve(url.replace(" ", "%20"), filename + ".tmp")
        os.rename(filename + ".tmp", filename)


def checkTinyMappings(path, url, version):
    if os.path.isfile(path):
        return
    checkFile(path + ".jar", url, version)

    with zipfile.ZipFile(path + ".jar") as zipFile:
        with zipFile.open('mappings/mappings.tiny') as mappingsEntry, open(path, 'wb') as outFile:
            shutil.copyfileobj(mappingsEntry, outFile)
    os.remove(path + ".jar")


def mapJar(inputFile, outputFile, mappings, mapFrom, mapTo):
    runAndWait(
        JAVA_PATH + " -jar " + TINY_REMAPPER_PATH +
        " \"" + inputFile + "\"" +
        " \"" + outputFile + "\"" +
        " \"" + mappings + "\"" +
        " \"" + mapFrom + "\"" +
        " \"" + mapTo + "\"" +
        " --renameinvalidlocals --rebuildsourcefilenames --resolvemissing --fixpackageaccess --checkpackageaccess"
    )
    print("Done")


def checkDeobfuscatedClientJar(jarBasePath, version, versionJson):
    exhibitionismJarPath = jarBasePath + "-exhibitionism.jar"
    if not os.path.isfile(exhibitionismJarPath):
        yarnJarPath = jarBasePath + "-named.jar"
        if not os.path.isfile(yarnJarPath):
            clientJarPath = jarBasePath + "_client.jar"

            intermediaryMappedJarPath = jarBasePath + "_intermediary.jar"
            if not os.path.isfile(intermediaryMappedJarPath):
                checkFile(clientJarPath, versionJson["downloads"]["client"]["url"], version["id"])
                intermediaryMappingsPath = jarBasePath + "_intermediary.tiny"
                checkTinyMappings(intermediaryMappingsPath, INTERMEDIARY_BASE_URL + version["id"] + "/intermediary-" + version["id"] + "-v2.jar", version["id"])

                print("Mapping intermediary jar for %s" % (version["id"]))
                mapJar(
                    inputFile=clientJarPath,
                    outputFile=intermediaryMappedJarPath,
                    mappings=intermediaryMappingsPath,
                    mapFrom="official",
                    mapTo="intermediary",
                )
                os.remove(clientJarPath)
                os.remove(intermediaryMappingsPath)

            yarnMappingsPath = jarBasePath + "_yarn.tiny"
            buildName = version["id"] + "+build." + str(YARN_MANIFEST[version["id"]][-1])
            checkTinyMappings(yarnMappingsPath, TINY_MAPPINGS_BASE_URL + buildName + "/yarn-" + buildName + "-v2.jar", version["id"])

            print("Mapping named jar for %s" % (version["id"]))
            mapJar(
                inputFile=intermediaryMappedJarPath,
                outputFile=yarnJarPath,
                mappings=yarnMappingsPath,
                mapFrom="intermediary",
                mapTo="named",
            )

            os.remove(intermediaryMappedJarPath)
            os.remove(yarnMappingsPath)

        if not os.path.isfile(jarBasePath + "-exhibitionism.jar"):
            if not os.path.isfile("exhibitionism.jar"):
                raise Exception("Can not find exhibitionism.jar!")

            runAndWait("java -cp \"./wrapper/exhibitionism.jar\" kr.heartpattern.exhibitionism.AppKt --input \"%s\" --output \"%s\" --parallel 8" % (yarnJarPath, exhibitionismJarPath + ".tmp"))
            os.rename(exhibitionismJarPath + ".tmp", exhibitionismJarPath)
            os.remove(yarnJarPath)


def checkJars(version, versionJson):
    global DATA_FOLDER
    jarBasePath = DATA_FOLDER + version["id"] + "_yarn/" + version["id"]
    checkDeobfuscatedClientJar(jarBasePath, version, versionJson)


def replaceInFile(file, search, replace):
    with open(file, "rt") as fin:
        with open(file, "wt") as fout:
            for line in fin:
                fout.write(line.replace(search, replace))


def compilePixLyzer():
    global DONT_COMPILE
    if DONT_COMPILE:
        return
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


print("Checking libraries...")

checkFile(filename=TINY_REMAPPER_PATH, url=TINY_REMAPPER_DOWNLOAD_PATH, versionId="libraries")
checkFile(filename=OBJENSIS_PATH, url=OBJENSIS_DOWNLOAD_PATH, versionId="libraries")
checkFile(filename=KOTLIN_STD_LIB_PATH, url=KOTLIN_STD_LIB_DOWNLOAD_PATH, versionId="libraries")
checkFile(filename=JACKSON_CORE_LIB_PATH, url=JACKSON_CORE_LIB_DOWNLOAD_PATH, versionId="libraries")
checkFile(filename=JACKSON_DATABIND_LIB_PATH, url=JACKSON_DATABIND_LIB_DOWNLOAD_PATH, versionId="libraries")
checkFile(filename=JACKSON_ANNOTATIONS_LIB_PATH, url=JACKSON_ANNOTATIONS_LIB_DOWNLOAD_PATH, versionId="libraries")
checkFile(filename=ZSTD_LIB_PATH, url=ZSDT_LIB_DOWNLOAD_PATH, versionId="libraries")
checkFile(filename=MBF_KOTLIN_LIB_PATH, url=MBF_KOTLIN_LIB_DOWNLOAD_PATH, versionId="libraries")

compilePixLyzer()

startWorking = False

for version in VERSION_MANIFEST["versions"]:
    if ONLY_VERSION_TO_DO != "":
        if version["id"] == ONLY_VERSION_TO_DO:
            startWorking = True
        else:
            continue

    if version["id"] == startWithVersion:
        startWorking = True
    if not startWorking:
        continue

    if ONLY_MAJOR_VERSIONS:
        if version["id"] not in MAJOR_VERSIONS:
            continue

    if version["id"] in SKIP_VERSIONS:
        print("Skipping %s" % version["id"])
        continue

    if version["id"] == DOWNLOAD_UNTIL_VERSION:
        print("Breaking at %s" % version["id"])
        break

    versionJson = getVersionJson(version)

    checkJars(version, versionJson)
    minecraft_launcher_lib.install.install_libraries(versionJson, DEPENDENCIES_FOLDER, {})

    if DOWNLOAD_AND_MAP_ONLY_MODE:
        break

    versionStartTime = datetime.now()
    print("Generating data for %s" % version["id"])

    classpath = minecraft_launcher_lib.command.get_libraries(versionJson, DEPENDENCIES_FOLDER).replace(DEPENDENCIES_FOLDER + "versions/%s/%s.jar" % (version["id"], version["id"]), DATA_FOLDER + version["id"] + "_yarn/" + version["id"] + "-exhibitionism.jar")
    classpath += ":" + ADDITIONAL_CLASSPATH
    classpath += ":target/classes"

    # execute
    if runAndWait("%s -Xverify:none -cp \"%s\" de.bixilon.pixlyzer.PixLyzer \"%s\" \"%s\" \"%s\" \"%s\" \"%s\"" % (JAVA_PATH, classpath, OUT_FOLDER + version["id"], HASH_FOLDER, JSON_ASSETS_HASH_INDEX_FILE, MBF_ASSETS_HASH_INDEX_FILE, version["id"])) != 0:
        print("PixLyzer did not run successfully for %s" % version["id"])
        break

    print("Done generating %s in %s" % (version["id"], (datetime.now() - versionStartTime)))

    if ONLY_VERSION_TO_DO != "":
        break

print("Done with downloading and generating all data")
