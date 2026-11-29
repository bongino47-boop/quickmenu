package de.quickmenu;

import java.util.List;

/**
 * Liste aller Module. Neues Modul hinzufuegen:
 * 1. hier eine Konstante anlegen und in ALL aufnehmen,
 * 2. die Logik schreiben (z.B. wie ArmorWarning) und in Modules.tick() aufrufen,
 *    abgesichert mit Config.isEnabled(DEIN_MODUL).
 * Das Menue zeigt automatisch eine Kachel dafuer an (auch in der Suche).
 */
public final class Features {
	private Features() {
	}

	public static final Feature SELECTIVE_DROP = new Feature(
			"selective_drop", "Selektives Droppen",
			"Markiere Slots und droppe sie mit Doppel-Q. Das Zahnrad öffnet die Slot-Auswahl.",
			"Inventar", true, true, SlotPickerScreen::new);

	public static final Feature ARMOR_WARNING = new Feature(
			"armor_warning", "Rüstungswarnung",
			"Warnt im Chat, wenn ein Rüstungsteil unter 10 % Haltbarkeit fällt.",
			"PvP-Tools", true, true, null);

	public static final Feature TOTEM_WARNING = new Feature(
			"totem_warning", "Totem-Warnung",
			"Warnt im Chat, wenn du nur noch 2 Totems oder weniger hast.",
			"PvP-Tools", true, true, null);

	public static final Feature CALCULATOR = new Feature(
			"calculator", "Rechner",
			"Ein kleiner Taschenrechner mit Zahlenfeld.",
			"Extras", false, true, CalculatorScreen::new);

	public static final Feature TODO = new Feature(
			"todo", "To-do-Liste",
			"Notizen und Aufgaben, die gespeichert bleiben.",
			"Extras", false, true, TodoScreen::new);

	public static final List<Feature> ALL = List.of(
			SELECTIVE_DROP, ARMOR_WARNING, TOTEM_WARNING, CALCULATOR, TODO);
}
