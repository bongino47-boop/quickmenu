package de.quickmenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;

/**
 * Auswahl der Slots, die mit Doppel-Q gedroppt werden sollen.
 * Linke Spalte = Hotbar (H1-H9), rechts daneben das Hauptinventar (I1-I27).
 * Klick auf einen Slot markiert / entmarkiert ihn.
 */
public class SlotPickerScreen extends ThemedScreen {
	private static final int COLUMNS = 4;
	private static final int GAP = 3;

	private final Button[] slotHits = new Button[SelectiveDrop.SLOT_COUNT];
	private Button clear;
	private Button back;
	private int left;
	private int top;
	private int right;
	private int bottom;
	private int cellW;
	private int cellH;

	public SlotPickerScreen(Screen parent) {
		super("Selektives Droppen", parent);
	}

	@Override
	protected void init() {
		begin();
		this.cellW = Math.max(60, Math.min(92, (this.width - 8 - 24 - GAP * (COLUMNS - 1)) / COLUMNS));
		this.cellH = Math.max(12, Math.min(18, (this.height - 8 - 100) / 9 - GAP));
		int inner = COLUMNS * this.cellW + (COLUMNS - 1) * GAP;
		int panelW = inner + 24;
		int gridH = 9 * (this.cellH + GAP);
		int panelH = 44 + gridH + 52;
		this.left = this.width / 2 - panelW / 2;
		this.right = this.left + panelW;
		this.top = Math.max(4, (this.height - panelH) / 2);
		this.bottom = this.top + panelH;

		int x0 = this.left + 12;
		int y0 = this.top + 44;
		for (int slot = 0; slot < SelectiveDrop.SLOT_COUNT; slot++) {
			final int index = slot;
			int column;
			int row;
			if (slot < 9) {
				column = 0;
				row = slot;
			} else {
				column = 1 + (slot - 9) / 9;
				row = (slot - 9) % 9;
			}
			this.slotHits[slot] = hit(x0 + column * (this.cellW + GAP), y0 + row * (this.cellH + GAP),
					this.cellW, this.cellH, () -> SelectiveDrop.toggle(index));
		}
		int yb = y0 + gridH + 24;
		int half = inner / 2 - 2;
		this.clear = hit(x0, yb, half, 18, SelectiveDrop::clear);
		this.back = hit(x0 + half + 4, yb, half, 18, this::onClose);
	}

	@Override
	protected void paint(GuiGraphicsExtractor g, int mx, int my, float delta) {
		drawPanel(g, this.left, this.top, this.right, this.bottom, "Selektives Droppen");
		int x0 = this.left + 12;
		Ui.text(g, this.font, "Hotbar", x0, this.top + 31, Theme.MUTED);
		Ui.text(g, this.font, "Inventar", x0 + this.cellW + GAP, this.top + 31, Theme.MUTED);
		int held = this.minecraft != null && this.minecraft.player != null ? Compat.selectedSlot(this.minecraft.player) : -1;
		for (int slot = 0; slot < SelectiveDrop.SLOT_COUNT; slot++) {
			Button b = this.slotHits[slot];
			boolean marked = SelectiveDrop.isMarked(slot);
			boolean hover = over(b, mx, my);
			int fill = marked ? Theme.argb(Theme.mix(0x1E2024, Config.accentRgb(), 0.35f), 0xFF)
					: (hover ? Theme.tileHover() : Theme.tile());
			Ui.box(g, b.getX(), b.getY(), b.getX() + this.cellW, b.getY() + this.cellH, fill,
					marked ? Theme.accent() : (hover ? Theme.accentBorder() : Theme.border()));
			if (slot == held) {
				Ui.fill(g, b.getX() + 2, b.getY() + 3, b.getX() + 4, b.getY() + this.cellH - 3, Theme.accent());
			}
			String prefix = slot < 9 ? "H" + (slot + 1) : "I" + (slot - 8);
			String item = "-";
			if (this.minecraft != null && this.minecraft.player != null) {
				ItemStack stack = this.minecraft.player.getInventory().getItem(slot);
				if (!stack.isEmpty()) {
					item = stack.getHoverName().getString();
					if (stack.getCount() > 1) {
						item += " x" + stack.getCount();
					}
				}
			}
			String label = (marked ? "x " : "") + prefix + " " + item;
			Ui.text(g, this.font, Ui.fit(this.font, label, this.cellW - 8), b.getX() + 4,
					b.getY() + (this.cellH - 8) / 2, marked ? Theme.TEXT : Theme.MUTED);
		}
		int ly = this.slotHits[8].getY() + this.cellH + GAP + 3;
		Ui.text(g, this.font, "Markiert = geschützt. Q einmal: nichts.", x0, ly, Theme.MUTED);
		Ui.text(g, this.font, "Doppel-Q: wirft nur das Item in der Hand.", x0, ly + 10, Theme.MUTED);
		drawButton(g, this.clear, "Alle abwählen", false, mx, my);
		drawButton(g, this.back, "Zurück", true, mx, my);
	}
}
