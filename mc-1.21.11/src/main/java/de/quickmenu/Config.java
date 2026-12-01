package de.quickmenu;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import net.fabricmc.loader.api.FabricLoader;

/** Speichert die Einstellungen in config/quickmenu.json. */
public final class Config {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private static Data data = new Data();

	private Config() {
	}

	public static final class Data {
		public Map<String, Boolean> features = new LinkedHashMap<>();
		/** Zeitfenster fuer Doppel-Q in Millisekunden. */
		public int doubleTapMillis = 400;
		/** Eintraege der To-do-Liste. */
		public List<String> todos = new ArrayList<>();
		/** Stichwoerter fuer den Chat-Filter. */
		public List<String> chatKeywords = new ArrayList<>();
		/** Gespeicherte Wegpunkte. */
		public List<Waypoint> waypoints = new ArrayList<>();
		/** IDs der favorisierten Module. */
		public List<String> favorites = new ArrayList<>();
		/** Akzentfarbe als Hex, z.B. 3EE0A8. */
		public String accent = "3EE0A8";
		/** Index der Hintergrundfarbe (siehe Theme.BGS). */
		public int background = 0;
		/** Deckkraft des Fensters in Prozent (40-100). */
		public int opacity = 92;
		/** Glas-Effekt (durchsichtig wie Milchglas) an/aus. */
		public boolean glass = true;
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("quickmenu.json");
	}

	public static void load() {
		Path file = file();
		try {
			if (Files.exists(file)) {
				try (Reader reader = Files.newBufferedReader(file)) {
					Data loaded = GSON.fromJson(reader, Data.class);
					if (loaded != null) {
						data = loaded;
					}
				}
			}
		} catch (Exception e) {
			QuickMenuClient.LOGGER.warn("Konnte {} nicht lesen, nutze Standardwerte", file, e);
		}
		if (data.features == null) {
			data.features = new LinkedHashMap<>();
		}
		if (data.todos == null) {
			data.todos = new ArrayList<>();
		}
		if (data.chatKeywords == null) {
			data.chatKeywords = new ArrayList<>();
		}
		if (data.waypoints == null) {
			data.waypoints = new ArrayList<>();
		}
		if (data.favorites == null) {
			data.favorites = new ArrayList<>();
		}
		if (data.accent == null) {
			data.accent = "3EE0A8";
		}
		save();
	}

	public static void save() {
		try {
			Path file = file();
			Files.createDirectories(file.getParent());
			try (Writer writer = Files.newBufferedWriter(file)) {
				GSON.toJson(data, writer);
			}
		} catch (Exception e) {
			QuickMenuClient.LOGGER.warn("Konnte Config nicht speichern", e);
		}
	}

	public static boolean isEnabled(Feature feature) {
		return data.features.getOrDefault(feature.id(), feature.defaultEnabled());
	}

	public static void setEnabled(Feature feature, boolean enabled) {
		data.features.put(feature.id(), enabled);
		save();
	}

	public static int doubleTapMillis() {
		return Math.max(100, data.doubleTapMillis);
	}

	/** Die To-do-Liste (veraenderbar; danach save() aufrufen). */
	public static List<String> todos() {
		return data.todos;
	}

	public static List<String> chatKeywords() {
		return data.chatKeywords;
	}

	public static List<Waypoint> waypoints() {
		return data.waypoints;
	}

	// ---------- Favoriten ----------

	public static boolean isFavorite(Feature feature) {
		return data.favorites.contains(feature.id());
	}

	public static void toggleFavorite(Feature feature) {
		if (!data.favorites.remove(feature.id())) {
			data.favorites.add(feature.id());
		}
		save();
	}

	// ---------- Design ----------

	/** Akzentfarbe als RGB (ohne Alpha). */
	public static int accentRgb() {
		try {
			return Integer.parseInt(data.accent, 16) & 0xFFFFFF;
		} catch (NumberFormatException e) {
			return 0x3EE0A8;
		}
	}

	/** Setzt die Akzentfarbe aus 6 Hex-Zeichen. Gibt false zurueck, wenn die Eingabe ungueltig ist. */
	public static boolean setAccentHex(String hex) {
		String h = hex.trim();
		if (h.startsWith("#")) {
			h = h.substring(1);
		}
		if (!h.matches("[0-9a-fA-F]{6}")) {
			return false;
		}
		data.accent = h.toUpperCase();
		save();
		return true;
	}

	public static String accentHex() {
		return data.accent;
	}

	public static int background() {
		return Math.floorMod(data.background, Theme.BGS.length);
	}

	public static void setBackground(int index) {
		data.background = index;
		save();
	}

	public static int opacity() {
		return Math.max(40, Math.min(100, data.opacity));
	}

	public static void setOpacity(int percent) {
		data.opacity = Math.max(40, Math.min(100, percent));
		save();
	}

	public static boolean glass() {
		return data.glass;
	}

	public static void setGlass(boolean on) {
		data.glass = on;
		save();
	}
}
