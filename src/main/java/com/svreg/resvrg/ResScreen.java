package com.svreg.resvrg;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** menu ResVRG: Options -> tombol ResVRG (pojok kiri atas), tombol J, atau /resvrg di chat. Setelan langsung disimpan. */
public class ResScreen extends Screen {
	private static KeyMapping key;
	private static boolean openNextTick = false;

	private final Screen parent;

	public ResScreen(Screen parent) {
		super(Component.literal("ResVRG - Resolusi Dunia"));
		this.parent = parent;
	}

	public static void register() {
		// tombol "ResVRG" di pojok kiri atas menu Options (Esc -> Options..., atau dari layar judul)
		ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
			if (screen instanceof OptionsScreen) {
				Screens.getButtons(screen).add(Button.builder(Component.literal("ResVRG"), b -> client.setScreen(new ResScreen(screen)))
						.pos(6, 6).size(64, 20)
						.tooltip(Tooltip.create(Component.literal("Setelan resolusi dunia (mod ResVRG)")))
						.build());
			}
		});
		key = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.resvrg.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, KeyMapping.Category.MISC));
	}

	/** dari perintah chat: layar chat nutup dulu, jadi menu dibuka tick berikutnya */
	public static void openSoon() {
		openNextTick = true;
	}

	public static void tick(Minecraft mc) {
		if (openNextTick && mc.screen == null) {
			openNextTick = false;
			mc.setScreen(new ResScreen(null));
		}
		if (key != null) {
			while (key.consumeClick()) {
				if (mc.screen == null) {
					mc.setScreen(new ResScreen(null));
				}
			}
		}
	}

	private static Component onOff(String name, boolean v) {
		return Component.empty()
				.append(Component.literal(v ? "ON  " : "OFF  ").withStyle(v ? ChatFormatting.GREEN : ChatFormatting.RED, ChatFormatting.BOLD))
				.append(Component.literal(name));
	}

	private static Component scaleText() {
		return Component.empty()
				.append(Component.literal(ResConfig.scale + "%  ").withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD))
				.append(Component.literal("Resolusi dunia"));
	}

	private static Component filterText() {
		return Component.empty()
				.append(Component.literal(ResConfig.sharp ? "Tajam  " : "Halus  ").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD))
				.append(Component.literal("Filter perbesar"));
	}

	/** preset berikutnya yang lebih kecil; dari yang paling kecil balik ke 100% */
	static int nextPreset(int current) {
		for (int p : ResConfig.PRESETS) {
			if (p < current) {
				return p;
			}
		}
		return ResConfig.PRESETS[0];
	}

	@Override
	protected void init() {
		int w = 220, x = this.width / 2 - w / 2, y = Math.max(64, this.height / 2 - 40);
		this.addRenderableWidget(Button.builder(onOff("Resolusi ResVRG", ResConfig.enabled), b -> {
					ResConfig.enabled = !ResConfig.enabled;
					ResConfig.save();
					b.setMessage(onOff("Resolusi ResVRG", ResConfig.enabled));
				})
				.pos(x, y).size(w, 20)
				.tooltip(Tooltip.create(Component.literal("OFF = game digambar normal di resolusi penuh.")))
				.build());
		this.addRenderableWidget(Button.builder(scaleText(), b -> {
					ResConfig.scale = nextPreset(ResConfig.scale);
					ResConfig.save();
					b.setMessage(scaleText());
				})
				.pos(x, y + 24).size(w, 20)
				.tooltip(Tooltip.create(Component.literal("Ketuk buat ganti. Makin kecil makin ringan tapi makin burem. HUD & menu tetap tajam. Pakai shader: tiap ganti angka bakal patah sebentar sekali (normal).")))
				.build());
		this.addRenderableWidget(Button.builder(filterText(), b -> {
					ResConfig.sharp = !ResConfig.sharp;
					ResConfig.save();
					b.setMessage(filterText());
				})
				.pos(x, y + 48).size(w, 20)
				.tooltip(Tooltip.create(Component.literal("Halus = sedikit blur, enak di resolusi rendah. Tajam = kotak-kotak gaya pixel.")))
				.build());
		this.addRenderableWidget(Button.builder(Component.literal("Selesai"), b -> this.onClose())
				.pos(this.width / 2 - 60, this.height - 28).size(120, 20)
				.build());
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		super.render(g, mouseX, mouseY, delta);
		g.drawCenteredString(this.font, this.title, this.width / 2, 10, 0xFF7FDBFF);
		int y = 26;
		for (String line : ResCommands.status()) {
			g.drawCenteredString(this.font, line, this.width / 2, y, 0xFFE0E0E0);
			y += 11;
		}
	}

	@Override
	public void onClose() {
		this.minecraft.setScreen(this.parent);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
