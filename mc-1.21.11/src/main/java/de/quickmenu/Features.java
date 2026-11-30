package de.quickmenu;

import java.util.List;

/**
 * Liste aller Module. Neues Modul hinzufuegen:
 * 1. hier eine Konstante anlegen und in ALL aufnehmen,
 * 2. die Logik schreiben und in Modules.tick() aufrufen (abgesichert mit Config.isEnabled).
 * Das Menue zeigt automatisch eine Kachel dafuer an (auch in der Suche).
 */
public final class Features {
	private Features() {
	}

	public static final Feature SELECTIVE_DROP = new Feature(
			"selective_drop", "Selektives Droppen", "Doppel-Q wirft nur Markiertes",
			"Markiere einzelne Slots und droppe sie mit Doppel-Q. Die drei Punkte öffnen die Slot-Auswahl.",
			"Inventar", true, true, SlotPickerScreen::new);

	public static final Feature CHAT_FILTER = new Feature(
			"chat_filter", "Chat-Filter", "Blendet Nachrichten aus",
			"Versteckt Chat-Nachrichten, die eines deiner Stichwörter enthalten (z.B. Werbung).",
			"Chat", true, false,
			p -> new ListScreen(p, "Chat-Filter: Stichwörter", "Stichwort ...", Config.chatKeywords()));

	public static final Feature COLOR_CODES = new Feature(
			"color_codes", "Farbcodes", "Bunte Texte bauen",
			"Baue Texte mit Farbcodes (&a, &l ...) mit Vorschau und kopiere sie.",
			"Chat", false, true, ColorCodesScreen::new);

	public static final Feature WAYPOINTS = new Feature(
			"waypoints", "Wegpunkte", "Orte merken, Entfernung",
			"Speichere deine aktuelle Position mit Namen und sieh die Entfernung dorthin.",
			"Welt", false, true, WaypointsScreen::new);

	public static final Feature CALCULATOR = new Feature(
			"calculator", "Rechner", "Mit Zahlenfeld",
			"Ein kleiner Taschenrechner.",
			"Extras", false, true, CalculatorScreen::new);

	public static final Feature TODO = new Feature(
			"todo", "To-Dos", "Aufgaben, bleiben gespeichert",
			"Notizen und Aufgaben, die gespeichert bleiben.",
			"Extras", false, true,
			p -> new ListScreen(p, "To-Dos", "Neue Aufgabe ...", Config.todos()));

	public static final Feature ARMOR_WARNING = new Feature(
			"armor_warning", "Rüstungswarnung", "Warnt bei fast kaputt",
			"Warnt im Chat, wenn ein Rüstungsteil unter 10 % Haltbarkeit fällt.",
			"PvP-Tools", true, true, null);

	public static final Feature TOTEM_WARNING = new Feature(
			"totem_warning", "Totem-Warnung", "Warnt bei wenig Totems",
			"Warnt im Chat, wenn du nur noch 2 Totems oder weniger hast.",
			"PvP-Tools", true, true, null);

	public static final Feature TOOL_WARNING = new Feature(
			"tool_warning", "Werkzeug-Warnung", "Warnt bei fast kaputtem Tool",
			"Warnt im Chat, wenn das Werkzeug in deiner Hand unter 5 % Haltbarkeit fällt.",
			"PvP-Tools", true, true, null);

	public static final List<Feature> ALL = List.of(
			SELECTIVE_DROP, CHAT_FILTER, COLOR_CODES, WAYPOINTS, CALCULATOR, TODO,
			ARMOR_WARNING, TOTEM_WARNING, TOOL_WARNING);
}
