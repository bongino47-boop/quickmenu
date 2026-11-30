package de.quickmenu;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Warnt einmal, wenn das Werkzeug in der Hand unter 5 % Haltbarkeit faellt. */
public final class ToolWarning {
	private static ItemStack warned = ItemStack.EMPTY;
	private static int tickCounter = 0;

	private ToolWarning() {
	}

	public static void tick(Minecraft mc) {
		LocalPlayer player = mc.player;
		if (player == null || !Config.isEnabled(Features.TOOL_WARNING)) {
			warned = ItemStack.EMPTY;
			return;
		}
		if (++tickCounter % 10 != 0) {
			return;
		}
		ItemStack stack = player.getMainHandItem();
		if (stack.isEmpty() || !stack.isDamageableItem()) {
			return;
		}
		int left = stack.getMaxDamage() - stack.getDamageValue();
		boolean low = left * 20 < stack.getMaxDamage();
		if (!low) {
			if (stack == warned) {
				warned = ItemStack.EMPTY;
			}
			return;
		}
		if (stack != warned) {
			warned = stack;
			player.sendSystemMessage(Component
					.literal("QuickMenu: " + stack.getHoverName().getString()
							+ " geht gleich kaputt (noch " + left + " Haltbarkeit)!")
					.withStyle(ChatFormatting.RED));
		}
	}
}
