package de.quickmenu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import de.quickmenu.SelectiveDrop;
import net.minecraft.client.player.LocalPlayer;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
	/**
	 * Verhindert das normale Q-Droppen, solange Slots fuer "Selektives Droppen" markiert sind.
	 * Sonst wuerde beim Doppel-Q zusaetzlich das Item in der Hand fliegen.
	 * require = 0: Falls sich die Methode in einer Minecraft-Version aendert, wird der Mixin
	 * einfach uebersprungen (die Mod laeuft dann weiter, nur ohne diese Unterdrueckung).
	 */
	@Inject(method = "drop", at = @At("HEAD"), cancellable = true, require = 0)
	private void quickmenu$suppressDrop(boolean fullStack, CallbackInfoReturnable<Boolean> cir) {
		if (SelectiveDrop.shouldSuppressVanillaDrop()) {
			cir.setReturnValue(false);
		}
	}
}
