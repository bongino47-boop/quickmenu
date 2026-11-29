# QuickMenu (Fabric, Minecraft 26.3)

Ein Menü mit vielen kleinen Funktionen. Aktuell enthalten:

**Selektives Droppen**
1. Menü öffnen (Standardtaste **M**, in den Steuerungs-Einstellungen änderbar).
2. Unter "Selektives Droppen" auf "Auswahl öffnen" klicken und die Slots anklicken, die gedroppt werden sollen (grün = markiert).
3. Im Spiel **zweimal schnell Q** drücken: alle markierten Slots werden komplett gedroppt, danach werden die Markierungen gelöscht.

Solange Slots markiert sind, macht ein einzelnes Q nichts (sonst würde beim Doppel-Q das Item in der Hand mitfliegen). Mit "Alle abwählen" ist Q wieder normal.

Das Zeitfenster für Doppel-Q (Standard 400 ms) steht in `config/quickmenu.json` (`doubleTapMillis`).

## Bauen

Voraussetzungen: **JDK 25** und eine Internetverbindung (Gradle lädt Minecraft und Fabric herunter).

1. Einmalig den Gradle-Wrapper erzeugen (braucht ein installiertes Gradle):
   `gradle wrapper --gradle-version 9.6.0`
   Alternative: Ordner in IntelliJ IDEA (2025.3 oder neuer) öffnen, das richtet Gradle selbst ein.
2. Mod bauen: `./gradlew build` (Windows: `gradlew.bat build`)
3. Fertige Datei: `build/libs/quickmenu-1.0.0.jar` in den `mods`-Ordner legen (zusammen mit der Fabric API).
4. Zum Testen direkt aus dem Projekt: `./gradlew runClient`

## Versionen anpassen

Alle Versionen stehen in `gradle.properties`. Aktuelle Werte findest du auf https://fabricmc.net/develop.
Wenn eine neuere Minecraft-Version den Code bricht, ist meist nur `src/main/java/de/quickmenu/Compat.java` betroffen,
dort sind alle Minecraft-Aufrufe gebündelt, die sich häufig ändern.

## Neue Funktion hinzufügen

1. In `Features.java` eine neue `Feature`-Konstante anlegen und in `ALL` eintragen (das Menü zeigt automatisch einen Schalter).
2. Die Logik schreiben und mit `Config.isEnabled(Features.DEINE_FUNKTION)` absichern.

## Ohne Installation bauen (über GitHub)

1. Kostenlosen Account auf github.com anlegen und ein neues Repository erstellen.
2. Den ganzen Inhalt dieses Ordners hochladen (Add file > Upload files). Der versteckte Ordner `.github` muss mit.
3. Oben auf "Actions" klicken. Der Build startet automatisch (ca. 3-5 Minuten).
4. Im fertigen Lauf unten bei "Artifacts" `quickmenu-jar` herunterladen, entpacken und die .jar zusammen mit der Fabric API in den mods-Ordner legen.
5. Schlägt der Build fehl, den roten Fehlertext kopieren und an Claude schicken.
