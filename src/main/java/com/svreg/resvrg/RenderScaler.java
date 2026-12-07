package com.svreg.resvrg;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

/**
 * Inti ResVRG.
 * Selama dunia 3D digambar (GameRenderer.renderLevel), Minecraft.getMainRenderTarget() kita belokkan ke layar kecil
 * milik kita. Semua yang gambar dunia (Sodium, Iris + shader) ngira layarnya memang segitu, jadi semuanya ikut kecil.
 * Selesai gambar dunia, layar kecil itu diperbesar ke layar asli pakai glBlitFramebuffer, lalu HUD & menu digambar
 * di atasnya dengan resolusi penuh.
 * Catatan Iris: Iris bikin ulang buffer shader-nya tiap ukuran layar berubah. Di tahap 1 ukurannya tetap, jadi itu
 * cuma kejadian sekali waktu resolusi diganti dari menu.
 */
public final class RenderScaler {
	private static TextureTarget small;
	private static boolean swapped = false;
	private static int readFbo = -1, drawFbo = -1;
	private static boolean failed = false;

	/** ukuran gambar dunia frame terakhir (buat ditampilin di menu) */
	public static volatile int lastW, lastH, lastScreenW, lastScreenH;

	private RenderScaler() {
	}

	/** dipanggil dari mixin Minecraft.getMainRenderTarget(): null = pakai layar asli */
	public static RenderTarget redirect() {
		return swapped ? small : null;
	}

	/** awal GameRenderer.render: jaga-jaga kalau frame sebelumnya error di tengah gambar dunia */
	public static void frameStart() {
		swapped = false;
	}

	/** awal GameRenderer.renderLevel */
	public static void begin(Minecraft mc) {
		swapped = false;
		RenderTarget main = mc.getMainRenderTarget();
		lastScreenW = main.width;
		lastScreenH = main.height;
		if (failed || !ResConfig.enabled || ResConfig.scale >= 100) {
			lastW = main.width;
			lastH = main.height;
			return;
		}
		int w = Math.max(16, Math.round(main.width * ResConfig.scale / 100f));
		int h = Math.max(16, Math.round(main.height * ResConfig.scale / 100f));
		try {
			if (small == null) {
				small = new TextureTarget("ResVRG", w, h, true);
			} else if (small.width != w || small.height != h) {
				small.resize(w, h);
			}
			IrisCompat.separate(small);
			RenderSystem.getDevice().createCommandEncoder()
					.clearColorAndDepthTextures(small.getColorTexture(), 0, small.getDepthTexture(), 1.0);
		} catch (Throwable t) {
			fail("bikin layar kecil", t);
			return;
		}
		lastW = w;
		lastH = h;
		swapped = true;
	}

	/** akhir GameRenderer.renderLevel: perbesar layar kecil ke layar asli */
	public static void end(Minecraft mc) {
		if (!swapped) {
			return;
		}
		swapped = false;
		RenderTarget main = mc.getMainRenderTarget();
		try {
			blit(small, main);
		} catch (Throwable t) {
			fail("memperbesar gambar", t);
		}
	}

	private static void blit(RenderTarget src, RenderTarget dst) {
		int srcTex = ((GlTexture) src.getColorTexture()).glId();
		int dstTex = ((GlTexture) dst.getColorTexture()).glId();

		// bind lewat GlStateManager biar catatan state Minecraft tetap cocok sama keadaan GL yang asli
		int prevRead = GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
		int prevDraw = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
		boolean scissor = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);

		if (readFbo < 0) {
			readFbo = GlStateManager.glGenFramebuffers();
			drawFbo = GlStateManager.glGenFramebuffers();
		}
		GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, readFbo);
		GL30.glFramebufferTexture2D(GL30.GL_READ_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0, GL11.GL_TEXTURE_2D, srcTex, 0);
		GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, drawFbo);
		GL30.glFramebufferTexture2D(GL30.GL_DRAW_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0, GL11.GL_TEXTURE_2D, dstTex, 0);
		if (scissor) {
			GL11.glDisable(GL11.GL_SCISSOR_TEST);
		}
		GL30.glBlitFramebuffer(0, 0, src.width, src.height, 0, 0, dst.width, dst.height,
				GL11.GL_COLOR_BUFFER_BIT, ResConfig.sharp ? GL11.GL_NEAREST : GL11.GL_LINEAR);
		if (scissor) {
			GL11.glEnable(GL11.GL_SCISSOR_TEST);
		}
		GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, prevRead);
		GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, prevDraw);
	}

	private static void fail(String what, Throwable t) {
		failed = true;
		swapped = false;
		ResVRG.LOG.error("ResVRG: gagal {} - fitur resolusi dimatiin sampai game dibuka ulang", what, t);
	}

	public static boolean hasFailed() {
		return failed;
	}
}
