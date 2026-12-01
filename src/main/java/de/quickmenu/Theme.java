package de.quickmenu;

/** Farben des Menues. Akzentfarbe, Hintergrund und Deckkraft sind in der Config einstellbar. */
public final class Theme {
	private Theme() {
	}

	public static final String[] ACCENT_NAMES = { "Mint", "Blau", "Lila", "Pink", "Rot", "Orange", "Gelb" };
	public static final int[] ACCENTS = { 0x3EE0A8, 0x4DA3FF, 0xA875FF, 0xFF6FB5, 0xFF5A5A, 0xFF9F43, 0xFFD84D };

	public static final String[] BG_NAMES = { "Dunkel", "Schwarz", "Nachtblau", "Violett", "Dunkelrot", "Wald" };
	public static final int[] BGS = { 0x1A1C22, 0x0C0C0E, 0x121A2B, 0x1C1428, 0x2A1517, 0x13211A };

	public static final int TEXT = 0xFFFFFFFF;
	public static final int MUTED = 0xFF9AA0AA;

	public static int argb(int rgb, int alpha) {
		return (alpha << 24) | (rgb & 0xFFFFFF);
	}

	/** Mischt zwei RGB-Farben (t = 0 -> a, t = 1 -> b). */
	public static int mix(int a, int b, float t) {
		int r = Math.round(((a >> 16) & 0xFF) * (1 - t) + ((b >> 16) & 0xFF) * t);
		int g = Math.round(((a >> 8) & 0xFF) * (1 - t) + ((b >> 8) & 0xFF) * t);
		int bl = Math.round((a & 0xFF) * (1 - t) + (b & 0xFF) * t);
		return (r << 16) | (g << 8) | bl;
	}

	public static int accent() {
		return 0xFF000000 | Config.accentRgb();
	}

	/** Dunkle Schrift fuer Flaechen in Akzentfarbe (bei hellen Akzenten dunkel). */
	public static int onAccent() {
		return 0xFF101214;
	}

	private static int bg() {
		return BGS[Config.background()];
	}

	public static int panel() {
		if (Config.glass()) {
			return argb(mix(bg(), 0xFFFFFF, 0.10f), Config.opacity() * 150 / 100);
		}
		return argb(bg(), Config.opacity() * 255 / 100);
	}

	public static int header() {
		if (Config.glass()) {
			return 0x26FFFFFF;
		}
		return argb(mix(bg(), 0x000000, 0.35f), Math.min(255, Config.opacity() * 255 / 100 + 20));
	}

	public static int tile() {
		if (Config.glass()) {
			return argb(mix(bg(), 0xFFFFFF, 0.30f), 0x4A);
		}
		return argb(mix(bg(), 0xFFFFFF, 0.07f), 0xFF);
	}

	public static int tileHover() {
		if (Config.glass()) {
			return argb(mix(mix(bg(), 0xFFFFFF, 0.30f), Config.accentRgb(), 0.40f), 0x88);
		}
		return argb(mix(mix(bg(), 0xFFFFFF, 0.07f), Config.accentRgb(), 0.22f), 0xFF);
	}

	public static int border() {
		if (Config.glass()) {
			return 0x5CFFFFFF;
		}
		return argb(mix(bg(), 0xFFFFFF, 0.2f), 0xFF);
	}

	public static int accentBorder() {
		if (Config.glass()) {
			return argb(Config.accentRgb(), 0xD0);
		}
		return argb(mix(bg(), Config.accentRgb(), 0.55f), 0xFF);
	}
}
