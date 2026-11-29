# QuickMenu (Fabric)

Ein Menü mit vielen kleinen Funktionen. Aktuell enthalten:

**Selektives Droppen**
1. Menü öffnen (Standardtaste **M**, in den Steuerungs-Einstellungen änderbar).
2. Unter "Selektives Droppen" auf "Auswahl öffnen" klicken und die Slots anklicken, die gedroppt werden sollen (grün = markiert).
3. Im Spiel **zweimal schnell Q** drücken: alle markierten Slots werden komplett gedroppt, danach werden die Markierungen gelöscht.

Solange Slots markiert sind, macht ein einzelnes Q nichts. Mit "Alle abwählen" ist Q wieder normal.
Das Zeitfenster für Doppel-Q (Standard 400 ms) steht in `config/quickmenu.json` (`doubleTapMillis`).

## Zwei Mod-Dateien, je nach Minecraft-Version

| Deine Version | Artifact auf GitHub | Datei | Java |
|---|---|---|---|
| 1.21.11 | `quickmenu-1.21.11` | `quickmenu-mc1.21.11-1.0.0.jar` | 21 |
| 26.1, 26.2, 26.3 | `quickmenu-26.x` | `quickmenu-mc26-1.0.0.jar` | 25 |

Der Ordner `mc-1.21.11/` enthält das Projekt für 1.21.11, der Rest des Repositorys (`src/`, `build.gradle`) das für 26.x.

## Bauen über GitHub (ohne Installation)

1. Alles in ein GitHub-Repository hochladen (inklusive `.github`).
2. Auf **Actions** klicken. Beide Builds laufen automatisch (je 3-5 Minuten).
3. Im fertigen Lauf unten unter **Artifacts** das passende Paket herunterladen, entpacken und die .jar zusammen mit der Fabric API in den `mods`-Ordner legen.

## Lokal bauen

JDK 25 (26.x) bzw. JDK 21 (1.21.11), dann im jeweiligen Ordner `gradle build`.
Versionen stehen in `gradle.properties`, aktuelle Werte auf https://fabricmc.net/develop.
Versionsabhängige Aufrufe stehen gebündelt in `Compat.java`.

## Neue Funktion hinzufügen

1. In `Features.java` eine neue `Feature`-Konstante anlegen und in `ALL` eintragen (das Menü zeigt automatisch einen Schalter).
2. Die Logik schreiben und mit `Config.isEnabled(Features.DEINE_FUNKTION)` absichern.
3. Die Änderung in beiden Projekten (Root und `mc-1.21.11/`) machen.
