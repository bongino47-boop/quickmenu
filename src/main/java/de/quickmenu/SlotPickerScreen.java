package de.quickmenu;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * Auswahl der Slots, die mit Doppel-Q gedroppt werden sollen.
 * Linke Spalte = Hotbar (H1-H9), rechts daneben das Hauptinventar (I1-I27).
 * Klick auf einen Slot markiert / entmarkiert ihn.
 */
public class SlotPickerScreen extends Screen {
	private static final int COLUMNS = 4;

	private final Screen parent;
	private final Button[] buttons = new Button[SelectiveDrop.SLOT_COUNT];
	private int buttonWidth;

	public SlotPickerScreen(Screen parent) {
		super(Component.literal("Slots zum Droppen auswählen"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int gap = 2;
		this.buttonWidth = Math.min(92, (this.width - 20 - gap * (COLUMNS - 1)) / COLUMNS);
		int rowHeight = Math.max(14, Math.min(22, (this.height - 80) / 9));
		int buttonHeight = rowHeight - 2;

		int totalWidth = COLUMNS * this.buttonWidth + (COLUMNS - 1) * gap;
		int left = this.width / 2 - totalWidth / 2;
		int top = 34;

		for (int slot = 0; slot < SelectiveDrop.SLOT_COUNT; slot++) {
			final int slotIndex = slot;
			int column;
			int row;
			if (slot < 9) {
				column = 0;
				row = slot;
			} else {
				column = 1 + (slot - 9) / 9;
				row = (slot - 9) % 9;
			}
			Button button = Button.builder(label(slotIndex), b -> {
				SelectiveDrop.toggle(slotIndex);
				b.setMessage(label(slotIndex));
			}).bounds(left + column * (this.buttonWidth + gap), top + row * rowHeight, this.buttonWidth, buttonHeight).build();
			this.buttons[slot] = button;
			addRenderableWidget(button);
		}

		int footerY = top + 9 * rowHeight + 6;
		int half = totalWidth / 2 - 1;
		addRenderableWidget(Button.builder(Component.literal("Alle abwählen"), b -> {
			SelectiveDrop.clear();
			refreshLabels();
		}).bounds(left, footerY, half, 20).build());
		addRenderableWidget(Button.builder(Component.literal("Zurück"), b -> onClose())
				.bounds(left + half + 2, footerY, half, 20).build());
	}

	private void refreshLabels() {
		for (int slot = 0; slot < SelectiveDrop.SLOT_COUNT; slot++) {
			if (this.buttons[slot] != null) {
				this.buttons[slot].setMessage(label(slot));
			}
		}
	}

	private Component label(int slot) {
		boolean marked = SelectiveDrop.isMarked(slot);
		String prefix = slot < 9 ? "H" + (slot + 1) : "I" + (slot - 8);

		String itemText = "-";
		if (this.minecraft != null && this.minecraft.player != null) {
			ItemStack stack = this.minecraft.player.getInventory().getItem(slot);
			if (!stack.isEmpty()) {
				itemText = stack.getHoverName().getString();
				if (stack.getCount() > 1) {
					itemText += " x" + stack.getCount();
				}
			}
		}

		// grob an die Buttonbreite anpassen (ca. 6 Pixel pro Zeichen)
		int maxChars = Math.max(6, this.buttonWidth / 6 - 5);
		if (itemText.length() > maxChars) {
			itemText = itemText.substring(0, maxChars - 1) + ".";
		}

		String text = (marked ? "[x] " : "[ ] ") + prefix + " " + itemText;
		return Component.literal(text).withStyle(marked ? ChatFormatting.GREEN : ChatFormatting.WHITE);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		graphics.text(this.font, this.title, this.width / 2 - this.font.width(this.title) / 2, 14, 0xFFFFFFFF, true);
	}

	@Override
	public void onClose() {
		Compat.openScreen(this.minecraft, this.parent);
	}
}
