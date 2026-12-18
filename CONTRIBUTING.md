# Contributing

Set up [Ink Shared](#ink-shared) before running Gradle.

Bug reports and ideas are welcome as [issues](https://github.com/dkarski/lifepoints/issues). For larger changes,
open an issue first.

Please follow the [Code of conduct](CODE_OF_CONDUCT.md).

## Build

Requirements: JDK 17 and the Android SDK with Platform 35 and Build-Tools 35. Set `ANDROID_HOME`, or `sdk.dir` in
`local.properties`.

```sh
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/lifepoints-*-debug.apk
```

The debug build uses the package `dev.dkarski.lifepoints.debug`, so it installs next to the store version.

Before opening a pull request, run the same checks as CI:

```sh
python3 scripts/i18n_check.py
python3 scripts/launcher_icon.py check   # themed icon: the monochrome layer must be the mark alone
./gradlew :app:lintDebug :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease
```

UI checks on a connected Kompakt run in a separate `.test` app, so the game and settings in the `.debug` and store
builds stay untouched. Use an exclusively available device for UI checks; the script aborts if another app is
foreground. Remove it afterwards with `adb uninstall dev.dkarski.lifepoints.test`.

```sh
./gradlew :app:assembleDebug -PtestInstall
adb -s "$ANDROID_SERIAL" install -r "$(python3 -c 'import json,pathlib; p=pathlib.Path("app/build/outputs/apk/debug/output-metadata.json"); print(p.parent / json.loads(p.read_text())["elements"][0]["outputFile"])')"
python3 scripts/uitest.py flow                     # focused game/configuration and custom editor check
python3 scripts/uitest.py smoke                    # shared screens; run when the shared shell changes
python3 scripts/upgrade_test.py v1.2.1             # update over an older version keeps the settings and the game
DEBUG_APP_ID=dev.dkarski.lifepoints.test scripts/l10n_shots.sh pl fa   # screenshots per language, .test only
./gradlew :app:assembleMinifiedTest                # release-mode (R8) build of the .test app
```

After a dependency change run `python3 scripts/licenses.py` and commit its outputs (see `docs/licenses/README.md`).

The app targets the Mudita Kompakt (Android 12, API 31, 480×800 E Ink) and uses the
[Mudita Mindful Design](https://central.sonatype.com/artifact/com.mudita/MMD) components. Keep it light: no new
libraries or permissions without discussion first.

English in `app/src/main/res/values/strings.xml` is the source for all 63 languages. To add or change a text, see
[docs/TRANSLATIONS.md](docs/TRANSLATIONS.md).

The Kotlin package `dev.dkarski.tcglivecounter` keeps the app's early working name. The application ID is
`dev.dkarski.lifepoints`, and it must not change: updates are matched by it.

The tip jar QR code is stored as data in `ui/TipJarQr.kt`, so the app needs no QR library. To change the link,
regenerate the file with `python3 scripts/build_tip_jar_qr.py https://ko-fi.com/<name>` (needs `pip install qrcode`).
An empty link hides the tip jar.

## Pull requests

Pull requests are squash-merged. The title becomes the commit on `main` and, for `feat` and `fix`, a line in the
changelog. Titles follow [Conventional Commits](https://www.conventionalcommits.org/), checked by CI:

| Type | Use for | Version |
|---|---|---|
| `feat` | a new or improved feature | minor |
| `fix` | a bug in a published version | patch |
| `perf` | a speed or memory improvement | patch |
| `docs`, `ci`, `build`, `chore`, `refactor`, `test` | everything else | none, not in the changelog |

`feat!:` marks a breaking change and makes a major release.

Write the subject for users, as one sentence that starts with a capital letter and has no final period:
`feat: Three-player games were added`, not `feat: add PlayerCount enum`.
Judge them against the latest published release. Clearer texts are `feat`, not `fix`. A change to something that
is new in the same unreleased version is part of that `feat` and gets no line of its own.

If a pull request has several user-visible changes, list them at the end of its description. Each line becomes a
changelog entry:

```text
BEGIN_COMMIT_OVERRIDE
feat: Three-player games were added
fix: The counter no longer resets after a language change
END_COMMIT_OVERRIDE
```

## Releasing

Releases are made by GitHub Actions only. The version lives in `version.txt`. `versionName` is read from it and
`versionCode` is derived from it (`1.2.3` becomes `1002003`). Do not edit it by hand.

1. After each merge to `main`, the Release workflow updates a pull request named `chore(release): vX.Y.Z` with
   the next version and the new `CHANGELOG.md` section.
2. Review the version and the changelog. The section becomes the release notes.
3. Pull requests opened by the bot do not trigger CI. Run *Actions > CI > Run workflow* on the release branch
   (`release-please--branches--main--components--lifepoints`), wait for the `Build` check, then squash-merge the
   release pull request. This merge is the release decision.
4. The workflow tags the commit and creates a draft release. On the tagged commit it runs the translation check,
   lint and unit tests, then builds the APK without the key. A separate job signs it and verifies the signing
   certificate, package name, `versionName` and `versionCode`. It then attaches `lifepoints-X.Y.Z.apk` with its
   `.sha256` file and publishes the release.

The release title is the tag, `vX.Y.Z`. The release notes are the changelog section without commit links, followed
by a link to the full comparison. A release with a notable change can get a short name after a colon. Use the same
name in InkApps:

```sh
gh release edit v1.1.0 --title "v1.1.0: Play in your language"
```

If the APK job fails, the release stays a draft. Fix the cause on `main`, then run *Actions > Release > Run
workflow* with the tag, for example `v1.1.0`. It builds the tagged commit, verifies it and publishes the draft.
A published release is never rebuilt. If the app code has to change, delete the draft release and its tag, and
release a new version.

### Publishing in InkApps

1. Download `lifepoints-X.Y.Z.apk` from the [release](https://github.com/dkarski/lifepoints/releases/latest).
   To check it: `shasum -a 256 -c lifepoints-X.Y.Z.apk.sha256`.
2. In the InkApps Developer Portal, add a new version of Lifepoints and upload this APK. Do not rebuild it.
3. Use the release notes, shortened if needed, as the changelog.
4. Submit it for review. When the status is *Accepted*, release the version.

### Signing

The signing key is not in the repository. GitHub stores it in the `release` environment, which only `main` can
use, so pull request builds cannot read it. The release APK is built without the key. A separate job, which runs
no code from the repository, signs it with `apksigner` and only signs tags that are part of `main`. Workflow
actions are pinned to commit SHAs and updated by Dependabot.

| Name | Kind | Content |
|---|---|---|
| `RELEASE_KEYSTORE_BASE64` | secret | the keystore file, base64-encoded |
| `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD` | secrets | keystore credentials |
| `RELEASE_CERT_SHA256` | variable | SHA-256 of the signing certificate |

Every version must be signed with the same key. Android rejects an update signed with another key, so users would
have to uninstall the app and lose their data. Never generate a new release key, and keep an offline backup of the
keystore and its passwords.

To sign a release build locally, add these to `local.properties`, which Git ignores:

```properties
release.storeFile=/absolute/path/to/keystore.jks
release.storePassword=...
release.keyAlias=...
release.keyPassword=...
```

## License

By contributing, you agree that your contributions are licensed under the [Apache License 2.0](LICENSE).

Device commands require the intended `ANDROID_SERIAL`. Read [device readiness](docs/DEVICE.md) before installation or UI checks; build first and install on that serial only.

## Ink Shared

For a pinned build, set `ORG_GRADLE_PROJECT_inkUiRepo` to the absolute path of a Maven
repository containing the Ink UI version in `gradle/libs.versions.toml`, including Gradle
module metadata. This also covers the test and licence scripts. With other dependencies
cached, run `./gradlew --offline :app:assembleDebug`.
This branch requires a local artifact until public distribution is available.

For work on Ink UI 0.2.0 sources, set `KOMPAKT_JAVA_HOME` to a JDK 17 installation
before sourcing `scripts/env.sh`. With JBR 21 the library targets different JVM versions
for Kotlin and Java. Then `./gradlew --offline --include-build "$UI" :app:assembleDebug`
uses the Ink Shared ui directory in place of the pinned artifact. Verify the pin without
substitution. Change the version, affected imports and [runtime notices](docs/licenses/README.md)
together. Revert that set together. Both 0.1.0 and 0.2.0 provide DottedDivider. Switching between them needs only
the catalog pin and regenerated notices. Check Settings, Language and About, the two player
palettes and the custom editor's disabled and enabled Save action. Run both flow and smoke
with scripts/uitest.py on the disposable .test package.

Ink Tools runs from the checkout. Before and after a delivery, run
`python3 scripts/check-ink-tools.py` and compare `python3 scripts/store_shots.py --plan`.
Stop if integrity fails. Update the manifest `scripts/ink_tools.lock.json` and the files
it lists from one trusted delivery in a separate commit. Revert that commit to roll back.
Keep game fixtures and scenes in `scripts/store_shots_config.py` and device operations in
`scripts/uitest.py`. Tools and UI can be updated independently.
