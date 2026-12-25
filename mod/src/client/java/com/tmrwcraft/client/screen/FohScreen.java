package com.tmrwcraft.client.screen;

import com.tmrwcraft.client.TmrwQualityConfig;
import com.tmrwcraft.telemetry.StageCraftTelemetry;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/**
 * Bedrock-style FOH (Front of House) lighting & pyro control desk.
 * Runs 100% standalone via built-in server DMX FX commands (/stagecraft fx).
 */
public class FohScreen extends Screen {
	private static final int PW = 292;
	private static final int PH = 236;

	public FohScreen() {
		super(Text.literal("STAGECRAFT FOH DESK"));
	}

	private void sendCmd(String cmd) {
		if (client != null && client.player != null) {
			client.player.networkHandler.sendChatCommand(cmd);
		}
	}

	private void rebuild() {
		clearChildren();
		init();
	}

	@Override
	protected void init() {
		int px = (width - PW) / 2;
		int py = (height - PH) / 2;
		int lx = px + 14;
		int rx = px + 150;
		int bw = 128;
		int y = py + 42;

		addDrawableChild(BedrockUi.button(lx, y, bw, 22, "▶ Wave Show", BedrockUi.EMERALD, b -> sendCmd("stagecraft fx wave")));
		addDrawableChild(BedrockUi.button(rx, y, bw, 22, "▶ Rave Lasers", BedrockUi.EMERALD, b -> sendCmd("stagecraft fx rave")));

		addDrawableChild(BedrockUi.button(lx, y + 26, bw, 22, "🌈 Rainbow Sweep", BedrockUi.CYAN, b -> sendCmd("stagecraft fx rainbow")));
		addDrawableChild(BedrockUi.button(rx, y + 26, bw, 22, "🌅 Chill Wash", BedrockUi.CYAN, b -> sendCmd("stagecraft fx chill")));

		addDrawableChild(BedrockUi.button(lx, y + 58, bw, 22, "💥 Blinder", BedrockUi.AMBER, b -> sendCmd("stagecraft fx blinder")));
		addDrawableChild(BedrockUi.button(rx, y + 58, bw, 22, "🔥 Pyro Flame", BedrockUi.AMBER, b -> sendCmd("stagecraft fx pyro")));

		addDrawableChild(BedrockUi.button(lx, y + 84, bw, 22, "✨ Sparks", BedrockUi.AMBER, b -> sendCmd("stagecraft fx sparks")));
		addDrawableChild(BedrockUi.button(rx, y + 84, bw, 22, "🎊 Confetti", BedrockUi.AMBER, b -> sendCmd("stagecraft fx confetti")));

		addDrawableChild(BedrockUi.button(lx, y + 116, bw, 22, "⏹ Reset DMX", BedrockUi.BORDER, b -> sendCmd("stagecraft fx off")));
		addDrawableChild(BedrockUi.button(rx, y + 116, bw, 22, "⚡ BLACKOUT", BedrockUi.RED, b -> sendCmd("stagecraft fx blackout")));

		boolean statsOn = StageCraftTelemetry.isEnabled();
		addDrawableChild(BedrockUi.button(lx, y + 148, bw, 20, "⚙ Quality", BedrockUi.BORDER, b -> {
			if (client != null) {
				client.setScreen(new QualitySettingsScreen(TmrwQualityConfig.currentWorldKey(client), false));
			}
		}));
		addDrawableChild(BedrockUi.button(rx, y + 148, bw, 20, "Stats: " + (statsOn ? "ON" : "OFF"),
				statsOn ? BedrockUi.EMERALD : BedrockUi.BORDER, b -> {
					sendCmd("stagecraft stats " + (statsOn ? "off" : "on"));
					StageCraftTelemetry.setEnabled(!statsOn);
					rebuild();
				}));

		addDrawableChild(BedrockUi.button(px + 96, y + 174, 100, 18, "Close", BedrockUi.BORDER, b -> close()));
	}

	@Override
	public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
		ctx.fill(0, 0, width, height, 0x880B0E14);
	}

	@Override
	public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
		renderBackground(ctx, mouseX, mouseY, delta);
		int px = (width - PW) / 2;
		int py = (height - PH) / 2;
		BedrockUi.drawPanel(ctx, px, py, PW, PH, BedrockUi.EMERALD);
		ctx.drawTextWithShadow(textRenderer, title, px + 14, py + 12, BedrockUi.EMERALD_LIGHT);
		ctx.drawTextWithShadow(textRenderer, Text.literal("Standalone DMX & Art-Net Ready"), px + 14, py + 24, BedrockUi.TEXT_MUTED);
		super.render(ctx, mouseX, mouseY, delta);
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
