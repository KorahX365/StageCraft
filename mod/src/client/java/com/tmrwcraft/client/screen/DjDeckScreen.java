package com.tmrwcraft.client.screen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/**
 * Interactive DJ Booth screen opened by right-clicking the DJ Deck block.
 */
public class DjDeckScreen extends Screen {
	public DjDeckScreen() {
		super(Text.literal("Cabina DJ - Lanzador de Shows"));
	}

	private void sendCmd(String cmd) {
		if (client != null && client.player != null) {
			client.player.networkHandler.sendChatCommand(cmd);
		}
	}

	@Override
	protected void init() {
		int cx = width / 2;
		int y = height / 2 - 75;
		addDrawableChild(ButtonWidget.builder(Text.literal("▶ Titanium (Future Rave)"), b -> {
			sendCmd("tmrw show play titanium");
			close();
		}).dimensions(cx - 110, y, 220, 22).build());

		addDrawableChild(ButtonWidget.builder(Text.literal("▶ James Hype - Ferrari"), b -> {
			sendCmd("tmrw show play ferrari");
			close();
		}).dimensions(cx - 110, y + 28, 220, 22).build());

		addDrawableChild(ButtonWidget.builder(Text.literal("⏹ Parar Show"), b -> {
			sendCmd("tmrw show stop");
			close();
		}).dimensions(cx - 110, y + 56, 220, 22).build());

		addDrawableChild(ButtonWidget.builder(Text.literal("🎧 AutoDJ (Spotify Live)"), b -> {
			if (client != null && client.player != null) {
				sendCmd("autodj " + client.player.getName().getString());
			}
			close();
		}).dimensions(cx - 110, y + 86, 220, 22).build());

		addDrawableChild(ButtonWidget.builder(Text.literal("⏹ Parar AutoDJ"), b -> {
			sendCmd("autodj stop");
			close();
		}).dimensions(cx - 110, y + 114, 220, 22).build());

		addDrawableChild(ButtonWidget.builder(Text.literal("Cerrar"), b -> close())
				.dimensions(cx - 50, y + 146, 100, 20).build());
	}

	@Override
	public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
		super.render(ctx, mouseX, mouseY, delta);
		ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 100, 0x00E5FF);
	}
}
