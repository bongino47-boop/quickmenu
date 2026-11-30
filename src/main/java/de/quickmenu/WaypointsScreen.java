package de.quickmenu;

import java.util.List;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;

/** Wegpunkte: aktuelle Position mit Namen speichern, Entfernung dorthin sehen. */
public class WaypointsScreen extends ThemedScreen {
	private static final int MAX_ENTRIES = 8;
	private static final int ROW = 20;

	private int left;
	private int top;
	private int right;
	private int bottom;
	private int listTop;
	private EditBox name;
	private Button save;
	private Button back;
	private Button[] deletes = new Button[0];

	public WaypointsScreen(Screen parent) {
		super("Wegpunkte", parent);
	}

	@Override
	protected void init() {
		begin();
		int panelW = Math.min(this.width - 8, 320);
		this.left = this.width / 2 - panelW / 2;
		this.right = this.left + panelW;
		this.top = Math.max(4, this.height / 2 - 110);
		this.bottom = this.top + 34 + 26 + MAX_ENTRIES * ROW + 34;

		int y = this.top + 34;
		this.name = field(this.left + 10, y, panelW - 20 - 104, 18, "Name des Ortes");
		this.name.setMaxLength(24);
		setInitialFocus(this.name);
		this.save = hit(this.right - 10 - 100, y, 100, 18, this::saveHere);
		this.listTop = y + 26;

		List<Waypoint> list = Config.waypoints();
		int count = Math.min(list.size(), MAX_ENTRIES);
		this.deletes = new Button[count];
		for (int i = 0; i < count; i++) {
			final int index = i;
			this.deletes[i] = hit(this.right - 10 - 16, this.listTop + i * ROW + 2, 16, 16, () -> {
				Config.waypoints().remove(index);
				Config.save();
				rebuildWidgets();
			});
		}
		this.back = hit(this.left + 10, this.bottom - 28, panelW - 20, 18, this::onClose);
	}

	private void saveHere() {
		LocalPlayer player = this.minecraft == null ? null : this.minecraft.player;
		String text = this.name.getValue().trim();
		if (player == null || text.isEmpty() || Config.waypoints().size() >= MAX_ENTRIES) {
			return;
		}
		Config.waypoints().add(new Waypoint(text,
				(int) Math.floor(player.getX()), (int) Math.floor(player.getY()), (int) Math.floor(player.getZ())));
		Config.save();
		rebuildWidgets();
	}

	@Override
	protected void paint(GuiGraphicsExtractor g, int mx, int my, float delta) {
		drawPanel(g, this.left, this.top, this.right, this.bottom, "Wegpunkte");
		drawButton(g, this.save, "Hier speichern", true, mx, my);

		LocalPlayer player = this.minecraft == null ? null : this.minecraft.player;
		List<Waypoint> list = Config.waypoints();
		for (int i = 0; i < this.deletes.length; i++) {
			Waypoint w = list.get(i);
			int y = this.listTop + i * ROW;
			Ui.box(g, this.left + 10, y, this.right - 30, y + ROW - 2, Theme.tile(), Theme.border());
			Ui.text(g, this.font, Ui.fit(this.font, w.name, 80), this.left + 16, y + 5, Theme.TEXT);
			Ui.text(g, this.font, w.x + " " + w.y + " " + w.z, this.left + 100, y + 5, Theme.MUTED);
			if (player != null) {
				double dx = player.getX() - w.x;
				double dy = player.getY() - w.y;
				double dz = player.getZ() - w.z;
				String dist = Math.round(Math.sqrt(dx * dx + dy * dy + dz * dz)) + " m";
				Ui.text(g, this.font, dist, this.right - 36 - Ui.width(this.font, dist), y + 5, Theme.accent());
			}
			drawButton(g, this.deletes[i], "x", false, mx, my);
		}
		if (list.isEmpty()) {
			Ui.text(g, this.font, "Noch keine Wegpunkte. Name eingeben und speichern.", this.left + 14,
					this.listTop + 6, Theme.MUTED);
		}
		drawButton(g, this.back, "Zurück", false, mx, my);
	}
}
