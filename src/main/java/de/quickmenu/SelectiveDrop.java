package de.quickmenu;

import java.util.ArrayDeque;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

/**
 * Logik fuer "Selektives Droppen":
 * Im Menue werden Inventar-Slots markiert. Doppel-Q (zweimal schnell die Drop-Taste)
 * wirft dann alle markierten Slots weg. Solange Slots markiert sind, wirft ein einzelnes Q
 * nichts mehr (siehe LocalPlayerMixin), damit der Item in der Hand nicht ausversehen fliegt.
 */
public final class SelectiveDrop {
	public static final int SLOT_COUNT = 36;

	private static final boolean[] MARKED = new boolean[SLOT_COUNT];
	private static final ArrayDeque<Integer> QUEUE = new ArrayDeque<>();

	/** Pro Tick werden nur wenige Slots geworfen, um nicht viele Pakete auf einmal zu senden. */
	private static final int DROPS_PER_TICK = 3;

	private static boolean wasDown = false;
	private static long lastPressMillis = 0;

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
		return Config.isEnabled(Features.SELECTIVE_DROP) && hasMarks();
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
			if (hasMarks() && now - lastPressMillis <= Config.doubleTapMillis()) {
				lastPressMillis = 0;
				dropMarked(player);
			} else {
				lastPressMillis = now;
			}
		}
		wasDown = down;
	}

	private static void dropMarked(LocalPlayer player) {
		int count = 0;
		for (int slot = 0; slot < SLOT_COUNT; slot++) {
			if (MARKED[slot] && !player.getInventory().getItem(slot).isEmpty()) {
				QUEUE.add(slot);
				count++;
			}
		}
		clear();
		player.sendSystemMessage(Component.literal("QuickMenu: " + count + " Slot(s) werden gedroppt."));
	}
}
