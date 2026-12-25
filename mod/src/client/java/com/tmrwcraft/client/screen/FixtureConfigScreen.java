package com.tmrwcraft.client.screen;

import com.tmrwcraft.block.DmxFixtureBlockEntity;
import com.tmrwcraft.net.SetFixtureDmxPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/**
 * Bedrock-style unified DMX configuration screen for all StageCraft fixtures.
 */
public class FixtureConfigScreen extends Screen {
	private static final int PW = 244;
	private static final int PH = 166;
	private final DmxFixtureBlockEntity blockEntity;
	private TextFieldWidget universeField;
	private TextFieldWidget addressField;

	public FixtureConfigScreen(DmxFixtureBlockEntity blockEntity) {
		super(Text.literal("DMX PATCHING"));
		this.blockEntity = blockEntity;
	}

	@Override
	protected void init() {
		int px = (width - PW) / 2;
		int py = (height - PH) / 2;
		int fx = px + 16;
		int fw = PW - 32;

		universeField = new TextFieldWidget(this.textRenderer, fx, py + 48, fw, 20, Text.literal("Universe"));
		universeField.setText(String.valueOf(blockEntity.getUniverse()));
		addDrawableChild(universeField);

		addressField = new TextFieldWidget(this.textRenderer, fx, py + 88, fw, 20, Text.literal("Address"));
		addressField.setText(String.valueOf(blockEntity.getStartAddress()));
		addDrawableChild(addressField);

		addDrawableChild(BedrockUi.button(fx, py + 118, 102, 20, "Save DMX", BedrockUi.EMERALD, button -> saveAndClose()));
		addDrawableChild(BedrockUi.button(fx + 110, py + 118, 102, 20, "Cancel", BedrockUi.BORDER, button -> close()));
	}

	private void saveAndClose() {
		int universe = parseIntOrDefault(universeField.getText(), blockEntity.getUniverse());
		int address = parseIntOrDefault(addressField.getText(), blockEntity.getStartAddress());
		universe = Math.max(0, Math.min(32767, universe));
		address = Math.max(1, Math.min(blockEntity.getMaxStartAddress(), address));

		ClientPlayNetworking.send(new SetFixtureDmxPayload(blockEntity.getPos(), universe, address));
		close();
	}

	private static int parseIntOrDefault(String text, int fallback) {
		try {
			return Integer.parseInt(text.trim());
		} catch (NumberFormatException e) {
			return fallback;
		}
	}

	@Override
	public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
		ctx.fill(0, 0, width, height, 0x880B0E14);
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		renderBackground(context, mouseX, mouseY, delta);
		int px = (width - PW) / 2;
		int py = (height - PH) / 2;
		BedrockUi.drawPanel(context, px, py, PW, PH, BedrockUi.EMERALD);

		context.drawTextWithShadow(this.textRenderer, Text.literal(blockEntity.getFixtureLabel()), px + 16, py + 12, BedrockUi.EMERALD_LIGHT);
		context.drawTextWithShadow(this.textRenderer, Text.literal("Art-Net Universe (0-32767):"), px + 16, py + 36, BedrockUi.TEXT_MUTED);
		context.drawTextWithShadow(
				this.textRenderer,
				Text.literal("DMX Address (1-" + blockEntity.getMaxStartAddress() + "):"),
				px + 16,
				py + 76,
				BedrockUi.TEXT_MUTED
		);
		context.drawCenteredTextWithShadow(
				this.textRenderer,
				Text.literal(blockEntity.getChannelLayoutHint()),
				width / 2,
				py + 146,
				BedrockUi.CYAN
		);
		super.render(context, mouseX, mouseY, delta);
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
