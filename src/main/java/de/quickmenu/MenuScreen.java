package de.quickmenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Das Hauptmenue: ein Schalter pro Funktion (und ggf. ein Button fuer deren Einstellungen). */
public class MenuScreen extends Screen {
	private final Screen parent;

	public MenuScreen(Screen parent) {
		super(Component.literal("QuickMenu"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int width = 240;
		int x = this.width / 2 - width / 2;
		int y = this.height / 5;

		for (Feature feature : Features.ALL) {
			addRenderableWidget(Button.builder(label(feature), button -> {
				Config.setEnabled(feature, !Config.isEnabled(feature));
				button.setMessage(label(feature));
			}).bounds(x, y, width, 20).build());
			y += 24;

			if (feature.configScreen() != null) {
				addRenderableWidget(Button.builder(Component.literal("   > " + feature.title() + ": Auswahl öffnen"), button -> {
					Compat.openScreen(this.minecraft, feature.configScreen().apply(this));
				}).bounds(x, y, width, 20).build());
				y += 24;
			}
		}

		y += 10;
		addRenderableWidget(Button.builder(Component.literal("Fertig"), button -> onClose())
				.bounds(x, y, width, 20).build());
	}

	private static Component label(Feature feature) {
		return Component.literal(feature.title() + ": " + (Config.isEnabled(feature) ? "AN" : "AUS"));
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		graphics.text(this.font, this.title, this.width / 2 - this.font.width(this.title) / 2,
				this.height / 5 - 20, 0xFFFFFFFF, true);
		String hint = "Markierte Slots werden mit Doppel-Q gedroppt.";
		graphics.text(this.font, hint, this.width / 2 - this.font.width(hint) / 2,
				this.height - 20, 0xFFAAAAAA, false);
	}

	@Override
	public void onClose() {
		Compat.openScreen(this.minecraft, this.parent);
	}
}
