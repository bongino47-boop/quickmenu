package de.quickmenu;

import net.minecraft.client.Minecraft;

/** Ruft einmal pro Client-Tick alle Module auf, die im Hintergrund arbeiten. */
public final class Modules {
	private Modules() {
	}

	public static void tick(Minecraft mc) {
		SelectiveDrop.tick(mc);
		ArmorWarning.tick(mc);
		TotemWarning.tick(mc);
		ToolWarning.tick(mc);
	}
}
