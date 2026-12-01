package de.quickmenu;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;

/** Das Hauptmenue: Suchfeld, Kategorien als Spalten, Module als Kacheln mit Favoriten-Herz. */
public class MenuScreen extends ThemedScreen {
	private static final int GAP = 4;
	private static final int TILE_H = 32;
	private static final int HEADER_H = 30;
	private static final int FOOTER_H = 20;
	private static final int HEART_ON = 0xFFFF5A7A;
	private static final int HEART_OFF = 0xFF565A62;

	private final List<Tile> tiles = new ArrayList<>();
	private final List<Placed> placed = new ArrayList<>();
	private final List<Header> headers = new ArrayList<>();

	private EditBox search;
	private Button favButton;
	private Button designButton;
	private String filter = "";
	private boolean favOnly = false;

	private int left;
	private int right;
	private int top;
	private int bottom;

	private record Header(String text, int x, int y) {
	}

	private record Tile(Feature feature, Button main, Button heart, Button gear) {
	}

	private record Placed(Tile tile, int x, int y, int w) {
	}

	public MenuScreen(net.minecraft.client.gui.screens.Screen parent) {
		super("QuickMenu", parent);
	}

	@Override
	protected void init() {
		begin();
		this.tiles.clear();
		this.placed.clear();
		this.headers.clear();

		this.search = field(0, 0, 100, 18, "Suchen ... (einfach lostippen)");
		this.search.setValue(this.filter);
		this.search.setResponder(text -> {
			this.filter = text;
			layout();
		});
		setInitialFocus(this.search);

		this.favButton = hit(0, 0, 80, 18, () -> {
			this.favOnly = !this.favOnly;
			layout();
		});
		this.designButton = hit(0, 0, 54, 18,
				() -> Compat.openScreen(this.minecraft, new ThemeScreen(this)));

		for (Feature feature : Features.ALL) {
			// Reihenfolge ist wichtig: was zuerst hinzugefuegt wird, bekommt Klicks zuerst
			Button heart = hit(0, 0, 14, 12, () -> {
				Config.toggleFavorite(feature);
				layout();
			});
			Button gear = null;
			if (feature.toggleable() && feature.screen() != null) {
				gear = hit(0, 0, 18, 11,
						() -> Compat.openScreen(this.minecraft, feature.screen().apply(this)));
			}
			Button main = hit(0, 0, 50, TILE_H, () -> {
				if (feature.toggleable()) {
					Config.setEnabled(feature, !Config.isEnabled(feature));
				} else if (feature.screen() != null) {
					Compat.openScreen(this.minecraft, feature.screen().apply(this));
				}
			});
			this.tiles.add(new Tile(feature, main, heart, gear));
		}

		layout();
	}

	private boolean matches(Feature feature) {
		if (this.favOnly && !Config.isFavorite(feature)) {
			return false;
		}
		String f = this.filter.trim().toLowerCase(Locale.ROOT);
		if (f.isEmpty()) {
			return true;
		}
		return feature.title().toLowerCase(Locale.ROOT).contains(f)
				|| feature.subtitle().toLowerCase(Locale.ROOT).contains(f)
				|| feature.description().toLowerCase(Locale.ROOT).contains(f)
				|| feature.category().toLowerCase(Locale.ROOT).contains(f);
	}

	private static void show(Button b, boolean visible) {
		b.visible = visible;
		b.active = visible;
	}

	/** Berechnet Fenstergroesse und Kachelpositionen neu (nach Suche, Favoriten usw.). */
	private void layout() {
		this.placed.clear();
		this.headers.clear();
		for (Tile t : this.tiles) {
			show(t.main(), false);
			show(t.heart(), false);
			if (t.gear() != null) {
				show(t.gear(), false);
			}
		}

		int panelW = Math.min(this.width - 8, 640);
		this.left = this.width / 2 - panelW / 2;
		this.right = this.left + panelW;
		int innerW = panelW - 20;

		Set<String> categories = new LinkedHashSet<>();
		for (Feature f : Features.ALL) {
			categories.add(f.category());
		}
		int cols = Math.max(1, Math.min(categories.size(), (innerW + GAP) / (118 + GAP)));
		int colW = (innerW - GAP * (cols - 1)) / cols;
		int[] colY = new int[cols];

		// relative Positionen (y ab Beginn des Inhalts), spaeter nach oben verschoben
		List<int[]> rel = new ArrayList<>();
		List<Tile> relTiles = new ArrayList<>();
		List<Object[]> relHeaders = new ArrayList<>();
		for (String category : categories) {
			List<Tile> inCategory = new ArrayList<>();
			for (Tile t : this.tiles) {
				if (t.feature().category().equals(category) && matches(t.feature())) {
					inCategory.add(t);
				}
			}
			if (inCategory.isEmpty()) {
				continue;
			}
			// Favoriten zuerst
			List<Tile> sorted = new ArrayList<>();
			for (Tile t : inCategory) {
				if (Config.isFavorite(t.feature())) {
					sorted.add(t);
				}
			}
			for (Tile t : inCategory) {
				if (!Config.isFavorite(t.feature())) {
					sorted.add(t);
				}
			}

			int c = 0;
			for (int i = 1; i < cols; i++) {
				if (colY[i] < colY[c]) {
					c = i;
				}
			}
			int x = this.left + 10 + c * (colW + GAP);
			relHeaders.add(new Object[] { category, x, colY[c] });
			colY[c] += 14;
			for (Tile t : sorted) {
				rel.add(new int[] { x, colY[c] });
				relTiles.add(t);
				colY[c] += TILE_H + GAP;
			}
			colY[c] += 6;
		}

		int contentH = 0;
		for (int y : colY) {
			contentH = Math.max(contentH, y);
		}
		contentH = Math.max(contentH, 40);
		int panelH = HEADER_H + 8 + contentH + FOOTER_H;
		this.top = Math.max(4, (this.height - panelH) / 2);
		this.bottom = this.top + panelH;
		int contentTop = this.top + HEADER_H + 8;

		for (int i = 0; i < relTiles.size(); i++) {
			Tile t = relTiles.get(i);
			int x = rel.get(i)[0];
			int y = contentTop + rel.get(i)[1];
			this.placed.add(new Placed(t, x, y, colW));

			t.main().setX(x);
			t.main().setY(y);
			t.main().setWidth(colW);
			show(t.main(), true);

			t.heart().setX(x + colW - 16);
			t.heart().setY(y + 2);
			show(t.heart(), true);

			if (t.gear() != null) {
				t.gear().setX(x + colW - 50);
				t.gear().setY(y + TILE_H - 14);
				show(t.gear(), true);
			}
		}
		for (Object[] h : relHeaders) {
			this.headers.add(new Header((String) h[0], (Integer) h[1], contentTop + (Integer) h[2]));
		}

		// Kopfzeile
		int pillW = Ui.width(this.font, "QuickMenu") + 16;
		this.designButton.setX(this.right - 10 - 54);
		this.designButton.setY(this.top + 6);
		this.favButton.setX(this.designButton.getX() - 4 - 80);
		this.favButton.setY(this.top + 6);
		int searchX = this.left + 10 + pillW + 8;
		int searchW = Math.max(60, this.favButton.getX() - 6 - searchX);
		this.search.setX(searchX + 5);
		this.search.setY(this.top + 6 + 4);
		this.search.setWidth(searchW - 10);
	}

	@Override
	protected void paint(GuiGraphicsExtractor g, int mx, int my, float delta) {
		// Fenster
		Ui.box(g, this.left, this.top, this.right, this.bottom, Theme.panel(), Theme.border());
		Ui.sheen(g, this.left + 1, this.top + HEADER_H, this.right - 1, this.top + HEADER_H + (this.bottom - this.top) / 3);
		Ui.fill(g, this.left + 1, this.top + 1, this.right - 1, this.top + HEADER_H, Theme.header());
		Ui.fill(g, this.left + 1, this.top + HEADER_H, this.right - 1, this.top + HEADER_H + 1, Theme.border());

		// Name als Akzent-Pille
		int pillW = Ui.width(this.font, "QuickMenu") + 16;
		Ui.rounded(g, this.left + 10, this.top + 6, this.left + 10 + pillW, this.top + 24, Theme.accent());
		Ui.text(g, this.font, "QuickMenu", this.left + 18, this.top + 11, Theme.onAccent());

		// Suchfeld-Hintergrund steht bei den Feldern; hier die Knoepfe
		drawButton(g, this.favButton, this.favOnly ? "♥ Nur Favoriten" : "♥ Favoriten", this.favOnly, mx, my);
		drawButton(g, this.designButton, "Design", false, mx, my);

		// Kategorien
		for (Header h : this.headers) {
			Ui.fill(g, h.x(), h.y() + 1, h.x() + 2, h.y() + 10, Theme.accent());
			Ui.textShadow(g, this.font, h.text(), h.x() + 6, h.y() + 1, Theme.TEXT);
		}

		// Kacheln
		Feature hovered = null;
		for (Placed p : this.placed) {
			if (inside(mx, my, p.x(), p.y(), p.w(), TILE_H)) {
				hovered = p.tile().feature();
			}
			drawTile(g, p, mx, my);
		}

		if (this.placed.isEmpty()) {
			String none = this.favOnly && this.filter.isBlank()
					? "Noch keine Favoriten - klick bei einem Modul auf das Herz."
					: "Kein Modul gefunden.";
			Ui.text(g, this.font, none, this.left + 12, this.top + HEADER_H + 20, Theme.MUTED);
		}

		// Fusszeile
		String footer = hovered != null
				? hovered.description()
				: "Klick = an/aus   ·   ♥ = Favorit   ·   Esc = schließen   ·   Farben unter „Design“";
		Ui.text(g, this.font, Ui.fit(this.font, footer, this.right - this.left - 20), this.left + 10,
				this.bottom - 14, Theme.MUTED);
	}

	private void drawTile(GuiGraphicsExtractor g, Placed p, int mx, int my) {
		Tile t = p.tile();
		Feature f = t.feature();
		boolean on = f.toggleable() && Config.isEnabled(f);
		int x = p.x();
		int y = p.y();
		int w = p.w();
		boolean hover = inside(mx, my, x, y, w, TILE_H);

		Ui.box(g, x, y, x + w, y + TILE_H, hover ? Theme.tileHover() : Theme.tile(),
				on ? Theme.accentBorder() : Theme.border());
		if (on) {
			Ui.fill(g, x + 1, y + 4, x + 3, y + TILE_H - 4, Theme.accent());
		}

		Ui.text(g, this.font, Ui.fit(this.font, f.title(), w - 28), x + 7, y + 5, Theme.TEXT);

		int reserved = f.toggleable() ? 28 : 14;
		if (t.gear() != null) {
			reserved += 22;
		}
		Ui.text(g, this.font, Ui.fit(this.font, f.subtitle(), w - 10 - reserved), x + 7, y + 18, Theme.MUTED);

		// Herz
		boolean fav = Config.isFavorite(f);
		boolean heartHover = over(t.heart(), mx, my);
		Ui.text(g, this.font, "♥", x + w - 13, y + 4, fav ? HEART_ON : (heartHover ? Theme.MUTED : HEART_OFF));

		// Schalter oder Pfeil
		if (f.toggleable()) {
			int px = x + w - 27;
			int py = y + TILE_H - 14;
			Ui.rounded(g, px, py, px + 20, py + 10, on ? Theme.accent() : 0xFF3A3D44);
			int kx = on ? px + 11 : px + 1;
			Ui.rounded(g, kx, py + 1, kx + 8, py + 9, 0xFFFFFFFF);
		} else {
			Ui.text(g, this.font, "›", x + w - 11, y + TILE_H - 15, Theme.accent());
		}

		// Einstellungen
		if (t.gear() != null) {
			boolean gh = over(t.gear(), mx, my);
			int gx = t.gear().getX();
			int gy = t.gear().getY();
			Ui.box(g, gx, gy, gx + 18, gy + 11, gh ? Theme.tileHover() : Theme.tile(),
					gh ? Theme.accentBorder() : Theme.border());
			Ui.text(g, this.font, "...", gx + 4, gy + 1, gh ? Theme.TEXT : Theme.MUTED);
		}
	}
}
