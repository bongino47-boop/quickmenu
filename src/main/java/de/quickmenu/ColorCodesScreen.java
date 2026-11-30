package de.quickmenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;

/** Farbcodes: Text mit &-Codes bauen, Vorschau sehen und kopieren. */
public class ColorCodesScreen extends ThemedScreen {
	private static final String CODES = "0123456789abcdef";
	private static final int[] COLORS = {
			0x000000, 0x0000AA, 0x00AA00, 0x00AAAA, 0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA,
			0x555555, 0x5555FF, 0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF };
	private static final String[] FORMAT_CODES = { "l", "o", "n", "m", "r" };
	private static final String[] FORMAT_NAMES = { "Fett", "Kursiv", "Unterstr.", "Durchstr.", "Reset" };

	private int left;
	private int top;
	private int right;
	private int bottom;
	private EditBox input;
	private final Button[] colorHits = new Button[16];
	private final Button[] formatHits = new Button[FORMAT_CODES.length];
	private Button copy;
	private Button back;
	private boolean copied = false;

	public ColorCodesScreen(Screen parent) {
		super("Farbcodes", parent);
	}

	@Override
	protected void init() {
		begin();
		int panelW = 296;
		this.left = this.width / 2 - panelW / 2;
		this.right = this.left + panelW;
		this.top = Math.max(4, this.height / 2 - 105);
		this.bottom = this.top + 210;
		int x0 = this.left + 12;
		int inner = panelW - 24;

		int y = this.top + 32;
		this.input = field(x0, y, inner, 20, "Text mit &-Farbcodes, z.B. &aHallo &lWelt");
		this.input.setMaxLength(120);
		this.input.setResponder(text -> this.copied = false);
		setInitialFocus(this.input);

		y += 30;
		for (int i = 0; i < 16; i++) {
			final int index = i;
			this.colorHits[i] = hit(x0 + (i % 8) * 35, y + (i / 8) * 24, 31, 20,
					() -> this.input.insertText("&" + CODES.charAt(index)));
		}
		y += 52;
		for (int i = 0; i < FORMAT_CODES.length; i++) {
			final int index = i;
			this.formatHits[i] = hit(x0 + i * 56, y, 52, 18, () -> this.input.insertText("&" + FORMAT_CODES[index]));
		}

		int yb = this.bottom - 28;
		this.copy = hit(x0, yb, inner / 2 - 2, 18, () -> {
			Compat.copyToClipboard(this.minecraft, this.input.getValue());
			this.copied = true;
		});
		this.back = hit(x0 + inner / 2 + 2, yb, inner / 2 - 2, 18, this::onClose);
	}

	private static String toLegacy(String text) {
		StringBuilder out = new StringBuilder();
		for (int i = 0; i < text.length(); i++) {
			char c = text.charAt(i);
			if (c == '&' && i + 1 < text.length() && "0123456789abcdefklmnorABCDEFKLMNOR".indexOf(text.charAt(i + 1)) >= 0) {
				out.append('§');
			} else {
				out.append(c);
			}
		}
		return out.toString();
	}

	@Override
	protected void paint(GuiGraphicsExtractor g, int mx, int my, float delta) {
		drawPanel(g, this.left, this.top, this.right, this.bottom, "Farbcodes");

		for (int i = 0; i < 16; i++) {
			Button b = this.colorHits[i];
			boolean hover = over(b, mx, my);
			Ui.box(g, b.getX(), b.getY(), b.getX() + 31, b.getY() + 20, 0xFF000000 | COLORS[i],
					hover ? 0xFFFFFFFF : Theme.border());
			int textColor = (i == 0 || i == 1 || i == 4 || i == 5 || i == 8 || i == 9 || i == 2 || i == 3) ? 0xFFFFFFFF : 0xFF000000;
			Ui.text(g, this.font, "&" + CODES.charAt(i), b.getX() + 9, b.getY() + 6, textColor);
		}
		for (int i = 0; i < FORMAT_CODES.length; i++) {
			drawButton(g, this.formatHits[i], FORMAT_NAMES[i], false, mx, my);
		}

		int py = this.formatHits[0].getY() + 24;
		Ui.box(g, this.left + 12, py, this.right - 12, py + 22, 0xFF2B2D31, Theme.border());
		String preview = this.input.getValue().isEmpty() ? "Vorschau" : toLegacy(this.input.getValue());
		Ui.text(g, this.font, preview, this.left + 18, py + 7, this.input.getValue().isEmpty() ? Theme.MUTED : 0xFFFFFFFF);

		drawButton(g, this.copy, this.copied ? "Kopiert!" : "Kopieren", true, mx, my);
		drawButton(g, this.back, "Zurück", false, mx, my);
	}
}
