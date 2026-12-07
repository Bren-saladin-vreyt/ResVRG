package com.svreg.resvrg.mixin;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.svreg.resvrg.RenderScaler;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** selama dunia digambar, "layar utama" diganti layar kecil ResVRG */
@Mixin(Minecraft.class)
public class MinecraftMixin {
	@Inject(method = "getMainRenderTarget", at = @At("HEAD"), cancellable = true)
	private void resvrg$smallTarget(CallbackInfoReturnable<RenderTarget> cir) {
		RenderTarget t = RenderScaler.redirect();
		if (t != null) {
			cir.setReturnValue(t);
		}
	}
}
