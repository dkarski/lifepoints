# Settings icon reference

Native resource inspected on the physical Mudita Kompakt on 12 December 2026:

- Package: `com.mudita.settings`.
- Package metadata: `package: name='com.mudita.settings' versionCode='125' versionName='2.0.0.2' platformBuildVersionName='16' platformBuildVersionCode='36' compileSdkVersion='36' compileSdkVersionCodename='16'`.
- Resource: `drawable/ic_app_settings`, ID `0x7f070082`, compiled path `res/56.xml`.
- APK SHA-256: `00a30b67985b70d866a07b522bd75b136941c554561c31f4e90652b30538b6ac`.
- Artwork: 28 dp square, viewport 28, transparent fill, black stroke 2, round caps and joins.
- Lifepoints preserves the native path geometry and stroke. UI tint follows the application theme.
- Placement remains the accepted top-right menu action: 48 dp target with 8 dp inset and centered 28 dp artwork.

MMD 1.0.2 does not ship a Settings drawable. The app bundles the vector rather than loading resources from
another installed app. Shared secondary-screen icons are also 28 dp. The native Settings resource establishes
the artwork and line weight; the existing menu establishes placement because it has no secondary top bar.
