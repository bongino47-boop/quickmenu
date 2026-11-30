package de.quickmenu;

import java.util.List;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;

/** Eine einfache Liste mit Eingabefeld (fuer To-Dos und Chat-Filter-Stichwoerter). */
public class ListScreen extends ThemedScreen {
	private static final int MAX_ENTRIES = 9;
	private static final int ROW = 20;

	private final String heading;
	private final String hint;
	private final List<String> list;

	private int left;
	private int top;
	private int right;
	private int bottom;
	private int listTop;
	private EditBox input;
	private Button add;
	private Button back;
	private Button[] deletes = new Button[0];

	public ListScreen(Screen parent, String heading, String hint, List<String> list) {
		super(heading, parent);
		this.heading = heading;
		this.hint = hint;
		this.list = list;
	}

	@Override
	protected void init() {
		begin();
		int panelW = Math.min(this.width - 8, 300);
		this.left = this.width / 2 - panelW / 2;
		this.right = this.left + panelW;
		this.top = Math.max(4, this.height / 2 - 110);
		this.bottom = this.top + 34 + 26 + MAX_ENTRIES * ROW + 34;

		int y = this.top + 34;
		this.input = field(this.left + 10, y, panelW - 20 - 84, 18, this.hint);
		this.input.setMaxLength(60);
		setInitialFocus(this.input);
		this.add = hit(this.right - 10 - 80, y, 80, 18, this::addEntry);
		this.listTop = y + 26;

		int count = Math.min(this.list.size(), MAX_ENTRIES);
		this.deletes = new Button[count];
		for (int i = 0; i < count; i++) {
			final int index = i;
			this.deletes[i] = hit(this.right - 10 - 16, this.listTop + i * ROW + 2, 16, 16, () -> {
				this.list.remove(index);
				Config.save();
				rebuildWidgets();
			});
		}
		this.back = hit(this.left + 10, this.bottom - 28, panelW - 20, 18, this::onClose);
	}

	private void addEntry() {
		String text = this.input.getValue().trim();
		if (text.isEmpty() || this.list.size() >= MAX_ENTRIES) {
			return;
		}
		this.list.add(text);
		Config.save();
		rebuildWidgets();
	}

	@Override
	protected void paint(GuiGraphicsExtractor g, int mx, int my, float delta) {
		drawPanel(g, this.left, this.top, this.right, this.bottom, this.heading);
		drawButton(g, this.add, "Hinzufügen", true, mx, my);

		for (int i = 0; i < this.deletes.length; i++) {
			int y = this.listTop + i * ROW;
			Ui.box(g, this.left + 10, y, this.right - 30, y + ROW - 2, Theme.tile(), Theme.border());
			Ui.text(g, this.font, Ui.fit(this.font, this.list.get(i), this.right - this.left - 60),
					this.left + 16, y + 5, Theme.TEXT);
			drawButton(g, this.deletes[i], "x", false, mx, my);
		}
		if (this.list.isEmpty()) {
			Ui.text(g, this.font, "Noch nichts da.", this.left + 14, this.listTop + 6, Theme.MUTED);
		}
		drawButton(g, this.back, "Zurück", false, mx, my);
	}
}
