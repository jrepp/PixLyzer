import os
import subprocess
import urllib.request
from datetime import datetime

import ujson

HASH_FOLDER = os.path.abspath("data/hash/") + "/"
ASSETS_HASH_INDEX_FILE = os.path.abspath("data/json_index")
MBF_ASSETS_HASH_INDEX_FILE = os.path.abspath("data/mbf_index")
OUT_FOLDER = os.path.abspath("data/version/") + "/"
DATA_FOLDER = os.path.abspath("data/data/") + "/"

JAVA_PATH = "/usr/lib/jvm/graalvm-ce-java8-21.0.0.2/bin/java"

MINECRAFT_VERSION = "1.12.2"

KOTLIN_VERSION = "1.6.21"
JACKSON_VERSION = "2.13.3"

LIBRARIES = [
    ("org.objenesis", "objenesis", "3.2"),
    ("org.jetbrains.kotlin", "kotlin-stdlib", KOTLIN_VERSION),
    ("com.fasterxml.jackson.core", "jackson-core", JACKSON_VERSION),
    ("com.fasterxml.jackson.core", "jackson-databind", JACKSON_VERSION),
    ("com.fasterxml.jackson.core", "jackson-annotations", JACKSON_VERSION),
    ("com.github.luben", "zstd-jni", "1.5.2-3"),
    ("de.bixilon", "mbf-kotlin", "0.2.1"),
]


def checkFile(filename, url, versionId):
    if not os.path.isfile(filename):
        print("Downloading %s for  %s" % (filename, versionId))
        urllib.request.urlretrieve(url.replace(" ", "%20"), filename + ".tmp")
        os.rename(filename + ".tmp", filename)


ADDITIONAL_CLASSPATH = ""
os.chdir(os.path.dirname(__file__))
TARGET_FOLDER = os.getcwd() + "/libraries/"
if not os.path.isdir(TARGET_FOLDER):
    os.mkdir(TARGET_FOLDER)

for library in LIBRARIES:
    filename = "%s-%s.jar" % (library[1], library[2])
    checkFile(TARGET_FOLDER + filename, url="https://repo1.maven.org/maven2/%s/%s/%s/%s" %
                                            (library[0].replace(".", "/"), library[1], library[2], filename),
              versionId="libraries")
    ADDITIONAL_CLASSPATH += TARGET_FOLDER + filename + ":"

if ADDITIONAL_CLASSPATH.endswith(":"):
    ADDITIONAL_CLASSPATH = ADDITIONAL_CLASSPATH[:-1]

VERSION_MANIFEST_URL = "https://launchermeta.mojang.com/mc/game/version_manifest.json"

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
    process = subprocess.Popen(command, cwd=r'../', shell=True)
    exitCode = process.wait()
    if exitCode != 0:
        print(process.stdout.read().decode('utf-8'))
        print(process.stderr.read().decode('utf-8'))
    return exitCode


def compilePixLyzer():
    print("Compiling PixLyzer...")

    if runAndWait('mvn clean verify') != 0:
        raise Exception("Can not compile PixLyzer")
    print("PixLyzer is now compiled")


compilePixLyzer()

startWorking = False

for version in VERSION_MANIFEST["versions"]:
    if version["id"] != MINECRAFT_VERSION:
        continue

    versionStartTime = datetime.now()
    print("Generating data for %s" % version["id"])
    # execute

    baseFolder = DATA_FOLDER + version["id"] + "_mcp/"

    classpath = ""
    classpath += ADDITIONAL_CLASSPATH
    classpath += ":" + baseFolder + version["id"] + "_client.jar"
    classpath += ":" + baseFolder + version["id"] + "_server.jar"
    classpath += ":" + baseFolder + "launchwrapper-1.12.jar"
    classpath += ":" + "target/classes"

    if runAndWait("%s -Xverify:none -classpath \"%s\" de.bixilon.pixlyzer.PixLyzer \"%s\" \"%s\" \"%s\" \"%s\" \"%s\"" % (JAVA_PATH, classpath, OUT_FOLDER + version["id"], HASH_FOLDER, ASSETS_HASH_INDEX_FILE, MBF_ASSETS_HASH_INDEX_FILE, version["id"])) != 0:
        print("PixLyzer did not run successfully for %s" % version["id"])
        break

    print("Done generating %s in %s" % (version["id"], (datetime.now() - versionStartTime)))
    break

print("Done with downloading and generating all data")
