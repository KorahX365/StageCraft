package com.tmrwcraft.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Bedrock-style DJ Booth screen opened by right-clicking the DJ Deck block.
 * Controls built-in standalone DMX FX & BPM without external software.
 */
public class DjDeckScreen extends Screen {
	private static final int PW = 264;
	private static final int PH = 212;

	public DjDeckScreen() {
		super(Component.literal("STAGECRAFT DJ BOOTH"));
	}

	private void sendCmd(String cmd) {
		if (minecraft != null && minecraft.player != null) {
			minecraft.player.connection.sendCommand(cmd);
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

		addRenderableWidget(BedrockUi.button(lx, y, bw, 22, "▶ Wave", BedrockUi.EMERALD, b -> sendCmd("stagecraft fx wave")));
		addRenderableWidget(BedrockUi.button(rx, y, bw, 22, "▶ Rave", BedrockUi.EMERALD, b -> sendCmd("stagecraft fx rave")));

		addRenderableWidget(BedrockUi.button(lx, y + 26, bw, 22, "🌈 Rainbow", BedrockUi.CYAN, b -> sendCmd("stagecraft fx rainbow")));
		addRenderableWidget(BedrockUi.button(rx, y + 26, bw, 22, "🌅 Chill", BedrockUi.CYAN, b -> sendCmd("stagecraft fx chill")));

		int bpmW = 55;
		addRenderableWidget(BedrockUi.button(lx, y + 58, bpmW, 20, "120 BPM", BedrockUi.BORDER, b -> sendCmd("stagecraft fx bpm 120")));
		addRenderableWidget(BedrockUi.button(lx + 59, y + 58, bpmW, 20, "128 BPM", BedrockUi.BORDER, b -> sendCmd("stagecraft fx bpm 128")));
		addRenderableWidget(BedrockUi.button(rx, y + 58, bpmW, 20, "140 BPM", BedrockUi.BORDER, b -> sendCmd("stagecraft fx bpm 140")));
		addRenderableWidget(BedrockUi.button(rx + 59, y + 58, bpmW, 20, "160 BPM", BedrockUi.BORDER, b -> sendCmd("stagecraft fx bpm 160")));

		addRenderableWidget(BedrockUi.button(lx, y + 88, bw, 22, "💥 Drop Hit", BedrockUi.AMBER, b -> {
			sendCmd("stagecraft fx blinder");
			sendCmd("stagecraft fx pyro");
		}));
		addRenderableWidget(BedrockUi.button(rx, y + 88, bw, 22, "⏹ Stop FX", BedrockUi.RED, b -> sendCmd("stagecraft fx off")));

		addRenderableWidget(BedrockUi.button(px + 82, y + 124, 100, 20, "Close", BedrockUi.BORDER, b -> onClose()));
	}

//? if >=26.4 {
	/*@Override
	public void extractBackground(GuiGraphics ctx) {
*///?} else if >=26.1 {
	/*@Override
	public void extractBackground(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
*///?} else if >=1.20.5 {
	@Override
	public void renderBackground(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
//?} else {
	/*@Override
	public void renderBackground(GuiGraphics ctx) {
*///?}
		ctx.fill(0, 0, width, height, 0x880B0E14);
	}

//? if >=26.4 {
	/*@Override
	public void extractRenderState(GuiGraphics ctx) {
*///?} else if >=26.1 {
	/*@Override
	public void extractRenderState(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
*///?} else {
	@Override
	public void render(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
//?}
//? if >=26.4 {
		/*extractBackground(ctx);
*///?} else if >=26.1 {
		/*extractBackground(ctx, mouseX, mouseY, delta);
*///?} else if >=1.20.5 {
		renderBackground(ctx, mouseX, mouseY, delta);
//?} else {
		/*renderBackground(ctx);
*///?}
		int px = (width - PW) / 2;
		int py = (height - PH) / 2;
		BedrockUi.drawPanel(ctx, px, py, PW, PH, BedrockUi.CYAN);
		BedrockUi.drawText(ctx, font, title, px + 14, py + 12, BedrockUi.CYAN);
		BedrockUi.drawText(ctx, font, Component.literal("Live FX & Tempo Control"), px + 14, py + 24, BedrockUi.TEXT_MUTED);
//? if >=26.4 {
		/*super.extractRenderState(ctx);
*///?} else if >=26.1 {
		/*super.extractRenderState(ctx, mouseX, mouseY, delta);
*///?} else {
		super.render(ctx, mouseX, mouseY, delta);
//?}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
