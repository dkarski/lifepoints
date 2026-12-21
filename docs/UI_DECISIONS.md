# Lifepoints UI decisions

The Lifepoints interface follows Mudita Mindful Design and keeps the current game at the centre.
These decisions describe the current source, including New Game and the player layouts approved on 12 December 2026;
earlier design experiments are not a backlog.

- Open directly on the saved table. The centre button opens Continue Game, Restart and New Game;
  a gear in the upper-right corner opens Settings. Restart resets life using the current configuration.
- The Settings gear follows the native Kompakt Settings outline: 28 dp artwork and a 2 dp round stroke,
  centered in the existing 48 dp target at the upper-right, with no ripple. The exact native resource and
  provenance are recorded in [Settings icon reference](SETTINGS_ICON_REFERENCE.md).
- New Game owns a separate unsaved draft, initialized from the active game each time it is opened. Back drops
  it; only Start Game saves a replacement. Preserve the draft, editor text and validation error when Android
  recreates the Activity. Neither the draft nor a canceled confirmation changes the active game.
- Confirm restart or replacement only when current totals differ from starting life. Canceling a replacement
  returns to the draft; canceling a restart returns to the menu. Confirmations offer only confirm and cancel.
- Numbers on screen use Western digits in every language, so a confirmation shows the same figure as the table.
- Keep life presets 20/30/40 and custom life 1–9999. The pencil opens a separate editor, following DiceRoller's
  Custom Die flow: Save in the header or keyboard Done updates only the New Game draft; Back cancels the entry.
  The editor uses Unfurling's MMD field decoration and a stationary caret, with the current number selected on entry.
  Show the range and an explicit error for invalid input; preserve typed or pasted text without truncating digits.
  Start Game stays on New Game, never in the editor. Text and selection survive Activity recreation.
- New Game is light like every other screen: the 20/30/40/custom tiles, then four miniatures in the same columns,
  widths and gaps: seven miniatures and "More" in the eighth place, in two rows, without headings. The seven are 2
  opposite, 3 (two sides and the bottom), 3 (empty corner, equal fields), 4 (2×2), 4 (cross), 5 (two sides and the
  bottom) and 6 (3×2). Any other chosen layout takes the place of the last one with its number of players.
- More layouts shows all 18 layouts of the owner's references for 2–6 players, three in a row, by number of
  players, without headings or captions, scrolling in jumps. Mirrored layouts and grids with an empty place are
  included. Choosing one returns to the draft. There is no support for more than six players.
- A miniature is the table itself: black fields in the proportions of the screen, rounder at the table's corners, with
  no tile, outline, caption or player count. An empty place is dotted, since E Ink has no grey. The chosen one has a
  ring and shows the starting life in every field, turned towards its player. The owner compared this with a black
  variant on the Kompakt and chose the light one.
- `data/TableLayout.kt` is the single source of the layouts, for the counter and the miniatures. Each field turns
  towards the edge its player sits at; players are numbered clockwise.
- With two players keep the top (or right) field white and the other black. The upper player's interface is rotated 180°;
  minus is left and plus is right from each player's perspective. White at the top was chosen for visual
  continuity with the light system chrome in the Kompakt references, not for a claimed energy advantage. Three to
  six players get white fields separated by black lines, since two colours cannot alternate in every layout; a part
  of the table without a player stays black. Fields of one size are exactly equal (lines are drawn over them), so − and +
  sit the same way in each. The menu button adapts to the fields, not the reverse: with three to six players it sits
  where the dividing lines meet (also a T-junction), set per layout; with two players it stays in the middle. A small
  field it would cover shows its change indicator below the number.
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
- Settings contains only vibration, language, About and Tip jar, with 64 dp rows and no App heading or game
  actions. Preference changes apply immediately to the active game; changing language recreates the Activity
  and returns to Settings without changing life totals. The saved game adds only the layout name to the earlier format.
- Reuse the active game's configuration as the next game's defaults; do not persist a second last-configuration
  record. Accept only two to six players and valid life ranges when loading saved data; a game saved without a layout gets
  the default layout of its player count.

The README and changelog describe the current feature scope. Source details live in `ui/GameCounterScreen.kt`,
`ui/theme/AppTheme.kt`, `data/LifeSeries.kt`, and `data/SettingsStore.kt`, under
`app/src/main/java/dev/dkarski/tcglivecounter/`.

## Shared dividers

Ink UI replaces nine uses of the same dotted rule across Settings, Language and About
with one maintained implementation. It reads the MMD outline and keeps the existing
insets. The solid top bar rule and game controls stay local. The table uses opposite
player palettes and swaps colours on press. The editor uses HeaderButton with a
dotted disabled state. The generic AppButton has no callers here.
