package com.tmrwcraft.client.screen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/**
 * Bedrock-style DJ Booth screen opened by right-clicking the DJ Deck block.
 * Controls built-in standalone DMX FX & BPM without external software.
 */
public class DjDeckScreen extends Screen {
	private static final int PW = 264;
	private static final int PH = 212;

	public DjDeckScreen() {
		super(Text.literal("STAGECRAFT DJ BOOTH"));
	}

	private void sendCmd(String cmd) {
		if (client != null && client.player != null) {
			client.player.networkHandler.sendChatCommand(cmd);
		}
	}

	@Override
	protected void init() {
		int px = (width - PW) / 2;
		int py = (height - PH) / 2;
		int lx = px + 14;
		int rx = px + 136;
		int bw = 114;
		int y = py + 42;

		addDrawableChild(BedrockUi.button(lx, y, bw, 22, "▶ Wave", BedrockUi.EMERALD, b -> sendCmd("stagecraft fx wave")));
		addDrawableChild(BedrockUi.button(rx, y, bw, 22, "▶ Rave", BedrockUi.EMERALD, b -> sendCmd("stagecraft fx rave")));

		addDrawableChild(BedrockUi.button(lx, y + 26, bw, 22, "🌈 Rainbow", BedrockUi.CYAN, b -> sendCmd("stagecraft fx rainbow")));
		addDrawableChild(BedrockUi.button(rx, y + 26, bw, 22, "🌅 Chill", BedrockUi.CYAN, b -> sendCmd("stagecraft fx chill")));

		int bpmW = 55;
		addDrawableChild(BedrockUi.button(lx, y + 58, bpmW, 20, "120 BPM", BedrockUi.BORDER, b -> sendCmd("stagecraft fx bpm 120")));
		addDrawableChild(BedrockUi.button(lx + 59, y + 58, bpmW, 20, "128 BPM", BedrockUi.BORDER, b -> sendCmd("stagecraft fx bpm 128")));
		addDrawableChild(BedrockUi.button(rx, y + 58, bpmW, 20, "140 BPM", BedrockUi.BORDER, b -> sendCmd("stagecraft fx bpm 140")));
		addDrawableChild(BedrockUi.button(rx + 59, y + 58, bpmW, 20, "160 BPM", BedrockUi.BORDER, b -> sendCmd("stagecraft fx bpm 160")));

		addDrawableChild(BedrockUi.button(lx, y + 88, bw, 22, "💥 Drop Hit", BedrockUi.AMBER, b -> {
			sendCmd("stagecraft fx blinder");
			sendCmd("stagecraft fx pyro");
		}));
		addDrawableChild(BedrockUi.button(rx, y + 88, bw, 22, "⏹ Stop FX", BedrockUi.RED, b -> sendCmd("stagecraft fx off")));

		addDrawableChild(BedrockUi.button(px + 82, y + 124, 100, 20, "Close", BedrockUi.BORDER, b -> close()));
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
		BedrockUi.drawPanel(ctx, px, py, PW, PH, BedrockUi.CYAN);
		ctx.drawTextWithShadow(textRenderer, title, px + 14, py + 12, BedrockUi.CYAN);
		ctx.drawTextWithShadow(textRenderer, Text.literal("Live FX & Tempo Control"), px + 14, py + 24, BedrockUi.TEXT_MUTED);
		super.render(ctx, mouseX, mouseY, delta);
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
