"""Store screenshots of Lifepoints (see store_shots.py).

The games are written to the .test app's preferences (shared_prefs/game.xml, data/GameStore.kt) with run-as: 2 players,
starting life 30, both at 20, as in the screenshots published with 1.0.0, and
4 players at starting life 40 for the table of four. Nothing random and no code in the app.
"""
import tempfile
from pathlib import Path

TIME = '2026-11-30 10:00'
APP = 'dev.dkarski.lifepoints.test'
GAME = """<?xml version='1.0' encoding='utf-8' standalone='yes' ?>
<map>
    <int name="starting_life" value="30" />
    <int name="player_count" value="2" />
    <string name="lives">20,20</string>
</map>
"""


FOUR = """<?xml version='1.0' encoding='utf-8' standalone='yes' ?>
<map>
    <int name="starting_life" value="40" />
    <int name="player_count" value="4" />
    <string name="lives">32,40,27,35</string>
    <string name="layout">FourGrid</string>
</map>
"""


def game(ui):
    with tempfile.TemporaryDirectory() as tmp:
        path = Path(tmp) / 'game.xml'
        path.write_text(GAME)
        ui._put(path, 'shared_prefs/game.xml')


def table_of_four(ui):
    with tempfile.TemporaryDirectory() as tmp:
        path = Path(tmp) / 'game.xml'
        path.write_text(FOUR)
        ui._put(path, 'shared_prefs/game.xml')


def menu(label):
    return lambda ui: ui.tap(label)


SHOTS = [
    dict(name='01-counter', reset=dict(language='en'), prepare=game, steps=[]),
    dict(name='07-four-players', reset=dict(language='en'), prepare=table_of_four, steps=[]),
    dict(name='02-menu', reset=dict(language='en'), prepare=game, steps=[menu('Game menu')]),
    dict(name='03-settings', reset=dict(language='en'), prepare=game, steps=[menu('Game menu'), menu('Settings')]),
    dict(name='04-menu-ja', reset=dict(language='ja'), prepare=game, steps=[menu('ゲームメニュー')]),
    dict(name='06-new-game', reset=dict(language='en'), prepare=game, steps=[menu('Game menu'), menu('New Game')]),
    dict(name='05-settings-es', reset=dict(language='es'), prepare=game, steps=[menu('Menú de la partida'), menu('Ajustes')]),
]
