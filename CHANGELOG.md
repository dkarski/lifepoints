# Changelog

## [1.3.1](https://github.com/dkarski/lifepoints/compare/v1.3.0...v1.3.1) (2026-12-13)


### Improvements

* The app icon was refined to better match the native Mudita Kompakt icon style ([#41](https://github.com/dkarski/lifepoints/issues/41)) ([8bee27a](https://github.com/dkarski/lifepoints/commit/8bee27ad231258e8319b7da8a26e0a987cea0d24))

## [1.3.0](https://github.com/dkarski/lifepoints/compare/v1.2.1...v1.3.0) (2026-12-12)


### New

* About and the shared screens were aligned with the Kompakt app template ([#24](https://github.com/dkarski/lifepoints/issues/24)) ([8795656](https://github.com/dkarski/lifepoints/commit/87956568c4b26de43a8a3087982451fe22828bc7))
* Games for two to six players with a choice of table layouts were added ([234436c](https://github.com/dkarski/lifepoints/commit/234436c210188e7aa0ba4fb20f28714625f06628))
* Life totals and the last change were made readable by screen readers with the player's name ([#27](https://github.com/dkarski/lifepoints/issues/27)) ([d3cbf02](https://github.com/dkarski/lifepoints/commit/d3cbf029742b5f27143559aec953b253a59b8c69))
* New Game was separated from Settings, so a new configuration applies only when the game starts ([234436c](https://github.com/dkarski/lifepoints/commit/234436c210188e7aa0ba4fb20f28714625f06628))
* The custom starting life was given its own editor ([234436c](https://github.com/dkarski/lifepoints/commit/234436c210188e7aa0ba4fb20f28714625f06628))


### Fixes

* The monochrome layer of the launcher icon was drawn without its filled frame, since themed icons used its alpha and showed a solid square ([#30](https://github.com/dkarski/lifepoints/issues/30)) ([9e1f22e](https://github.com/dkarski/lifepoints/commit/9e1f22e2bc41743bc0e076b7796fe41df8d4b22a))
* Western digits are now shown in the restart and new game confirmations ([#36](https://github.com/dkarski/lifepoints/issues/36)) ([9374a50](https://github.com/dkarski/lifepoints/commit/9374a50eca8684833b71af24500a02a2c3d5d380))

## [1.2.1](https://github.com/dkarski/lifepoints/compare/v1.2.0...v1.2.1) (2026-11-22)


### Fixes

* The e-mail address in About is copied with one tap, and Email copied is shown in its place ([0e20b13](https://github.com/dkarski/lifepoints/commit/0e20b13396596b0daf708d1fedbfb0066b24a19e))
* The line under screen titles and the back arrow were matched to other Mudita apps ([0e20b13](https://github.com/dkarski/lifepoints/commit/0e20b13396596b0daf708d1fedbfb0066b24a19e))

## [1.2.0](https://github.com/dkarski/lifepoints/compare/v1.1.0...v1.2.0) (2026-11-21)

### New

* Lifepoints now opens straight on the table, ready to play. ([df60bc4](https://github.com/dkarski/lifepoints/commit/df60bc4cc654b383bcb421f7b8d9a906bb21607b))
* Tap anywhere on the left or right side of your field to lose or gain life, or hold to change it by 10 at a time. ([ed38b40](https://github.com/dkarski/lifepoints/commit/ed38b40cc58e71c7fec496ffb37afdaaf0f1712d))
* Your last changes are summed above the life total, for example −7 after an attack. ([19f214a](https://github.com/dkarski/lifepoints/commit/19f214a747375abf6fb2db21b74c81442e27eec8))
* A short vibration confirms each change and can be turned off in Settings. ([19f214a](https://github.com/dkarski/lifepoints/commit/19f214a747375abf6fb2db21b74c81442e27eec8))
* Each half of the table has fixed colours: white at the top, black at the bottom, replacing the light and dark themes. ([68c2126](https://github.com/dkarski/lifepoints/commit/68c212682730a6b054e8807fe315f16be1a28c8d))
* The menu shows the Lifepoints icon and keeps Restart in place while asking for confirmation. Starting life and players are now in Settings, with a pencil for custom life. ([ed38b40](https://github.com/dkarski/lifepoints/commit/ed38b40cc58e71c7fec496ffb37afdaaf0f1712d))

## [1.1.0](https://github.com/dkarski/lifepoints/compare/v1.0.0...v1.1.0) (2026-11-20)


### New

* Lifepoints now speaks your language: it follows your phone's language, and any of 63 languages can be chosen in Settings &gt; Language, with search. ([b87dae3](https://github.com/dkarski/lifepoints/commit/b87dae32418ecb9a2631727b7fec6d0a983c5006))

## 1.0.0 (2026-11-20)

First release.

### New

* Life counter for two players, with starting life 20, 30, 40 or any custom value.
* The current game is saved and can be continued after closing the app.
* Light and dark themes.
* English and Polish, following the phone's language.
* Works fully offline and asks for no permissions.
* About, privacy policy, terms of use and open source licenses in the app.
* Contact with the developer and an optional tip jar (QR code).
