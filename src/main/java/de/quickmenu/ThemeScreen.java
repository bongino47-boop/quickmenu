package de.quickmenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;

/** Design-Einstellungen: Akzentfarbe, Hintergrund, Deckkraft. Aenderungen gelten sofort. */
public class ThemeScreen extends ThemedScreen {
	private static final int SW = 20;
	private static final int SG = 4;

	private int left;
	private int top;
	private int right;
	private int bottom;
	private final Button[] accentHits = new Button[Theme.ACCENTS.length];
	private final Button[] bgHits = new Button[Theme.BGS.length];
	private Button minus;
	private Button plus;
	private Button back;
	private Button glassHit;
	private EditBox hex;

	public ThemeScreen(Screen parent) {
		super("Design", parent);
	}

	@Override
	protected void init() {
		begin();
		int panelW = 270;
		this.left = this.width / 2 - panelW / 2;
		this.right = this.left + panelW;
		this.top = Math.max(4, this.height / 2 - 100);
		this.bottom = this.top + 226;

		int x0 = this.left + 12;
		int y = this.top + 44;
		for (int i = 0; i < Theme.ACCENTS.length; i++) {
			final int index = i;
			this.accentHits[i] = hit(x0 + i * (SW + SG), y, SW, SW, () -> {
				Config.setAccentHex(String.format("%06X", Theme.ACCENTS[index]));
				this.hex.setValue(Config.accentHex());
			});
		}

		this.hex = field(x0 + 56, y + 28, 70, 16, "3EE0A8");
		this.hex.setMaxLength(7);
		this.hex.setValue(Config.accentHex());
		this.hex.setResponder(text -> Config.setAccentHex(text));

		int y2 = this.top + 118;
		for (int i = 0; i < Theme.BGS.length; i++) {
			final int index = i;
			this.bgHits[i] = hit(x0 + i * (SW + SG), y2, SW, SW, () -> Config.setBackground(index));
		}

		int yg = this.top + 154;
		this.glassHit = hit(x0, yg, 238, 20, () -> Config.setGlass(!Config.glass()));

		int y3 = this.top + 186;
		this.minus = hit(x0 + 70, y3, 22, 18, () -> Config.setOpacity(Config.opacity() - 10));
		this.plus = hit(x0 + 130, y3, 22, 18, () -> Config.setOpacity(Config.opacity() + 10));
		this.back = hit(this.right - 12 - 70, y3, 70, 18, this::onClose);
	}

	@Override
	protected void paint(GuiGraphicsExtractor g, int mx, int my, float delta) {
		drawPanel(g, this.left, this.top, this.right, this.bottom, "Design");
		int x0 = this.left + 12;

		Ui.text(g, this.font, "Akzentfarbe", x0, this.top + 32, Theme.MUTED);
		for (int i = 0; i < Theme.ACCENTS.length; i++) {
			boolean selected = Config.accentRgb() == Theme.ACCENTS[i];
			Button b = this.accentHits[i];
			Ui.box(g, b.getX(), b.getY(), b.getX() + SW, b.getY() + SW, 0xFF000000 | Theme.ACCENTS[i],
					selected ? 0xFFFFFFFF : (over(b, mx, my) ? Theme.MUTED : Theme.border()));
		}
		Ui.text(g, this.font, "Eigene Farbe  #", x0, this.top + 44 + 28 + 4, Theme.MUTED);
		int preview = this.left + 12 + 56 + 76;
		Ui.box(g, preview, this.top + 44 + 28, preview + 16, this.top + 44 + 28 + 16,
				Theme.accent(), Theme.border());

		Ui.text(g, this.font, "Hintergrund", x0, this.top + 106, Theme.MUTED);
		for (int i = 0; i < Theme.BGS.length; i++) {
			boolean selected = Config.background() == i;
			Button b = this.bgHits[i];
			Ui.box(g, b.getX(), b.getY(), b.getX() + SW, b.getY() + SW, 0xFF000000 | Theme.BGS[i],
					selected ? Theme.accent() : (over(b, mx, my) ? Theme.MUTED : Theme.border()));
		}
		Ui.text(g, this.font, Theme.BG_NAMES[Config.background()],
				x0 + Theme.BGS.length * (SW + SG) + 4, this.top + 118 + 6, Theme.TEXT);

		boolean glass = Config.glass();
		boolean gh = over(this.glassHit, mx, my);
		Ui.box(g, x0, this.top + 154, x0 + 238, this.top + 174, gh ? Theme.tileHover() : Theme.tile(),
				glass ? Theme.accentBorder() : Theme.border());
		Ui.text(g, this.font, "Glas-Effekt (durchsichtig)", x0 + 8, this.top + 160, Theme.TEXT);
		int px = x0 + 238 - 30;
		Ui.rounded(g, px, this.top + 159, px + 22, this.top + 169, glass ? Theme.accent() : 0xFF3A3D44);
		int kx = glass ? px + 13 : px + 1;
		Ui.rounded(g, kx, this.top + 160, kx + 8, this.top + 168, 0xFFFFFFFF);

		Ui.text(g, this.font, "Deckkraft", x0, this.top + 190, Theme.MUTED);
		drawButton(g, this.minus, "-", false, mx, my);
		String pct = Config.opacity() + " %";
		Ui.text(g, this.font, pct, x0 + 70 + 22 + (38 - Ui.width(this.font, pct)) / 2, this.top + 190, Theme.TEXT);
		drawButton(g, this.plus, "+", false, mx, my);
		drawButton(g, this.back, "Fertig", true, mx, my);
	}
}
