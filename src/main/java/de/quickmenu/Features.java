package de.quickmenu;

import java.util.List;

/**
 * Liste aller Funktionen. Neue Funktion hinzufuegen:
 * 1. hier eine Konstante anlegen und in ALL aufnehmen,
 * 2. die Logik schreiben und mit Config.isEnabled(DEINE_FUNKTION) absichern.
 * Das Menue zeigt automatisch einen Schalter dafuer an.
 */
public final class Features {
	private Features() {
	}

	public static final Feature SELECTIVE_DROP = new Feature(
			"selective_drop", "Selektives Droppen", true, SlotPickerScreen::new);

	public static final List<Feature> ALL = List.of(SELECTIVE_DROP);
}
