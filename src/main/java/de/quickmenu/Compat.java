package de.quickmenu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.ContainerInput;

/**
 * Alle Aufrufe an Minecraft-Code, die sich zwischen Versionen am haeufigsten aendern,
 * sind hier gebuendelt. Wenn beim Kompilieren fuer eine andere Minecraft-Version etwas
 * nicht passt, muss in der Regel nur diese Datei angepasst werden.
 */
final class Compat {
	private Compat() {
	}

	/** Oeffnet einen Bildschirm (null = alle Bildschirme schliessen). */
	static void openScreen(Minecraft mc, Screen screen) {
		mc.gui.setScreen(screen);
	}

	/** Aktuell offener Bildschirm oder null. */
	static Screen currentScreen(Minecraft mc) {
		return mc.gui.screen();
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
		mc.gameMode.handleContainerInput(player.inventoryMenu.containerId, menuSlot, 1, ContainerInput.THROW, player);
	}
}
