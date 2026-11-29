package de.quickmenu;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/** Warnt einmal pro Rüstungsteil, wenn die Haltbarkeit unter 10 % faellt. */
public final class ArmorWarning {
	private static final EquipmentSlot[] SLOTS = {
			EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };
	private static final boolean[] WARNED = new boolean[SLOTS.length];

	private static int tickCounter = 0;

	private ArmorWarning() {
	}

	public static void tick(Minecraft mc) {
		LocalPlayer player = mc.player;
		if (player == null || !Config.isEnabled(Features.ARMOR_WARNING)) {
			java.util.Arrays.fill(WARNED, false);
			return;
		}
		// nur einmal pro Sekunde pruefen
		if (++tickCounter % 20 != 0) {
			return;
		}
		for (int i = 0; i < SLOTS.length; i++) {
			ItemStack stack = player.getItemBySlot(SLOTS[i]);
			if (stack.isEmpty() || !stack.isDamageableItem()) {
				WARNED[i] = false;
				continue;
			}
			int left = stack.getMaxDamage() - stack.getDamageValue();
			boolean low = left * 10 < stack.getMaxDamage();
			if (low && !WARNED[i]) {
				WARNED[i] = true;
				player.sendSystemMessage(Component
						.literal("QuickMenu: " + stack.getHoverName().getString()
								+ " ist fast kaputt (noch " + left + " Haltbarkeit)!")
						.withStyle(ChatFormatting.RED));
			} else if (!low) {
				WARNED[i] = false;
			}
		}
	}
}
