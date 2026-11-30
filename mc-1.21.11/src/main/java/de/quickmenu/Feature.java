package de.quickmenu;

import java.util.function.Function;

import net.minecraft.client.gui.screens.Screen;

/**
 * Ein Modul im QuickMenu.
 *
 * @param id             eindeutiger Name, wird in der Config-Datei gespeichert
 * @param title          Anzeigename auf der Kachel
 * @param subtitle       kurze Zeile unter dem Namen
 * @param description    ausfuehrliche Erklaerung (wird auch von der Suche durchsucht)
 * @param category       Spalte im Menue, z.B. "PvP-Tools"
 * @param toggleable     true = Kachel schaltet das Modul an/aus, false = Kachel oeffnet nur ein Fenster
 * @param defaultEnabled ob das Modul beim ersten Start an ist
 * @param screen         optional: erzeugt ein Unterfenster (Parameter = Vorgaenger), sonst null
 */
public record Feature(String id, String title, String subtitle, String description, String category,
		boolean toggleable, boolean defaultEnabled, Function<Screen, Screen> screen) {
}
