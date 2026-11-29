package de.quickmenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Ein kleiner Taschenrechner. Tippen oder Tasten anklicken, Ergebnis steht live darunter. */
public class CalculatorScreen extends Screen {
	private static final String[][] KEYS = {
			{ "7", "8", "9", "/" },
			{ "4", "5", "6", "*" },
			{ "1", "2", "3", "-" },
			{ "0", ".", "^", "+" },
			{ "(", ")", "C", "=" },
	};

	private final Screen parent;
	private EditBox input;
	private String result = "";
	private boolean error = false;
	private int boxLeft;
	private int boxTop;

	public CalculatorScreen(Screen parent) {
		super(Component.literal("Rechner"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int keyW = 40;
		int keyH = 20;
		int gap = 3;
		int pad = 8;
		int totalW = 4 * keyW + 3 * gap;
		this.boxLeft = this.width / 2 - totalW / 2 - pad;
		this.boxTop = Math.max(6, this.height / 2 - 100);
		int left = this.boxLeft + pad;
		int y = this.boxTop + 30;

		this.input = new EditBox(this.font, left, y, totalW, 18, Component.literal("Rechnung"));
		this.input.setMaxLength(60);
		this.input.setHint(Component.literal("z.B. 12*(3+4)"));
		this.input.setResponder(text -> update());
		addRenderableWidget(this.input);
		setInitialFocus(this.input);
		y += 40;

		for (String[] row : KEYS) {
			for (int c = 0; c < row.length; c++) {
				final String key = row[c];
				addRenderableWidget(Button.builder(Component.literal(key), b -> press(key))
						.bounds(left + c * (keyW + gap), y, keyW, keyH).build());
			}
			y += keyH + gap;
		}

		addRenderableWidget(Button.builder(Component.literal("Zurück"), b -> onClose())
				.bounds(left, y + 4, totalW, 20).build());
		update();
	}

	private void press(String key) {
		switch (key) {
			case "C" -> this.input.setValue("");
			case "=" -> {
				if (!this.result.isEmpty() && !this.error) {
					this.input.setValue(this.result);
				}
			}
			default -> this.input.insertText(key);
		}
	}

	private void update() {
		String text = this.input.getValue();
		if (text.isBlank()) {
			this.result = "";
			this.error = false;
			return;
		}
		try {
			this.result = Calc.format(Calc.eval(text));
			this.error = false;
		} catch (RuntimeException e) {
			this.result = "...";
			this.error = true;
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		int right = this.width - this.boxLeft;
		graphics.fill(this.boxLeft, this.boxTop, right, this.boxTop + 24, 0xFF1E1E1E);
		graphics.fill(this.boxLeft, this.boxTop + 23, right, this.boxTop + 24, 0xFF55FF55);
		graphics.outline(this.boxLeft, this.boxTop, right - this.boxLeft, 226, 0xFF555555);
		graphics.text(this.font, this.title, this.boxLeft + 8, this.boxTop + 8, 0xFFFFFFFF, true);

		String shown = this.result.isEmpty() ? "" : "= " + this.result;
		graphics.text(this.font, shown, this.boxLeft + 10, this.boxTop + 54, this.error ? 0xFF888888 : 0xFF55FF55, true);
	}

	@Override
	public void onClose() {
		Compat.openScreen(this.minecraft, this.parent);
	}
}
