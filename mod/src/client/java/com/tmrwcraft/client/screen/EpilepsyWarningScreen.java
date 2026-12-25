package com.tmrwcraft.client.screen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/**
 * Unskippable 5-second blacked-out photosensitivity & epilepsy warning shown once per Minecraft session.
 */
public class EpilepsyWarningScreen extends Screen {
	private static final long DURATION_MS = 5000L;
	private final long openedAtMs;
	private final Runnable onComplete;
	private boolean completed = false;

	public EpilepsyWarningScreen(Runnable onComplete) {
		super(Text.literal("Aviso de Fotosensibilidad y Epilepsia"));
		this.openedAtMs = System.currentTimeMillis();
		this.onComplete = onComplete;
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return false;
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		return true;
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	@Override
	public void tick() {
		if (!completed && (System.currentTimeMillis() - openedAtMs) >= DURATION_MS) {
			completed = true;
			if (client != null) {
				client.setScreen(null);
			}
			if (onComplete != null) {
				onComplete.run();
			}
		}
	}

	@Override
	public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
		context.fill(0, 0, width, height, 0xFF000000);
	}

	@Override
	public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
		ctx.fill(0, 0, width, height, 0xFF000000);

		long elapsed = System.currentTimeMillis() - openedAtMs;
		long remMs = Math.max(0L, DURATION_MS - elapsed);
		int secLeft = (int) Math.ceil(remMs / 1000.0);

		int cx = width / 2;
		int cy = height / 2;

		ctx.drawCenteredTextWithShadow(textRenderer, "§c§l⚠ AVISO DE FOTOSENSIBILIDAD Y EPILEPSIA ⚠", cx, cy - 48, 0xFF4444);
		ctx.drawCenteredTextWithShadow(textRenderer, "Este servidor/mod contiene luces estroboscópicas intensas,", cx, cy - 22, 0xEAEAEA);
		ctx.drawCenteredTextWithShadow(textRenderer, "láseres, destellos rápidos, pirotecnia y patrones visuales", cx, cy - 8, 0xEAEAEA);
		ctx.drawCenteredTextWithShadow(textRenderer, "que pueden provocar molestias o crisis en personas fotosensibles.", cx, cy + 6, 0xEAEAEA);
		ctx.drawCenteredTextWithShadow(textRenderer, "Si experimentas mareos o fatiga visual, detén la reproducción.", cx, cy + 24, 0xAAAAAA);

		// Subtle 5s progress bar & countdown
		int barW = 180;
		int bx = cx - barW / 2;
		int by = cy + 48;
		float prog = Math.min(1.0f, (float) elapsed / DURATION_MS);
		ctx.fill(bx, by, bx + barW, by + 4, 0xFF262626);
		ctx.fill(bx, by, bx + Math.round(barW * prog), by + 4, 0xFFFF5555);
		ctx.drawCenteredTextWithShadow(textRenderer, "Continuando en " + secLeft + "s...", cx, by + 12, 0x888888);
	}
}
