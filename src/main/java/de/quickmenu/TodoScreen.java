package de.quickmenu;

import java.util.List;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Eine einfache To-do-Liste. Die Eintraege bleiben in config/quickmenu.json gespeichert. */
public class TodoScreen extends Screen {
	private static final int MAX_ENTRIES = 8;

	private final Screen parent;
	private EditBox input;
	private int boxLeft;
	private int boxTop;
	private int listTop;

	public TodoScreen(Screen parent) {
		super(Component.literal("To-do-Liste"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int innerW = Math.min(this.width - 36, 280);
		int pad = 8;
		this.boxLeft = this.width / 2 - innerW / 2 - pad;
		this.boxTop = Math.max(6, this.height / 2 - 110);
		int left = this.boxLeft + pad;
		int y = this.boxTop + 30;

		this.input = new EditBox(this.font, left, y, innerW - 82, 18, Component.literal("Aufgabe"));
		this.input.setMaxLength(60);
		this.input.setHint(Component.literal("Neue Aufgabe ..."));
		addRenderableWidget(this.input);
		setInitialFocus(this.input);

		addRenderableWidget(Button.builder(Component.literal("Hinzufügen"), b -> add())
				.bounds(left + innerW - 78, y - 1, 78, 20).build());
		y += 28;
		this.listTop = y;

		List<String> todos = Config.todos();
		for (int i = 0; i < todos.size() && i < MAX_ENTRIES; i++) {
			final int index = i;
			addRenderableWidget(Button.builder(Component.literal("x"), b -> {
				Config.todos().remove(index);
				Config.save();
				rebuildWidgets();
			}).bounds(left + innerW - 20, y + i * 22, 20, 20).build());
		}

		addRenderableWidget(Button.builder(Component.literal("Zurück"), b -> onClose())
				.bounds(left, this.listTop + MAX_ENTRIES * 22 + 6, innerW, 20).build());
	}

	private void add() {
		String text = this.input.getValue().trim();
		if (text.isEmpty() || Config.todos().size() >= MAX_ENTRIES) {
			return;
		}
		Config.todos().add(text);
		Config.save();
		rebuildWidgets();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		int right = this.width - this.boxLeft;
		graphics.fill(this.boxLeft, this.boxTop, right, this.boxTop + 24, 0xFF1E1E1E);
		graphics.fill(this.boxLeft, this.boxTop + 23, right, this.boxTop + 24, 0xFF55FF55);
		graphics.outline(this.boxLeft, this.boxTop, right - this.boxLeft, this.listTop + MAX_ENTRIES * 22 + 34 - this.boxTop,
				0xFF555555);
		graphics.text(this.font, this.title, this.boxLeft + 8, this.boxTop + 8, 0xFFFFFFFF, true);

		List<String> todos = Config.todos();
		for (int i = 0; i < todos.size() && i < MAX_ENTRIES; i++) {
			graphics.text(this.font, "- " + todos.get(i), this.boxLeft + 12, this.listTop + i * 22 + 6, 0xFFFFFFFF, false);
		}
		if (todos.isEmpty()) {
			graphics.text(this.font, "Noch nichts zu tun.", this.boxLeft + 12, this.listTop + 6, 0xFF888888, false);
		}
	}

	@Override
	public void onClose() {
		Compat.openScreen(this.minecraft, this.parent);
	}
}
