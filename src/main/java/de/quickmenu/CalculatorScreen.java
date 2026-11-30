package de.quickmenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;

/** Ein kleiner Taschenrechner. Tippen oder Tasten anklicken, das Ergebnis steht live darunter. */
public class CalculatorScreen extends ThemedScreen {
	private static final String[][] KEYS = {
			{ "7", "8", "9", "/" },
			{ "4", "5", "6", "*" },
			{ "1", "2", "3", "-" },
			{ "0", ".", "^", "+" },
			{ "(", ")", "C", "=" },
	};
	private static final int KW = 44;
	private static final int KH = 20;
	private static final int KG = 4;

	private EditBox input;
	private String result = "";
	private boolean error = false;
	private int left;
	private int top;
	private int right;
	private int bottom;
	private final Button[][] keyHits = new Button[KEYS.length][4];
	private Button back;

	public CalculatorScreen(Screen parent) {
		super("Rechner", parent);
	}

	@Override
	protected void init() {
		begin();
		int inner = 4 * KW + 3 * KG;
		int panelW = inner + 24;
		this.left = this.width / 2 - panelW / 2;
		this.right = this.left + panelW;
		this.top = Math.max(4, this.height / 2 - 115);
		this.bottom = this.top + 34 + 22 + 22 + KEYS.length * (KH + KG) + 30;

		int x0 = this.left + 12;
		int y = this.top + 32;
		this.input = field(x0, y, inner, 20, "z.B. 12*(3+4)");
		this.input.setMaxLength(60);
		this.input.setResponder(text -> update());
		setInitialFocus(this.input);
		y += 22 + 22;

		for (int r = 0; r < KEYS.length; r++) {
			for (int c = 0; c < 4; c++) {
				final String key = KEYS[r][c];
				this.keyHits[r][c] = hit(x0 + c * (KW + KG), y + r * (KH + KG), KW, KH, () -> press(key));
			}
		}
		this.back = hit(x0, y + KEYS.length * (KH + KG) + 2, inner, 18, this::onClose);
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
	protected void paint(GuiGraphicsExtractor g, int mx, int my, float delta) {
		drawPanel(g, this.left, this.top, this.right, this.bottom, "Rechner");
		String shown = this.result.isEmpty() ? "" : "= " + this.result;
		Ui.textShadow(g, this.font, shown, this.left + 14, this.top + 32 + 26,
				this.error ? Theme.MUTED : Theme.accent());
		for (int r = 0; r < KEYS.length; r++) {
			for (int c = 0; c < 4; c++) {
				String key = KEYS[r][c];
				boolean primary = key.equals("=");
				drawButton(g, this.keyHits[r][c], key, primary, mx, my);
			}
		}
		drawButton(g, this.back, "Zurück", false, mx, my);
	}
}
