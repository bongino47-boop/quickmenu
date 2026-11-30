package de.quickmenu;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public class QuickMenuClient implements ClientModInitializer {
	public static final String MOD_ID = "quickmenu";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static KeyMapping openMenuKey;

	@Override
	public void onInitializeClient() {
		Config.load();

		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath(MOD_ID, "main"));

		// Standardtaste: M (in den Steuerungs-Einstellungen aenderbar)
		openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.quickmenu.open_menu",
				InputConstants.Type.KEYSYM,
				InputConstants.KEY_M,
				category));

		ClientTickEvents.END_CLIENT_TICK.register(QuickMenuClient::onTick);

		// Chat-Filter: Nachrichten mit einem der Stichwoerter ausblenden
		ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> !ChatFilter.shouldHide(message, overlay));
	}

	private static void onTick(Minecraft client) {
		while (openMenuKey.consumeClick()) {
			if (client.player != null) {
				Compat.openScreen(client, new MenuScreen(null));
			}
		}
		Modules.tick(client);
	}
}
