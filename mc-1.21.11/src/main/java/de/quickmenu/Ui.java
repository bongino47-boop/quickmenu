package de.quickmenu;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Kleine Zeichenhelfer. Nur diese Datei (und die Screens) rufen Zeichenbefehle von Minecraft auf,
 * damit die Unterschiede zwischen den Versionen an einer Stelle liegen.
 */
final class Ui {
	private Ui() {
	}

	static void text(GuiGraphics g, Font font, String s, int x, int y, int color) {
		g.drawString(font, s, x, y, color, false);
	}

	static void textShadow(GuiGraphics g, Font font, String s, int x, int y, int color) {
		g.drawString(font, s, x, y, color, true);
	}

	static void fill(GuiGraphics g, int x1, int y1, int x2, int y2, int color) {
		g.fill(x1, y1, x2, y2, color);
	}

	/** Rechteck mit abgerundeten Ecken (ohne Eckpixel). */
	static void rounded(GuiGraphics g, int x1, int y1, int x2, int y2, int color) {
		g.fill(x1 + 1, y1, x2 - 1, y2, color);
		g.fill(x1, y1 + 1, x1 + 1, y2 - 1, color);
		g.fill(x2 - 1, y1 + 1, x2, y2 - 1, color);
	}

	/** Abgerundete Flaeche mit 1 Pixel Rahmen (Rahmen und Flaeche ueberlappen nicht, Transparenz bleibt sauber). */
	static void box(GuiGraphics g, int x1, int y1, int x2, int y2, int fill, int border) {
		rounded(g, x1 + 1, y1 + 1, x2 - 1, y2 - 1, fill);
		g.fill(x1 + 1, y1, x2 - 1, y1 + 1, border);
		g.fill(x1 + 1, y2 - 1, x2 - 1, y2, border);
		g.fill(x1, y1 + 1, x1 + 1, y2 - 1, border);
		g.fill(x2 - 1, y1 + 1, x2, y2 - 1, border);
		if (Config.glass() && x2 - x1 > 6 && y2 - y1 > 6) {
			// heller Lichtrand oben wie bei Glas
			g.fill(x1 + 2, y1 + 1, x2 - 2, y1 + 2, 0x38FFFFFF);
		}
	}

	/** Weicher heller Glanz ueber einer Flaeche (nur bei Glas-Effekt). */
	static void sheen(GuiGraphics g, int x1, int y1, int x2, int y2) {
		if (Config.glass()) {
			g.fill(x1, y1, x2, y2, 0x0DFFFFFF);
		}
	}

	static int width(Font font, String s) {
		return font.width(s);
	}

	/** Kuerzt den Text mit "..." so, dass er in maxWidth Pixel passt. */
	static String fit(Font font, String s, int maxWidth) {
		if (font.width(s) <= maxWidth) {
			return s;
		}
		String t = s;
		while (!t.isEmpty() && font.width(t + "...") > maxWidth) {
			t = t.substring(0, t.length() - 1);
		}
		return t + "...";
	}
}
