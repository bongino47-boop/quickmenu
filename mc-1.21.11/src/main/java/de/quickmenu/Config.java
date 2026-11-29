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
}
