package de.quickmenu;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Basis fuer alle Fenster im QuickMenu-Design. Alle Bedienelemente sind unsichtbare Klickflaechen
 * (Buttons, die nicht selbst gezeichnet werden); das Aussehen zeichnen wir selbst mit den Theme-Farben.
 */
public abstract class ThemedScreen extends Screen {
	protected final Screen parent;
	private final List<Field> fields = new ArrayList<>();

	private record Field(EditBox box, int h) {
	}

	protected ThemedScreen(String title, Screen parent) {
		super(Component.literal(title));
		this.parent = parent;
	}

	/** Am Anfang von init() aufrufen. */
	protected void begin() {
		this.fields.clear();
	}

	/** Unsichtbare Klickflaeche. */
	protected Button hit(int x, int y, int w, int h, Runnable action) {
		Button button = Button.builder(Component.empty(), b -> action.run()).bounds(x, y, w, h).build();
		addWidget(button);
		return button;
	}

	/** Eingabefeld im Design (eigener Hintergrund, Feld selbst ohne Rand). */
	protected EditBox field(int x, int y, int w, int h, String hint) {
		EditBox box = new EditBox(this.font, x + 5, y + (h - 8) / 2, w - 10, 10, Component.literal(hint));
		box.setBordered(false);
		box.setHint(Component.literal(hint));
		addWidget(box);
		this.fields.add(new Field(box, h));
		return box;
	}

	protected static boolean inside(int mx, int my, int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}

	protected static boolean over(Button b, int mx, int my) {
		return b.visible && inside(mx, my, b.getX(), b.getY(), b.getWidth(), b.getHeight());
	}

	/** Fenster-Hintergrund mit Titelleiste. */
	protected void drawPanel(GuiGraphicsExtractor g, int left, int top, int right, int bottom, String title) {
		Ui.box(g, left, top, right, bottom, Theme.panel(), Theme.border());
		Ui.sheen(g, left + 1, top + 25, right - 1, top + 25 + (bottom - top) / 3);
		Ui.fill(g, left + 1, top + 1, right - 1, top + 24, Theme.header());
		Ui.fill(g, left + 1, top + 24, right - 1, top + 25, Theme.border());
		Ui.fill(g, left + 8, top + 7, left + 10, top + 17, Theme.accent());
		Ui.textShadow(g, this.font, title, left + 14, top + 8, Theme.TEXT);
	}

	/** Zeichnet eine Klickflaeche als Knopf. primary = in Akzentfarbe. */
	protected void drawButton(GuiGraphicsExtractor g, Button b, String label, boolean primary, int mx, int my) {
		if (!b.visible) {
			return;
		}
		boolean hover = over(b, mx, my);
		int x = b.getX();
		int y = b.getY();
		int w = b.getWidth();
		int h = b.getHeight();
		int fill;
		int text;
		if (primary) {
			fill = hover ? Theme.argb(Theme.mix(Config.accentRgb(), 0xFFFFFF, 0.2f), 0xFF) : Theme.accent();
			text = Theme.onAccent();
		} else {
			fill = hover ? Theme.tileHover() : Theme.tile();
			text = Theme.TEXT;
		}
		Ui.box(g, x, y, x + w, y + h, fill, primary ? fill : (hover ? Theme.accentBorder() : Theme.border()));
		int tw = Ui.width(this.font, label);
		Ui.text(g, this.font, label, x + (w - tw) / 2, y + (h - 8) / 2, text);
	}

	/** Zeichnet den Inhalt des Fensters (nach dem Hintergrund). */
	protected abstract void paint(GuiGraphicsExtractor g, int mx, int my, float delta);

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		paint(graphics, mouseX, mouseY, delta);
		for (Field f : this.fields) {
			int bx = f.box().getX() - 5;
			int by = f.box().getY() - (f.h() - 8) / 2;
			Ui.box(graphics, bx, by, bx + f.box().getWidth() + 10, by + f.h(), Theme.tile(),
					f.box().isFocused() ? Theme.accentBorder() : Theme.border());
			f.box().extractRenderState(graphics, mouseX, mouseY, delta);
		}
	}

	@Override
	public void onClose() {
		Compat.openScreen(this.minecraft, this.parent);
	}
}
