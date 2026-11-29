package de.quickmenu;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Das Hauptmenue: Suchfeld oben, darunter Kacheln, nach Kategorien sortiert. */
public class MenuScreen extends Screen {
	private static final int COLUMNS = 3;
	private static final int GAP = 4;
	private static final int TILE_HEIGHT = 26;
	private static final int ACCENT = 0xFF55FF55;

	private final Screen parent;
	private final List<Tile> tiles = new ArrayList<>();
	private final List<Header> headers = new ArrayList<>();
	private EditBox search;
	private String filter = "";

	private int panelLeft;
	private int panelRight;
	private int panelTop;
	private int panelBottom;

	private record Header(String text, int y) {
	}

	private static final class Tile {
		final Feature feature;
		final Button main;
		final Button gear;

		Tile(Feature feature, Button main, Button gear) {
			this.feature = feature;
			this.main = main;
			this.gear = gear;
		}
	}

	public MenuScreen(Screen parent) {
		super(Component.literal("QuickMenu"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		this.tiles.clear();
		this.headers.clear();

		int panelWidth = Math.min(this.width - 20, 340);
		this.panelLeft = this.width / 2 - panelWidth / 2;
		this.panelRight = this.panelLeft + panelWidth;
		this.panelTop = Math.max(6, this.height / 2 - 130);
		this.panelBottom = Math.min(this.height - 6, this.panelTop + 260);

		this.search = new EditBox(this.font, this.panelLeft + 8, this.panelTop + 30, panelWidth - 16, 18,
				Component.literal("Suche"));
		this.search.setHint(Component.literal("Module suchen ..."));
		this.search.setValue(this.filter);
		this.search.setResponder(text -> {
			this.filter = text;
			layout();
		});
		addRenderableWidget(this.search);
		setInitialFocus(this.search);

		for (Feature feature : Features.ALL) {
			Button main = Button.builder(tileLabel(feature), button -> {
				if (feature.toggleable()) {
					Config.setEnabled(feature, !Config.isEnabled(feature));
					button.setMessage(tileLabel(feature));
				} else if (feature.screen() != null) {
					Compat.openScreen(this.minecraft, feature.screen().apply(this));
				}
			}).bounds(0, 0, 50, TILE_HEIGHT).build();
			main.setTooltip(Tooltip.create(Component.literal(feature.description())));
			addRenderableWidget(main);

			Button gear = null;
			if (feature.toggleable() && feature.screen() != null) {
				gear = Button.builder(Component.literal("..."), button -> {
					Compat.openScreen(this.minecraft, feature.screen().apply(this));
				}).bounds(0, 0, 20, TILE_HEIGHT).build();
				gear.setTooltip(Tooltip.create(Component.literal("Einstellungen öffnen")));
				addRenderableWidget(gear);
			}
			this.tiles.add(new Tile(feature, main, gear));
		}

		addRenderableWidget(Button.builder(Component.literal("Fertig"), button -> onClose())
				.bounds(this.panelLeft + 8, this.panelBottom - 26, panelWidth - 16, 20).build());

		layout();
	}

	private static Component tileLabel(Feature feature) {
		if (!feature.toggleable()) {
			return Component.literal(feature.title()).withStyle(ChatFormatting.YELLOW);
		}
		boolean on = Config.isEnabled(feature);
		return Component.literal(feature.title()).withStyle(on ? ChatFormatting.GREEN : ChatFormatting.GRAY);
	}

	private boolean matches(Feature feature) {
		String f = this.filter.trim().toLowerCase(Locale.ROOT);
		if (f.isEmpty()) {
			return true;
		}
		return feature.title().toLowerCase(Locale.ROOT).contains(f)
				|| feature.description().toLowerCase(Locale.ROOT).contains(f)
				|| feature.category().toLowerCase(Locale.ROOT).contains(f);
	}

	/** Ordnet die Kacheln neu an (nach Suche) und blendet nicht passende aus. */
	private void layout() {
		this.headers.clear();
		for (Tile tile : this.tiles) {
			tile.main.visible = false;
			tile.main.active = false;
			if (tile.gear != null) {
				tile.gear.visible = false;
				tile.gear.active = false;
			}
		}

		int inner = this.panelRight - this.panelLeft - 16;
		int tileWidth = (inner - GAP * (COLUMNS - 1)) / COLUMNS;
		int y = this.panelTop + 58;

		Set<String> categories = new LinkedHashSet<>();
		for (Feature feature : Features.ALL) {
			categories.add(feature.category());
		}

		for (String category : categories) {
			List<Tile> inCategory = new ArrayList<>();
			for (Tile tile : this.tiles) {
				if (tile.feature.category().equals(category) && matches(tile.feature)) {
					inCategory.add(tile);
				}
			}
			if (inCategory.isEmpty()) {
				continue;
			}
			this.headers.add(new Header(category, y));
			y += 13;
			int index = 0;
			for (Tile tile : inCategory) {
				int column = index % COLUMNS;
				int x = this.panelLeft + 8 + column * (tileWidth + GAP);
				int gearWidth = tile.gear != null ? 22 : 0;

				tile.main.setX(x);
				tile.main.setY(y);
				tile.main.setWidth(tileWidth - gearWidth);
				tile.main.visible = true;
				tile.main.active = true;
				if (tile.gear != null) {
					tile.gear.setX(x + tileWidth - 20);
					tile.gear.setY(y);
					tile.gear.visible = true;
					tile.gear.active = true;
				}

				index++;
				if (index % COLUMNS == 0) {
					y += TILE_HEIGHT + GAP;
				}
			}
			if (index % COLUMNS != 0) {
				y += TILE_HEIGHT + GAP;
			}
			y += 4;
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);

		// Rahmen und Titelleiste (nur dort, wo keine Buttons liegen)
		graphics.fill(this.panelLeft, this.panelTop, this.panelRight, this.panelTop + 24, 0xFF1E1E1E);
		graphics.fill(this.panelLeft, this.panelTop + 23, this.panelRight, this.panelTop + 24, ACCENT);
		graphics.outline(this.panelLeft, this.panelTop, this.panelRight - this.panelLeft,
				this.panelBottom - this.panelTop, 0xFF555555);
		graphics.text(this.font, this.title, this.panelLeft + 8, this.panelTop + 8, 0xFFFFFFFF, true);

		for (Header header : this.headers) {
			graphics.text(this.font, header.text(), this.panelLeft + 8, header.y(), 0xFFAAAAAA, false);
			int lineX = this.panelLeft + 12 + this.font.width(header.text());
			graphics.fill(lineX, header.y() + 4, this.panelRight - 8, header.y() + 5, 0xFF444444);
		}

		if (this.headers.isEmpty()) {
			String none = "Kein Modul gefunden";
			graphics.text(this.font, none, this.width / 2 - this.font.width(none) / 2, this.panelTop + 70,
					0xFF888888, false);
		}
	}

	@Override
	public void onClose() {
		Compat.openScreen(this.minecraft, this.parent);
	}
}
