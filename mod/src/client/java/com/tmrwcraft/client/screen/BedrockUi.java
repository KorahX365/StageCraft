package com.tmrwcraft.client.screen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/**
 * Shared Bedrock-style flat UI primitives for all StageCraft in-game screens.
 * Uses sharp 2px borders, dark slate surfaces (#161A20 / #212834), and emerald/cyan accents.
 */
public final class BedrockUi {
	public static final int BG_DARK = 0xF2161A20;
	public static final int BG_CARD = 0xFF212834;
	public static final int BG_SUBCARD = 0xFF181D26;
	public static final int BORDER = 0xFF334155;
	public static final int EMERALD = 0xFF10B981;
	public static final int EMERALD_LIGHT = 0xFF34D399;
	public static final int CYAN = 0xFF38BDF8;
	public static final int AMBER = 0xFFFBBF24;
	public static final int RED = 0xFFEF4444;
	public static final int TEXT_PRIMARY = 0xFFF8FAFC;
	public static final int TEXT_MUTED = 0xFF94A3B8;

	private BedrockUi() {
	}

	public static void drawPanel(DrawContext ctx, int x, int y, int w, int h, int accentColor) {
		ctx.fill(x, y, x + w, y + h, BG_CARD);
		drawBorder(ctx, x, y, w, h, 2, BORDER);
		ctx.fill(x, y, x + w, y + 3, accentColor);
	}

	public static void drawSubCard(DrawContext ctx, int x, int y, int w, int h) {
		ctx.fill(x, y, x + w, y + h, BG_SUBCARD);
		drawBorder(ctx, x, y, w, h, 1, BORDER);
	}

	public static void drawBorder(DrawContext ctx, int x, int y, int w, int h, int t, int color) {
		ctx.fill(x, y, x + w, y + t, color);
		ctx.fill(x, y + h - t, x + w, y + h, color);
		ctx.fill(x, y, x + t, y + h, color);
		ctx.fill(x + w - t, y, x + w, y + h, color);
	}

	public static BedrockButton button(int x, int y, int w, int h, String label, int accent, ButtonWidget.PressAction onPress) {
		return new BedrockButton(x, y, w, h, Text.literal(label), accent, onPress);
	}

	public static final class BedrockButton extends ButtonWidget {
		private final int accent;

		public BedrockButton(int x, int y, int w, int h, Text message, int accent, PressAction onPress) {
			super(x, y, w, h, message, onPress, DEFAULT_NARRATION_SUPPLIER);
			this.accent = accent;
		}

		@Override
		protected void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
			int bg = !this.active ? 0xFF14181F : (this.isHovered() ? 0xFF283244 : 0xFF1B222D);
			int borderColor = !this.active ? 0xFF252D3A : (this.isHovered() ? CYAN : this.accent);
			int textColor = !this.active ? 0xFF64748B : (this.isHovered() ? 0xFFFFFFFF : TEXT_PRIMARY);

			ctx.fill(getX(), getY(), getX() + width, getY() + height, bg);
			drawBorder(ctx, getX(), getY(), width, height, 2, borderColor);

			TextRenderer tr = MinecraftClient.getInstance().textRenderer;
			ctx.drawCenteredTextWithShadow(tr, getMessage(), getX() + width / 2, getY() + (height - 8) / 2, textColor);
		}
	}
}
