package com.svreg.resvrg;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/**
 * /resvrg              buka menu
 * /resvrg info         status di chat
 * /resvrg <25-100>     langsung set resolusi (persen)
 * /resvrg on | off
 */
public final class ResCommands {
	private ResCommands() {
	}

	private static void say(FabricClientCommandSource src, String msg) {
		src.sendFeedback(Component.literal("§b[ResVRG]§r " + msg));
	}

	public static String[] status() {
		Minecraft mc = Minecraft.getInstance();
		String state;
		if (RenderScaler.hasFailed()) {
			state = "§cError, fitur dimatiin (cek log, buka ulang game)";
		} else if (!ResConfig.enabled) {
			state = "§cOFF§r (resolusi penuh)";
		} else {
			state = "§aON§r  " + ResConfig.scale + "%";
		}
		return new String[]{
				"Status: " + state,
				"Dunia digambar: " + RenderScaler.lastW + " x " + RenderScaler.lastH
						+ "  |  Layar: " + RenderScaler.lastScreenW + " x " + RenderScaler.lastScreenH,
				"FPS: " + mc.getFps()
		};
	}

	public static void register() {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(
				ClientCommandManager.literal("resvrg")
						.executes(c -> {
							ResScreen.openSoon();
							return 1;
						})
						.then(ClientCommandManager.literal("info").executes(c -> {
							for (String line : status()) {
								say(c.getSource(), line);
							}
							return 1;
						}))
						.then(ClientCommandManager.literal("on").executes(c -> {
							ResConfig.enabled = true;
							ResConfig.save();
							say(c.getSource(), "ON, resolusi " + ResConfig.scale + "%");
							return 1;
						}))
						.then(ClientCommandManager.literal("off").executes(c -> {
							ResConfig.enabled = false;
							ResConfig.save();
							say(c.getSource(), "OFF, resolusi penuh");
							return 1;
						}))
						.then(ClientCommandManager.argument("persen", IntegerArgumentType.integer(ResConfig.MIN_SCALE, ResConfig.MAX_SCALE))
								.executes(c -> {
									ResConfig.scale = ResConfig.clamp(IntegerArgumentType.getInteger(c, "persen"));
									ResConfig.enabled = true;
									ResConfig.save();
									say(c.getSource(), "resolusi dunia: " + ResConfig.scale + "%");
									return 1;
								}))
		));
	}
}
