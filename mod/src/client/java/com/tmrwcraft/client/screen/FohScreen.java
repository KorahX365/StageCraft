package com.tmrwcraft.client.screen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/**
 * Interactive FOH (Front of House) lighting & pyro control desk screen.
 * Runs 100% standalone via built-in server DMX FX commands (/stagecraft fx).
 */
public class FohScreen extends Screen {
	public FohScreen() {
		super(Text.literal("StageCraft FOH — Lighting & Pyro Desk"));
	}

	private void sendCmd(String cmd) {
		if (client != null && client.player != null) {
			client.player.networkHandler.sendChatCommand(cmd);
		}
	}

	@Override
	protected void init() {
		int cx = width / 2;
		int y = height / 2 - 80;

		addDrawableChild(ButtonWidget.builder(Text.literal("▶ Wave Show"), b -> sendCmd("stagecraft fx wave"))
				.dimensions(cx - 125, y, 120, 22).build());
		addDrawableChild(ButtonWidget.builder(Text.literal("▶ Rave Lasers"), b -> sendCmd("stagecraft fx rave"))
				.dimensions(cx + 5, y, 120, 22).build());

		addDrawableChild(ButtonWidget.builder(Text.literal("💥 Blinder"), b -> sendCmd("stagecraft fx blinder"))
				.dimensions(cx - 125, y + 28, 120, 22).build());
		addDrawableChild(ButtonWidget.builder(Text.literal("🔥 Pyro Flame"), b -> sendCmd("stagecraft fx pyro"))
				.dimensions(cx + 5, y + 28, 120, 22).build());

		addDrawableChild(ButtonWidget.builder(Text.literal("✨ Sparks"), b -> sendCmd("stagecraft fx sparks"))
				.dimensions(cx - 125, y + 56, 120, 22).build());
		addDrawableChild(ButtonWidget.builder(Text.literal("🎊 Confetti"), b -> sendCmd("stagecraft fx confetti"))
				.dimensions(cx + 5, y + 56, 120, 22).build());

		addDrawableChild(ButtonWidget.builder(Text.literal("⏹ Reset DMX"), b -> sendCmd("stagecraft fx off"))
				.dimensions(cx - 125, y + 86, 120, 22).build());
		addDrawableChild(ButtonWidget.builder(Text.literal("⚡ BLACKOUT"), b -> sendCmd("stagecraft fx blackout"))
				.dimensions(cx + 5, y + 86, 120, 22).build());

		addDrawableChild(ButtonWidget.builder(Text.literal("🌈 Rainbow Sweep"), b -> sendCmd("stagecraft fx rainbow"))
				.dimensions(cx - 125, y + 116, 120, 22).build());
		addDrawableChild(ButtonWidget.builder(Text.literal("🌅 Chill Wash"), b -> sendCmd("stagecraft fx chill"))
				.dimensions(cx + 5, y + 116, 120, 22).build());

		addDrawableChild(ButtonWidget.builder(Text.literal("⚙ Quality Settings"), b -> {
			if (client != null) {
				client.setScreen(new QualitySettingsScreen(com.tmrwcraft.client.TmrwQualityConfig.currentWorldKey(client), false));
			}
		}).dimensions(cx - 125, y + 146, 120, 20).build());

		addDrawableChild(ButtonWidget.builder(Text.literal("Close"), b -> close())
				.dimensions(cx + 5, y + 146, 120, 20).build());
	}

	@Override
	public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
		super.render(ctx, mouseX, mouseY, delta);
		ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 104, 0x10B981);
	}
}
