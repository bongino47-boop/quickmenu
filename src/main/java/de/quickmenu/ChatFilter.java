package de.quickmenu;

import java.util.Locale;

import net.minecraft.network.chat.Component;

/** Entscheidet, ob eine eingehende Chat-Nachricht ausgeblendet wird. */
public final class ChatFilter {
	private ChatFilter() {
	}

	public static boolean shouldHide(Component message, boolean overlay) {
		if (overlay || !Config.isEnabled(Features.CHAT_FILTER) || Config.chatKeywords().isEmpty()) {
			return false;
		}
		String text = message.getString().toLowerCase(Locale.ROOT);
		for (String keyword : Config.chatKeywords()) {
			String k = keyword.trim().toLowerCase(Locale.ROOT);
			if (!k.isEmpty() && text.contains(k)) {
				return true;
			}
		}
		return false;
	}
}
