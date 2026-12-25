package com.tmrwcraft.client.screen;

import com.tmrwcraft.block.DmxFixtureBlockEntity;
import com.tmrwcraft.net.SetFixtureDmxPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/**
 * Unified DMX configuration screen for all TmrwCraft festival fixtures.
 */
public class FixtureConfigScreen extends Screen {
	private final DmxFixtureBlockEntity blockEntity;
	private TextFieldWidget universeField;
	private TextFieldWidget addressField;

	public FixtureConfigScreen(DmxFixtureBlockEntity blockEntity) {
		super(Text.translatable("screen.tmrwcraft.fixture_config"));
		this.blockEntity = blockEntity;
	}

	@Override
	protected void init() {
		int centerX = this.width / 2;
		int centerY = this.height / 2;

		universeField = new TextFieldWidget(this.textRenderer, centerX - 60, centerY - 26, 120, 20, Text.literal("Universe"));
		universeField.setText(String.valueOf(blockEntity.getUniverse()));
		addDrawableChild(universeField);

		addressField = new TextFieldWidget(this.textRenderer, centerX - 60, centerY + 10, 120, 20, Text.literal("Address"));
		addressField.setText(String.valueOf(blockEntity.getStartAddress()));
		addDrawableChild(addressField);

		addDrawableChild(ButtonWidget.builder(Text.literal("Save DMX"), button -> saveAndClose())
				.dimensions(centerX - 60, centerY + 42, 120, 20)
				.build());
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
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		int centerX = this.width / 2;
		int centerY = this.height / 2;

		context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(blockEntity.getFixtureLabel()), centerX, centerY - 68, 0xFFFFFF);
		context.drawTextWithShadow(this.textRenderer, Text.literal("Art-Net Universe (0-32767):"), centerX - 60, centerY - 38, 0xCCCCCC);
		context.drawTextWithShadow(
				this.textRenderer,
				Text.literal("DMX Address (1-" + blockEntity.getMaxStartAddress() + "):"),
				centerX - 60,
				centerY - 2,
				0xCCCCCC
		);
		context.drawCenteredTextWithShadow(
				this.textRenderer,
				Text.literal(blockEntity.getChannelLayoutHint()),
				centerX,
				centerY + 72,
				0x88CCFF
		);
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
