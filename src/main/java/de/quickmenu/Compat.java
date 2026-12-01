package de.quickmenu;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;

/**
 * Alle Aufrufe an Minecraft-Code, die sich zwischen den 26.x-Versionen aendern koennen,
 * sind hier gebuendelt und per Reflection geloest. Dadurch laeuft dieselbe Mod-Datei
 * auf mehreren Versionen (26.1 bis 26.3). Ab Minecraft 26.1 ist der Code nicht mehr
 * obfuskiert, die Namen sind also zur Laufzeit lesbar.
 */
final class Compat {
	private Compat() {
	}

	// ---------- Hilfsfunktionen ----------

	private static Object getField(Object target, String name) throws ReflectiveOperationException {
		for (Class<?> c = target.getClass(); c != null; c = c.getSuperclass()) {
			try {
				Field f = c.getDeclaredField(name);
				f.setAccessible(true);
				return f.get(target);
			} catch (NoSuchFieldException ignored) {
				// in der Elternklasse weitersuchen
			}
		}
		throw new NoSuchFieldException(name);
	}

	private static Method findMethod(Class<?> type, String name, int paramCount) {
		for (Class<?> c = type; c != null; c = c.getSuperclass()) {
			for (Method m : c.getDeclaredMethods()) {
				if (m.getName().equals(name) && m.getParameterCount() == paramCount) {
					m.setAccessible(true);
					return m;
				}
			}
		}
		return null;
	}

	// ---------- Bildschirme ----------

	/** Oeffnet einen Bildschirm (null = alle Bildschirme schliessen). */
	static void openScreen(Minecraft mc, Screen screen) {
		// Neuere Versionen (26.3): mc.gui.setScreen(...)
		try {
			Object gui = getField(mc, "gui");
			Method m = findMethod(gui.getClass(), "setScreen", 1);
			if (m != null) {
				m.invoke(gui, screen);
				return;
			}
		} catch (ReflectiveOperationException ignored) {
			// naechste Variante probieren
		}
		// Aeltere Versionen (26.1): mc.setScreen(...)
		try {
			Method m = findMethod(mc.getClass(), "setScreen", 1);
			if (m != null) {
				m.invoke(mc, screen);
				return;
			}
		} catch (ReflectiveOperationException e) {
			QuickMenuClient.LOGGER.error("Konnte Bildschirm nicht oeffnen", e);
			return;
		}
		QuickMenuClient.LOGGER.error("Keine passende setScreen-Methode gefunden");
	}

	/** Aktuell offener Bildschirm oder null. */
	static Screen currentScreen(Minecraft mc) {
		try {
			Object gui = getField(mc, "gui");
			Method m = findMethod(gui.getClass(), "screen", 0);
			if (m != null) {
				return (Screen) m.invoke(gui);
			}
		} catch (ReflectiveOperationException ignored) {
			// naechste Variante probieren
		}
		try {
			return (Screen) getField(mc, "screen");
		} catch (ReflectiveOperationException ignored) {
			// naechste Variante probieren
		}
		try {
			Method m = findMethod(mc.getClass(), "screen", 0);
			if (m != null) {
				return (Screen) m.invoke(mc);
			}
		} catch (ReflectiveOperationException ignored) {
			// nichts gefunden
		}
		return null;
	}

	// ---------- Items droppen ----------

	/**
	 * Wirft den kompletten Stack eines Spieler-Inventar-Slots weg.
	 *
	 * @param inventoryIndex 0-8 = Hotbar, 9-35 = Hauptinventar (wie Inventory#getItem)
	 */
	static void dropInventorySlot(Minecraft mc, LocalPlayer player, int inventoryIndex) {
		// Slot-Nummern im InventoryMenu: 9-35 = Hauptinventar, 36-44 = Hotbar
		int menuSlot = inventoryIndex < 9 ? 36 + inventoryIndex : inventoryIndex;
		int containerId = player.inventoryMenu.containerId;
		Object gameMode = mc.gameMode;
		if (gameMode == null) {
			return;
		}

		// Methodenname und Enum-Typ unterscheiden sich je nach Version
		// (handleContainerInput + ContainerInput  /  handleInventoryMouseClick + ClickType)
		for (Method m : gameMode.getClass().getMethods()) {
			String name = m.getName();
			if (!name.equals("handleContainerInput") && !name.equals("handleInventoryMouseClick")) {
				continue;
			}
			Class<?>[] types = m.getParameterTypes();
			if (types.length != 5 || !types[3].isEnum()) {
				continue;
			}
			Object throwConstant = null;
			for (Object constant : types[3].getEnumConstants()) {
				if (((Enum<?>) constant).name().equals("THROW")) {
					throwConstant = constant;
					break;
				}
			}
			if (throwConstant == null) {
				continue;
			}
			try {
				// Button 1 = ganzen Stack werfen (wie Strg+Q), Button 0 = nur ein Item
				m.invoke(gameMode, containerId, menuSlot, 1, throwConstant, player);
				return;
			} catch (ReflectiveOperationException e) {
				QuickMenuClient.LOGGER.error("Drop fehlgeschlagen", e);
				return;
			}
		}
		QuickMenuClient.LOGGER.error("Keine passende Methode zum Droppen gefunden");
	}

	// ---------- Zwischenablage ----------

	/** Kopiert Text in die Zwischenablage. */
	static void copyToClipboard(Minecraft mc, String text) {
		try {
			Object handler = getField(mc, "keyboardHandler");
			Method m = findMethod(handler.getClass(), "setClipboard", 1);
			if (m != null) {
				m.invoke(handler, text);
			}
		} catch (ReflectiveOperationException e) {
			QuickMenuClient.LOGGER.error("Kopieren fehlgeschlagen", e);
		}
	}

	// ---------- Ausgewaehlter Hotbar-Slot ----------

	/** Index (0-8) des Hotbar-Slots, der gerade in der Hand ist. */
	static int selectedSlot(LocalPlayer player) {
		Object inventory = player.getInventory();
		Method m = findMethod(inventory.getClass(), "getSelectedSlot", 0);
		try {
			if (m != null) {
				return (int) m.invoke(inventory);
			}
			return (int) getField(inventory, "selected");
		} catch (ReflectiveOperationException e) {
			return -1;
		}
	}
}
