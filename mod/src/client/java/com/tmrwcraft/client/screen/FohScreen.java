package com.tmrwcraft.client.screen;

import com.tmrwcraft.client.TmrwQualityConfig;
import com.tmrwcraft.telemetry.StageCraftTelemetry;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Bedrock-style FOH (Front of House) lighting & pyro control desk.
 * Runs 100% standalone via built-in server DMX FX commands (/stagecraft fx).
 */
public class FohScreen extends Screen {
	private static final int PW = 292;
	private static final int PH = 236;

	public FohScreen() {
		super(Component.literal("STAGECRAFT FOH DESK"));
	}

	private void sendCmd(String cmd) {
		if (minecraft != null && minecraft.player != null) {
			minecraft.player.connection.sendCommand(cmd);
		}
	}

	private void rebuild() {
		clearWidgets();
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

		addRenderableWidget(BedrockUi.button(lx, y, bw, 22, "▶ Wave Show", BedrockUi.EMERALD, b -> sendCmd("stagecraft fx wave")));
		addRenderableWidget(BedrockUi.button(rx, y, bw, 22, "▶ Rave Lasers", BedrockUi.EMERALD, b -> sendCmd("stagecraft fx rave")));

		addRenderableWidget(BedrockUi.button(lx, y + 26, bw, 22, "🌈 Rainbow Sweep", BedrockUi.CYAN, b -> sendCmd("stagecraft fx rainbow")));
		addRenderableWidget(BedrockUi.button(rx, y + 26, bw, 22, "🌅 Chill Wash", BedrockUi.CYAN, b -> sendCmd("stagecraft fx chill")));

		addRenderableWidget(BedrockUi.button(lx, y + 58, bw, 22, "💥 Blinder", BedrockUi.AMBER, b -> sendCmd("stagecraft fx blinder")));
		addRenderableWidget(BedrockUi.button(rx, y + 58, bw, 22, "🔥 Pyro Flame", BedrockUi.AMBER, b -> sendCmd("stagecraft fx pyro")));

		addRenderableWidget(BedrockUi.button(lx, y + 84, bw, 22, "✨ Sparks", BedrockUi.AMBER, b -> sendCmd("stagecraft fx sparks")));
		addRenderableWidget(BedrockUi.button(rx, y + 84, bw, 22, "🎊 Confetti", BedrockUi.AMBER, b -> sendCmd("stagecraft fx confetti")));

		addRenderableWidget(BedrockUi.button(lx, y + 116, bw, 22, "⏹ Reset DMX", BedrockUi.BORDER, b -> sendCmd("stagecraft fx off")));
		addRenderableWidget(BedrockUi.button(rx, y + 116, bw, 22, "⚡ BLACKOUT", BedrockUi.RED, b -> sendCmd("stagecraft fx blackout")));

		boolean statsOn = StageCraftTelemetry.isEnabled();
		addRenderableWidget(BedrockUi.button(lx, y + 148, bw, 20, "⚙ Quality", BedrockUi.BORDER, b -> {
			if (minecraft != null) {
				minecraft.setScreen(new QualitySettingsScreen(TmrwQualityConfig.currentWorldKey(minecraft), false));
			}
		}));
		addRenderableWidget(BedrockUi.button(rx, y + 148, bw, 20, "Stats: " + (statsOn ? "ON" : "OFF"),
				statsOn ? BedrockUi.EMERALD : BedrockUi.BORDER, b -> {
					sendCmd("stagecraft stats " + (statsOn ? "off" : "on"));
					StageCraftTelemetry.setEnabled(!statsOn);
					rebuild();
				}));

		addRenderableWidget(BedrockUi.button(px + 96, y + 174, 100, 18, "Close", BedrockUi.BORDER, b -> onClose()));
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
		BedrockUi.drawPanel(ctx, px, py, PW, PH, BedrockUi.EMERALD);
		BedrockUi.drawText(ctx, font, title, px + 14, py + 12, BedrockUi.EMERALD_LIGHT);
		BedrockUi.drawText(ctx, font, Component.literal("Standalone DMX & Art-Net Ready"), px + 14, py + 24, BedrockUi.TEXT_MUTED);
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
