package de.quickmenu;

import java.util.ArrayDeque;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/**
 * Logik fuer "Selektives Droppen":
 * Im Menue werden Inventar-Slots markiert = geschuetzt. Haelt man ein markiertes Item in der Hand,
 * wirft ein einzelnes Q nichts (siehe LocalPlayerMixin); erst Doppel-Q wirft genau dieses Item
 * in der Hand weg. Nicht markierte Items werfen mit Q ganz normal.
 */
public final class SelectiveDrop {
	public static final int SLOT_COUNT = 36;

	private static final boolean[] MARKED = new boolean[SLOT_COUNT];
	private static final ArrayDeque<Integer> QUEUE = new ArrayDeque<>();

	/** Pro Tick werden nur wenige Slots geworfen, um nicht viele Pakete auf einmal zu senden. */
	private static final int DROPS_PER_TICK = 3;

	private static boolean wasDown = false;
	private static long lastPressMillis = 0;
	private static int lastPressSlot = -1;

	private SelectiveDrop() {
	}

	public static boolean isMarked(int slot) {
		return slot >= 0 && slot < SLOT_COUNT && MARKED[slot];
	}

	public static void toggle(int slot) {
		if (slot >= 0 && slot < SLOT_COUNT) {
			MARKED[slot] = !MARKED[slot];
		}
	}

	public static void clear() {
		for (int i = 0; i < SLOT_COUNT; i++) {
			MARKED[i] = false;
		}
	}

	public static boolean hasMarks() {
		for (boolean marked : MARKED) {
			if (marked) {
				return true;
			}
		}
		return false;
	}

	/** Wird vom Mixin abgefragt: soll das normale Einzel-Q gerade ignoriert werden? */
	public static boolean shouldSuppressVanillaDrop() {
		if (!Config.isEnabled(Features.SELECTIVE_DROP)) {
			return false;
		}
		Minecraft mc = Minecraft.getInstance();
		return mc.player != null && isMarked(Compat.selectedSlot(mc.player));
	}

	/** Einmal pro Client-Tick aufrufen. */
	public static void tick(Minecraft mc) {
		LocalPlayer player = mc.player;
		if (player == null || !Config.isEnabled(Features.SELECTIVE_DROP)) {
			QUEUE.clear();
			wasDown = false;
			return;
		}

		// Warteschlange abarbeiten
		for (int i = 0; i < DROPS_PER_TICK && !QUEUE.isEmpty(); i++) {
			Compat.dropInventorySlot(mc, player, QUEUE.poll());
		}

		// Doppel-Q erkennen: nur im Spiel (kein offenes Menue) und nur bei neuem Tastendruck
		boolean down = Compat.currentScreen(mc) == null && mc.options.keyDrop.isDown();
		if (down && !wasDown) {
			long now = System.currentTimeMillis();
			int held = Compat.selectedSlot(player);
			if (isMarked(held)) {
				if (held == lastPressSlot && now - lastPressMillis <= Config.doubleTapMillis()) {
					lastPressMillis = 0;
					lastPressSlot = -1;
					dropHeld(player, held);
				} else {
					lastPressMillis = now;
					lastPressSlot = held;
				}
			} else {
				lastPressSlot = -1;
			}
		}
		wasDown = down;
	}

	/** Wirft nur das Item in der Hand (Stack) weg; der Slot ist danach nicht mehr markiert. */
	private static void dropHeld(LocalPlayer player, int slot) {
		if (!player.getInventory().getItem(slot).isEmpty()) {
			QUEUE.add(slot);
		}
		MARKED[slot] = false;
	}
}
