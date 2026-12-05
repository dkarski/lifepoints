# Lifepoints UI decisions

The released Lifepoints interface follows Mudita Mindful Design and keeps the current game at the centre.
These decisions are reflected in the application code through v1.2.1; earlier design experiments are not a backlog.

- Open directly on the saved two-player table. The centre button opens Continue, Restart and Settings.
  Restart has confirmation; table configuration belongs in Settings rather than a separate start screen.
- Keep the physical top field white and the bottom field black. The upper player's interface is rotated 180°;
  minus is left and plus is right from each player's perspective. White at the top was chosen for visual
  continuity with the light system chrome in the Kompakt references, not for a claimed energy advantage.
- Keep the chosen **Soft weave** symbol: two interlocking card-like forms, with the same appearance after a
  180° rotation. The earlier table and two-card candidates were alternatives, not additional icons to implement.
  Its geometry is retained in `app/src/main/res/drawable/ic_table_soft_weave.xml`; colour comes from the Icon tint.
- Make the central menu more prominent than the life controls without changing the symbol's internal spacing:
  menu circle 60 dp / icon 32 dp; minus and plus circles 52 dp / icons 28 dp. These dimensions are separate in
  `ui/GameCounterScreen.kt`. The circles indicate actions; life changes use the full left/right touch areas.
- Keep a stable layout on E Ink. A life-control press inverts its circle without a ripple or animation; the life
  total stays in place. The recent net change appears in a reserved slot, so appearing or disappearing text does
  not move the controls. The indicator is temporary, not saved game history.
- Keep the app settings and secondary screens in one light palette. Lifepoints no longer offers Light/Dark;
  discarding the legacy theme preference must retain the game, language and other preferences.
- Preserve localized labels and the player's left/right control orientation in all supported languages.
  Settings, About and Tip jar use the shared MMD layout conventions; product-specific DiceRoller experiments
  do not change these Lifepoints decisions.
- About follows the Kompakt app template (December 2026): the app icon (AboutHeader.Icon), name, version and
  contact on one screen without scrolling, then Privacy, Terms of use and Open source licenses, each on its own
  screen with a back arrow. A licence text opens as a document with the MMD scroll bar; Back returns to the same
  place in the list. This replaced the folded sections of one long About (InkApps review of 1.2.1, point 4).
- Top bar line of the secondary screens: MMD specifies 3 dp but its TopAppBarMMD 1.0.2 draws 1 px, so the app hides
  it and draws HorizontalDividerMMD (3 dp), as native Mudita apps show. Remove the workaround when an MMD release
  fixes TopAppBarMMD.
- Settings fits on one screen without scrolling: rows of 64 dp as in the template, with 8 dp above the table and
  16 dp above the App heading (the template uses 16 and 32 dp; MMD 1.0.2 defines no list spacing). The spacing stays
  the same when the pending Restart appears, so nothing jumps; the list then scrolls and Tip jar is below it, as in 1.2.1.

The README and changelog describe the current feature scope. Source details live in `ui/GameCounterScreen.kt`,
`ui/theme/AppTheme.kt`, `data/LifeSeries.kt`, and `data/SettingsStore.kt`, under
`app/src/main/java/dev/dkarski/tcglivecounter/`.
