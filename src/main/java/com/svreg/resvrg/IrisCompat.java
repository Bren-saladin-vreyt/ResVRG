package com.svreg.resvrg;

import com.mojang.blaze3d.pipeline.RenderTarget;

import java.lang.reflect.Field;

/**
 * Iris nyatet "nomor versi depth buffer" tiap RenderTarget (mulai dari 0, naik tiap buffer dibikin ulang).
 * Iris cuma ganti depth buffer yang dia pakai kalau nomornya beda. Layar kecil kita dan layar asli bisa punya
 * nomor yang sama, jadi waktu ResVRG dimatiin Iris masih nempel ke depth buffer kecil kita -> gambar tetap kecil.
 * Solusi: nomor versi layar kecil kita dibikin jauh beda (mulai 1.000.000), jadi Iris selalu sadar waktu ganti layar.
 * Kalau Iris nggak dipasang, kelas ini nggak ngapa-ngapain.
 */
final class IrisCompat {
	private static final int BASE = 1_000_000;
	private static Field depthVersion, colorVersion;
	private static boolean looked = false;

	private IrisCompat() {
	}

	private static Field find(String name) {
		Class<?> c = RenderTarget.class;
		try {
			Field f = c.getDeclaredField(name);
			f.setAccessible(true);
			return f;
		} catch (Throwable t) {
			// Iris bisa aja ngeganti nama field-nya, cari yang namanya mirip
			for (Field f : c.getDeclaredFields()) {
				if (f.getType() == int.class && f.getName().endsWith(name.substring(name.indexOf('$') + 1))) {
					try {
						f.setAccessible(true);
						return f;
					} catch (Throwable ignored) {
					}
				}
			}
			return null;
		}
	}

	/** pastiin nomor versi layar kecil kita nggak pernah sama dengan layar asli */
	static void separate(RenderTarget small) {
		if (!looked) {
			looked = true;
			depthVersion = find("iris$depthBufferVersion");
			colorVersion = find("iris$colorBufferVersion");
			ResVRG.LOG.info("ResVRG: Iris depth-version field {}", depthVersion != null ? "ketemu" : "nggak ada (Iris nggak dipasang?)");
		}
		try {
			if (depthVersion != null && depthVersion.getInt(small) < BASE) {
				depthVersion.setInt(small, BASE + depthVersion.getInt(small));
			}
			if (colorVersion != null && colorVersion.getInt(small) < BASE) {
				colorVersion.setInt(small, BASE + colorVersion.getInt(small));
			}
		} catch (Throwable t) {
			ResVRG.LOG.warn("ResVRG: gagal atur versi buffer buat Iris", t);
		}
	}
}
