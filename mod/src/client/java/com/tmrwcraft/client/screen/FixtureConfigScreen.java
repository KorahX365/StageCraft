package com.tmrwcraft.client.screen;

import com.tmrwcraft.block.DmxFixtureBlockEntity;
import com.tmrwcraft.net.SetFixtureDmxPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
//? if <1.20.5 {
/*import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.FriendlyByteBuf;
*///?}
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

/**
 * Bedrock-style unified DMX configuration screen for all StageCraft fixtures.
 */
public class FixtureConfigScreen extends Screen {
	private static final int PW = 244;
	private static final int PH = 166;
	private final DmxFixtureBlockEntity blockEntity;
	private EditBox universeField;
	private EditBox addressField;

	public FixtureConfigScreen(DmxFixtureBlockEntity blockEntity) {
		super(Component.literal("DMX PATCHING"));
		this.blockEntity = blockEntity;
	}

	@Override
	protected void init() {
		int px = (width - PW) / 2;
		int py = (height - PH) / 2;
		int fx = px + 16;
		int fw = PW - 32;

		universeField = new EditBox(this.font, fx, py + 48, fw, 20, Component.literal("Universe"));
		universeField.setValue(String.valueOf(blockEntity.getUniverse()));
		addRenderableWidget(universeField);

		addressField = new EditBox(this.font, fx, py + 88, fw, 20, Component.literal("Address"));
		addressField.setValue(String.valueOf(blockEntity.getStartAddress()));
		addRenderableWidget(addressField);

		addRenderableWidget(BedrockUi.button(fx, py + 118, 102, 20, "Save DMX", BedrockUi.EMERALD, button -> saveAndClose()));
		addRenderableWidget(BedrockUi.button(fx + 110, py + 118, 102, 20, "Cancel", BedrockUi.BORDER, button -> onClose()));
	}

	private void saveAndClose() {
		int universe = parseIntOrDefault(universeField.getValue(), blockEntity.getUniverse());
		int address = parseIntOrDefault(addressField.getValue(), blockEntity.getStartAddress());
		universe = Math.max(0, Math.min(32767, universe));
		address = Math.max(1, Math.min(blockEntity.getMaxStartAddress(), address));

//? if >=1.20.5 {
		ClientPlayNetworking.send(new SetFixtureDmxPayload(blockEntity.getBlockPos(), universe, address));
//?} else {
		/*FriendlyByteBuf buf = PacketByteBufs.create();
		new SetFixtureDmxPayload(blockEntity.getBlockPos(), universe, address).write(buf);
		ClientPlayNetworking.send(SetFixtureDmxPayload.CHANNEL, buf);
*///?}
		onClose();
	}

	private static int parseIntOrDefault(String text, int fallback) {
		try {
			return Integer.parseInt(text.trim());
		} catch (NumberFormatException e) {
			return fallback;
		}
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
	public void extractRenderState(GuiGraphics context) {
*///?} else if >=26.1 {
	/*@Override
	public void extractRenderState(GuiGraphics context, int mouseX, int mouseY, float delta) {
*///?} else {
	@Override
	public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
//?}
//? if >=26.4 {
		/*extractBackground(context);
*///?} else if >=26.1 {
		/*extractBackground(context, mouseX, mouseY, delta);
*///?} else if >=1.20.5 {
		renderBackground(context, mouseX, mouseY, delta);
//?} else {
		/*renderBackground(context);
*///?}
		int px = (width - PW) / 2;
		int py = (height - PH) / 2;
		BedrockUi.drawPanel(context, px, py, PW, PH, BedrockUi.EMERALD);

		BedrockUi.drawText(context, this.font, Component.literal(blockEntity.getFixtureLabel()), px + 16, py + 12, BedrockUi.EMERALD_LIGHT);
		BedrockUi.drawText(context, this.font, Component.literal("Art-Net Universe (0-32767):"), px + 16, py + 36, BedrockUi.TEXT_MUTED);
		BedrockUi.drawText(context, 
				this.font,
				Component.literal("DMX Address (1-" + blockEntity.getMaxStartAddress() + "):"),
				px + 16,
				py + 76,
				BedrockUi.TEXT_MUTED
		);
		BedrockUi.drawCenteredText(context, 
				this.font,
				Component.literal(blockEntity.getChannelLayoutHint()),
				width / 2,
				py + 146,
				BedrockUi.CYAN
		);
//? if >=26.4 {
		/*super.extractRenderState(context);
*///?} else if >=26.1 {
		/*super.extractRenderState(context, mouseX, mouseY, delta);
*///?} else {
		super.render(context, mouseX, mouseY, delta);
//?}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
