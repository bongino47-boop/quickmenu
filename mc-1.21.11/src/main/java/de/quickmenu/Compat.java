package de.quickmenu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.ClickType;

/**
 * Version fuer Minecraft 1.21.11: direkte Aufrufe (kein Reflection noetig),
 * weil diese Version genau eine feste API hat.
 */
final class Compat {
	private Compat() {
	}

	/** Oeffnet einen Bildschirm (null = alle Bildschirme schliessen). */
	static void openScreen(Minecraft mc, Screen screen) {
		mc.setScreen(screen);
	}

	/** Aktuell offener Bildschirm oder null. */
	static Screen currentScreen(Minecraft mc) {
		return mc.screen;
	}

	/**
	 * Wirft den kompletten Stack eines Spieler-Inventar-Slots weg.
	 *
	 * @param inventoryIndex 0-8 = Hotbar, 9-35 = Hauptinventar (wie Inventory#getItem)
	 */
	static void dropInventorySlot(Minecraft mc, LocalPlayer player, int inventoryIndex) {
		// Slot-Nummern im InventoryMenu: 9-35 = Hauptinventar, 36-44 = Hotbar
		int menuSlot = inventoryIndex < 9 ? 36 + inventoryIndex : inventoryIndex;
		// Button 1 = ganzen Stack werfen (wie Strg+Q), Button 0 = nur ein Item
		mc.gameMode.handleInventoryMouseClick(player.inventoryMenu.containerId, menuSlot, 1, ClickType.THROW, player);
	}

	/** Kopiert Text in die Zwischenablage. */
	static void copyToClipboard(Minecraft mc, String text) {
		mc.keyboardHandler.setClipboard(text);
	}

	/** Index (0-8) des Hotbar-Slots, der gerade in der Hand ist. */
	static int selectedSlot(LocalPlayer player) {
		return player.getInventory().getSelectedSlot();
	}
}
