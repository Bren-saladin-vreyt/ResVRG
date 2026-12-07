package com.svreg.resvrg.mixin;

import com.svreg.resvrg.RenderScaler;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * priority 1100 (lebih tinggi dari Iris): bagian TAIL kita jalan SESUDAH Iris selesai ngerjain akhir gambar dunia,
 * jadi Iris masih nulis ke layar kecil.
 */
@Mixin(value = GameRenderer.class, priority = 1100)
public class GameRendererMixin {
	@Inject(method = "render", at = @At("HEAD"))
	private void resvrg$frameStart(DeltaTracker deltaTracker, boolean advanceGameTime, CallbackInfo ci) {
		RenderScaler.frameStart();
	}

	@Inject(method = "renderLevel", at = @At("HEAD"))
	private void resvrg$begin(DeltaTracker deltaTracker, CallbackInfo ci) {
		RenderScaler.begin(Minecraft.getInstance());
	}

	@Inject(method = "renderLevel", at = @At("TAIL"))
	private void resvrg$end(DeltaTracker deltaTracker, CallbackInfo ci) {
		RenderScaler.end(Minecraft.getInstance());
	}
}
