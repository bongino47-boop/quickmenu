package de.quickmenu;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Warnt einmal, wenn die Totem-Anzahl (Inventar + Nebenhand) auf 2 oder weniger faellt.
 * Erst wenn du wieder mehr als 2 hast, wird die Warnung neu scharf gestellt.
 */
public final class TotemWarning {
	private static final int WARN_AT = 2;

	private static boolean armed = false;
	private static int tickCounter = 0;

	private TotemWarning() {
	}

	public static void tick(Minecraft mc) {
		LocalPlayer player = mc.player;
		if (player == null || !Config.isEnabled(Features.TOTEM_WARNING)) {
			armed = false;
			return;
		}
		// nur einmal pro Sekunde pruefen
		if (++tickCounter % 20 != 0) {
			return;
		}

		int count = 0;
		Inventory inventory = player.getInventory();
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			ItemStack stack = inventory.getItem(i);
			if (stack.is(Items.TOTEM_OF_UNDYING)) {
				count += stack.getCount();
			}
		}

		if (count > WARN_AT) {
			armed = true;
		} else if (armed) {
			armed = false;
			player.sendSystemMessage(Component
					.literal("QuickMenu: Nur noch " + count + " Totem(s) übrig!")
					.withStyle(ChatFormatting.GOLD));
		}
	}
}
