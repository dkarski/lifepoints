#!/usr/bin/env python3
"""Update without data loss, on the separate .test app (the .debug app is never touched).

    python3 scripts/upgrade_test.py <base-ref>     (a reachable commit or tag of this repository)

Builds the base version in a temporary git worktree, installs it as .test, writes settings into it, then installs the
current tree over it (adb install -r) and checks that the app starts and the settings are still there. Prints PASS or
FAIL. Extend SETTINGS and add your app's own data (database, files) where marked, with a check after the update.
"""
import shutil, subprocess, sys, tempfile, time
import xml.etree.ElementTree as ET
from pathlib import Path
sys.path.insert(0, str(Path(__file__).parent))
from uitest import APP, adb, _put, kill, start, wake

ROOT = Path(__file__).resolve().parent.parent
if len(sys.argv) != 2:
    raise SystemExit("Usage: python3 scripts/upgrade_test.py <base-ref>; only synthetic .test data is used")
BASE = sys.argv[1]
APK_DIR = "app/build/outputs/apk/debug"  # lifepoints-<version>-debug.apk
# data/SettingsStore.kt keys with values that differ from the defaults.
SETTINGS = ("<?xml version='1.0' encoding='utf-8' standalone='yes' ?>\n<map>\n"
            '    <string name="language">pl</string>\n    <boolean name="vibration" value="false" />\n</map>\n')
# data/GameStore.kt: a game in progress at a custom starting life.
GAME = ("<?xml version='1.0' encoding='utf-8' standalone='yes' ?>\n<map>\n"
        '    <int name="starting_life" value="25" />\n    <int name="player_count" value="2" />\n'
        '    <string name="lives">17,9</string>\n</map>\n')


def run(*cmd, cwd=ROOT):
    subprocess.run(cmd, cwd=cwd, check=True, capture_output=True)


def build(tree: Path) -> Path:
    run("./gradlew", "-q", ":app:assembleDebug", "-PtestInstall", cwd=tree)
    out = Path(tempfile.mkdtemp()) / "app.apk"
    shutil.copy(next((tree / APK_DIR).glob("*.apk")), out)
    return out


def package(apk: Path) -> str:
    badging = subprocess.check_output(["aapt2", "dump", "badging", str(apk)], text=True)
    return badging.split("package: name='", 1)[1].split("'", 1)[0]


def pull(name: str) -> Path:
    out = Path(tempfile.mkdtemp()) / name.split("/")[-1]
    out.write_bytes(adb("exec-out", "run-as", APP, "cat", name, raw=True))
    return out


def preference_values(xml):
    return {node.attrib["name"]: (node.tag, node.get("value", node.text)) for node in ET.fromstring(xml)}


def fail(message):
    print("FAIL:", message)
    adb("uninstall", APP)
    sys.exit(1)


work = Path(tempfile.mkdtemp())
base_tree = work / "base"
run("git", "worktree", "add", "--detach", str(base_tree), BASE)
# A base older than -PtestInstall would build the .debug app: build it as .test in this disposable worktree instead.
gradle = base_tree / "app/build.gradle.kts"
if "testInstall" not in gradle.read_text():
    gradle.write_text(gradle.read_text().replace('applicationIdSuffix = ".debug"', 'applicationIdSuffix = ".test"'))
try:
    # SDK/JDK come from the environment; never copy signing credentials into a test worktree.
    base_apk, new_apk = build(base_tree), build(ROOT)
finally:
    run("git", "worktree", "remove", "--force", str(base_tree))

# Never install anything but the .test app: the .debug app may hold the developer's own data.
for apk in (base_apk, new_apk):
    if package(apk) != APP:
        print(f"FAIL: {apk.name} is {package(apk)}, not {APP}; nothing was installed")
        sys.exit(1)
adb("uninstall", APP)
if "Success" not in adb("install", str(base_apk)): fail("the base version did not install")
wake(); start(); kill()  # creates the data folders of the base version
prefs_file = work / "settings.xml"; prefs_file.write_text(SETTINGS)
_put(prefs_file, "shared_prefs/settings.xml")
# The game in progress (data/GameStore.kt) must survive the update as well.
game_file = work / "game.xml"; game_file.write_text(GAME)
_put(game_file, "shared_prefs/game.xml")
start(); kill()

if "Success" not in adb("install", "-r", str(new_apk)): fail("the update did not install over the base version")
wake(); start(); time.sleep(2)
if not adb("shell", "pidof", APP).strip(): fail("the updated app is not running")
kill()
# SharedPreferences may reorder XML and add keys on launch.
expected, actual = preference_values(SETTINGS), preference_values(pull("shared_prefs/settings.xml").read_text())
if any(actual.get(key) != value for key, value in expected.items()): fail(f"stored settings changed in the update: {actual}")
expected, actual = preference_values(GAME), preference_values(pull("shared_prefs/game.xml").read_text())
if any(actual.get(key) != value for key, value in expected.items()): fail(f"the saved game changed in the update: {actual}")
adb("uninstall", APP)
print(f"PASS: {BASE} -> current tree; settings and game kept")
