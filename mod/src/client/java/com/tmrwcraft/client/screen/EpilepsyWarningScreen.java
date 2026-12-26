package com.tmrwcraft.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Unskippable 5-second blacked-out photosensitivity & epilepsy warning shown once per Minecraft session.
 */
public class EpilepsyWarningScreen extends Screen {
	private static final long DURATION_MS = 5000L;
	private final long openedAtMs;
	private final Runnable onComplete;
	private boolean completed = false;

	public EpilepsyWarningScreen(Runnable onComplete) {
		super(Component.literal("Aviso de Fotosensibilidad y Epilepsia"));
		this.openedAtMs = System.currentTimeMillis();
		this.onComplete = onComplete;
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return false;
	}

//? if >=1.21.9 {
	/*@Override
	public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
		return true;
	}
*///?} else {
	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		return true;
	}
//?}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void tick() {
		if (!completed && (System.currentTimeMillis() - openedAtMs) >= DURATION_MS) {
			completed = true;
			if (minecraft != null) {
				minecraft.setScreen(null);
			}
			if (onComplete != null) {
				onComplete.run();
			}
		}
	}

//? if >=26.4 {
	/*@Override
	public void extractBackground(GuiGraphics context) {
		context.fill(0, 0, width, height, 0xFF000000);
	}
*///?} else if >=26.1 {
	/*@Override
	public void extractBackground(GuiGraphics context, int mouseX, int mouseY, float delta) {
		context.fill(0, 0, width, height, 0xFF000000);
	}
*///?} else if >=1.20.5 {
	@Override
	public void renderBackground(GuiGraphics context, int mouseX, int mouseY, float delta) {
		context.fill(0, 0, width, height, 0xFF000000);
	}
//?} else {
	/*@Override
	public void renderBackground(GuiGraphics context) {
		context.fill(0, 0, width, height, 0xFF000000);
	}
*///?}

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
		ctx.fill(0, 0, width, height, 0xFF000000);

		long elapsed = System.currentTimeMillis() - openedAtMs;
		long remMs = Math.max(0L, DURATION_MS - elapsed);
		int secLeft = (int) Math.ceil(remMs / 1000.0);

		int cx = width / 2;
		int cy = height / 2;

		BedrockUi.drawCenteredText(ctx, font, "§c§l⚠ AVISO DE FOTOSENSIBILIDAD Y EPILEPSIA ⚠", cx, cy - 48, 0xFF4444);
		BedrockUi.drawCenteredText(ctx, font, "Este servidor/mod contiene luces estroboscópicas intensas,", cx, cy - 22, 0xEAEAEA);
		BedrockUi.drawCenteredText(ctx, font, "láseres, destellos rápidos, pirotecnia y patrones visuales", cx, cy - 8, 0xEAEAEA);
		BedrockUi.drawCenteredText(ctx, font, "que pueden provocar molestias o crisis en personas fotosensibles.", cx, cy + 6, 0xEAEAEA);
		BedrockUi.drawCenteredText(ctx, font, "Si experimentas mareos o fatiga visual, detén la reproducción.", cx, cy + 24, 0xAAAAAA);

		// Subtle 5s progress bar & countdown
		int barW = 180;
		int bx = cx - barW / 2;
		int by = cy + 48;
		float prog = Math.min(1.0f, (float) elapsed / DURATION_MS);
		ctx.fill(bx, by, bx + barW, by + 4, 0xFF262626);
		ctx.fill(bx, by, bx + Math.round(barW * prog), by + 4, 0xFFFF5555);
		BedrockUi.drawCenteredText(ctx, font, "Continuando en " + secLeft + "s...", cx, by + 12, 0x888888);
	}
}
