package com.svreg.resvrg;

import net.fabricmc.loader.api.FabricLoader;

import java.io.BufferedWriter;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** setelan ResVRG, disimpan di .minecraft/config/resvrg.properties */
public final class ResConfig {
	/** ON/OFF fitur resolusi */
	public static volatile boolean enabled = true;
	/** resolusi dunia 3D dalam persen dari layar asli (25..100) */
	public static volatile int scale = 75;
	/** true = Tajam (piksel kotak-kotak), false = Halus (diblur dikit, cocok buat resolusi rendah) */
	public static volatile boolean sharp = false;

	/** pilihan resolusi yang bisa diketuk di menu */
	public static final int[] PRESETS = {100, 90, 85, 80, 75, 70, 65, 60, 50, 40, 33, 25};
	public static final int MIN_SCALE = 25, MAX_SCALE = 100;

	private ResConfig() {
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("resvrg.properties");
	}

	public static int clamp(int s) {
		return Math.max(MIN_SCALE, Math.min(MAX_SCALE, s));
	}

	public static void load() {
		Path f = file();
		if (!Files.exists(f)) {
			save();
			return;
		}
		Properties p = new Properties();
		try (InputStream in = Files.newInputStream(f)) {
			p.load(in);
			enabled = Boolean.parseBoolean(p.getProperty("aktif", "true").trim());
			scale = clamp(Integer.parseInt(p.getProperty("resolusi", "75").trim()));
			sharp = "tajam".equalsIgnoreCase(p.getProperty("filter", "halus").trim());
		} catch (Exception e) {
			ResVRG.LOG.warn("ResVRG: gagal baca {}", f);
		}
	}

	public static void save() {
		Path f = file();
		try {
			Files.createDirectories(f.getParent());
			try (BufferedWriter w = Files.newBufferedWriter(f, StandardCharsets.UTF_8)) {
				w.write("# ResVRG - setelan (bisa juga diubah lewat menu: Options -> tombol ResVRG di pojok kiri atas)\n");
				w.write("\n# true = fitur resolusi nyala, false = mati (game normal)\n");
				w.write("aktif=" + enabled + "\n");
				w.write("\n# resolusi dunia 3D dalam persen dari layar (25 - 100). Makin kecil makin ringan tapi makin burem.\n");
				w.write("# HUD, chat dan menu tetap tajam berapapun angkanya.\n");
				w.write("resolusi=" + scale + "\n");
				w.write("\n# cara gambar diperbesar ke layar: halus (sedikit blur, enak di resolusi rendah) atau tajam (kotak-kotak, gaya pixel)\n");
				w.write("filter=" + (sharp ? "tajam" : "halus") + "\n");
			}
		} catch (Exception e) {
			ResVRG.LOG.warn("ResVRG: gagal simpan {}", f);
		}
	}
}
