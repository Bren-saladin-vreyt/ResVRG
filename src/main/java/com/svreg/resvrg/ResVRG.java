package com.svreg.resvrg;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * ResVRG: mod optimasi buatan sendiri.
 * Tahap 1 (sekarang): resolusi tetap. Dunia 3D digambar ke layar kecil (misal 75%), lalu diperbesar ke layar asli.
 * HUD, chat dan menu digambar sesudahnya di resolusi penuh, jadi tetap tajam.
 * Tahap 2 nanti: resolusinya diatur otomatis ngikutin FPS.
 */
public class ResVRG implements ClientModInitializer {
	public static final String MOD_ID = "resvrg";
	public static final Logger LOG = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitializeClient() {
		LOG.info("ResVRG loaded");
		ResConfig.load();
		ResCommands.register();
		ResScreen.register();
		ClientTickEvents.END_CLIENT_TICK.register(ResScreen::tick);
	}
}
