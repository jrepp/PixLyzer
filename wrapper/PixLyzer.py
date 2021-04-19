import os
import subprocess
import urllib.request
from datetime import datetime

import ujson

HASH_FOLDER = os.path.abspath("data/hash/") + "/"
ASSETS_HASH_INDEX_FILE = os.path.abspath("data/index")
OUT_FOLDER = os.path.abspath("data/version/") + "/"
DATA_FOLDER = os.path.abspath("data/data/") + "/"

JAVA_PATH = "/usr/lib/jvm/graalvm-ce-java8-21.0.0.2/bin/java"
ADDITIONAL_CLASSPATH = "/home/moritz/kotlin-stdlib-1.4.30.jar:/home/moritz/Games/Minecraft/PixLyzer/wrapper/data/objenesis-tck-3.1.jar:/home/moritz/Games/Minecraft/PixLyzer/wrapper/data/data/1.12.2_mcp/launchwrapper-1.12.jar"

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
    if version["id"] != "1.12.2":
        continue

    versionStartTime = datetime.now()
    print("Generating data for %s" % version["id"])
    # execute
    if runAndWait("%s -Xverify:none -classpath \"%s:%s:%s:%s\" de.bixilon.pixlyzer.PixLyzer \"%s\" \"%s\" \"%s\" \"%s\"" % (JAVA_PATH, ADDITIONAL_CLASSPATH, DATA_FOLDER + version["id"] + "_mcp/" + version["id"] + "_client.jar", DATA_FOLDER + version["id"] + "_mcp/" + version["id"] + "_server_mojang.jar", "target/classes", OUT_FOLDER + version["id"], HASH_FOLDER, ASSETS_HASH_INDEX_FILE, "17w46a")) != 0:
        print("PixLyzer did not run successfully for %s" % version["id"])
        break

    print("Done generating %s in %s" % (version["id"], (datetime.now() - versionStartTime)))
    break

print("Done with downloading and generating all data")
