package de.quickmenu;

import java.util.function.Function;

import net.minecraft.client.gui.screens.Screen;

/**
 * Eine Funktion, die im QuickMenu ein- und ausgeschaltet werden kann.
 *
 * @param id             eindeutiger Name, wird in der Config-Datei gespeichert
 * @param title          Anzeigename im Menue
 * @param defaultEnabled ob die Funktion beim ersten Start an ist
 * @param configScreen   optional: erzeugt einen Unterbildschirm (Parameter = Vorgaenger), sonst null
 */
public record Feature(String id, String title, boolean defaultEnabled, Function<Screen, Screen> configScreen) {
}
