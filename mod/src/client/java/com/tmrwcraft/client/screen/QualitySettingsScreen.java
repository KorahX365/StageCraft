package com.tmrwcraft.client.screen;

import com.tmrwcraft.client.TmrwQualityConfig;
import com.tmrwcraft.telemetry.StageCraftTelemetry;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Bedrock-style graphics quality & hardware-preset screen.
 * Shown automatically on first join to any world, and accessible anytime via /stagecraftc or FOH Desk.
 */
public class QualitySettingsScreen extends Screen {
	private static final int PW = 420;
	private static final int PH = 264;
	private final String worldKey;
	private final boolean firstJoinPrompt;
	private final TmrwQualityConfig.Preset recommended;
	private final String gpuName;
	private final int cpuThreads;

	public QualitySettingsScreen(String worldKey, boolean firstJoinPrompt) {
		super(Component.literal("STAGECRAFT — GRAPHICS QUALITY"));
		this.worldKey = worldKey;
		this.firstJoinPrompt = firstJoinPrompt;
		this.recommended = TmrwQualityConfig.detectRecommendedPreset();
		this.gpuName = TmrwQualityConfig.detectGpuName();
		this.cpuThreads = Runtime.getRuntime().availableProcessors();
		if (firstJoinPrompt && TmrwQualityConfig.get().configuredWorlds.isEmpty()) {
			TmrwQualityConfig.get().applyPreset(recommended);
		}
	}

	private void rebuild() {
		clearWidgets();
		init();
	}

	@Override
	protected void init() {
		TmrwQualityConfig q = TmrwQualityConfig.get();
		int px = (width - PW) / 2;
		int py = (height - PH) / 2;
		int top = py + 44;

		TmrwQualityConfig.Preset[] presets = TmrwQualityConfig.Preset.values();
		int pw = 76;
		int gap = 4;
		int startX = px + (PW - (presets.length * pw + (presets.length - 1) * gap)) / 2;
		for (int i = 0; i < presets.length; i++) {
			TmrwQualityConfig.Preset p = presets[i];
			boolean active = q.preset == p;
			String tag = (active ? "★ " : "") + switch (p) {
				case POTATO -> "Potato";
				case LOW -> "Low";
				case MEDIUM -> "Medium";
				case HIGH -> "High";
				case ULTRA -> "Ultra";
			};
			addRenderableWidget(BedrockUi.button(startX + i * (pw + gap), top, pw, 20, tag,
					active ? BedrockUi.EMERALD : BedrockUi.BORDER, b -> {
						q.applyPreset(p);
						rebuild();
					}));
		}

		int y = top + 28;
		int leftX = px + 14;
		int rightX = px + 214;
		int bw = 192;

		addRenderableWidget(BedrockUi.button(leftX, y, bw, 20, "Beam Render: " + q.beamRenderPercent + "%", BedrockUi.BORDER, b -> {
			q.beamRenderPercent = switch (q.beamRenderPercent) {
				case 25 -> 35;
				case 35 -> 50;
				case 50 -> 75;
				case 75 -> 100;
				default -> 25;
			};
			rebuild();
		}));

		addRenderableWidget(BedrockUi.button(rightX, y, bw, 20, "Floor Raycasts: " + (q.raycastsEnabled ? "ON" : "OFF"), BedrockUi.BORDER, b -> {
			q.raycastsEnabled = !q.raycastsEnabled;
			if (!q.raycastsEnabled) q.floorFootprints = false;
			rebuild();
		}));

		addRenderableWidget(BedrockUi.button(leftX, y + 24, bw, 20, "Floor Footprints: " + (q.floorFootprints ? "ON" : "OFF"), BedrockUi.BORDER, b -> {
			q.floorFootprints = !q.floorFootprints;
			if (q.floorFootprints) q.raycastsEnabled = true;
			rebuild();
		}));

		addRenderableWidget(BedrockUi.button(rightX, y + 24, bw, 20, "Laser Beams Max: " + q.laserBeamsMax, BedrockUi.BORDER, b -> {
			q.laserBeamsMax = switch (q.laserBeamsMax) {
				case 1 -> 3;
				case 3 -> 5;
				case 5 -> 7;
				default -> 1;
			};
			rebuild();
		}));

		String ledTxt = switch (q.ledWallQuality) {
			case 1 -> "Low (15Hz)";
			case 2 -> "Med (24Hz)";
			case 4 -> "Ultra (60Hz)";
			default -> "High (30Hz)";
		};
		addRenderableWidget(BedrockUi.button(leftX, y + 48, bw, 20, "LED Wall: " + ledTxt, BedrockUi.BORDER, b -> {
			q.ledWallQuality = (q.ledWallQuality % 4) + 1;
			rebuild();
		}));

		String pTxt = !q.particlesEnabled ? "OFF" : (q.particleDensity <= 0.4f ? "Low" : (q.particleDensity <= 0.7f ? "Med" : "High"));
		addRenderableWidget(BedrockUi.button(rightX, y + 48, bw, 20, "Pyro Particles: " + pTxt, BedrockUi.BORDER, b -> {
			if (!q.particlesEnabled) {
				q.particlesEnabled = true;
				q.particleDensity = 0.35f;
			} else if (q.particleDensity <= 0.4f) {
				q.particleDensity = 0.65f;
			} else if (q.particleDensity <= 0.7f) {
				q.particleDensity = 1.0f;
			} else {
				q.particlesEnabled = false;
			}
			rebuild();
		}));

		addRenderableWidget(BedrockUi.button(leftX, y + 72, bw, 20, "Render Dist: " + q.renderDistance + "m", BedrockUi.BORDER, b -> {
			q.renderDistance = switch (q.renderDistance) {
				case 96 -> 128;
				case 128 -> 160;
				case 160 -> 224;
				case 224 -> 256;
				default -> 96;
			};
			rebuild();
		}));

		boolean statsOn = StageCraftTelemetry.isEnabled();
		addRenderableWidget(BedrockUi.button(rightX, y + 72, bw, 20, "Stats Telemetry: " + (statsOn ? "ON" : "OFF"),
				statsOn ? BedrockUi.EMERALD : BedrockUi.BORDER, b -> {
					StageCraftTelemetry.setEnabled(!statsOn);
					rebuild();
				}));

		addRenderableWidget(BedrockUi.button(leftX, y + 104, bw, 22, "↺ Auto-Detect (" + recommended.label + ")", BedrockUi.CYAN, b -> {
			q.applyPreset(recommended);
			rebuild();
		}));

		addRenderableWidget(BedrockUi.button(rightX, y + 104, bw, 22, "✔ Save & Apply", BedrockUi.EMERALD, b -> {
			if (worldKey != null) {
				q.markWorldConfigured(worldKey);
			} else {
				q.save();
			}
			onClose();
		}));

		addRenderableWidget(BedrockUi.button(leftX, y + 132, PW - 28, 20,
				"StageCraft Mod (Debug): " + (q.modEnabled ? "ON" : "OFF"),
				q.modEnabled ? BedrockUi.EMERALD : BedrockUi.RED, b -> {
					q.modEnabled = !q.modEnabled;
					com.tmrwcraft.TmrwCraftMod.MOD_ENABLED = q.modEnabled;
					if (!q.modEnabled) {
						com.tmrwcraft.TmrwCraftClientMod.getAudioEngine().stop();
						com.tmrwcraft.TmrwCraftClientMod.getDmxManager().reset();
					}
					q.save();
					rebuild();
				}));
	}

	@Override
	public void onClose() {
		if (firstJoinPrompt && worldKey != null && !TmrwQualityConfig.get().isWorldConfigured(worldKey)) {
			TmrwQualityConfig.get().markWorldConfigured(worldKey);
		}
		super.onClose();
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
		String shortGpu = gpuName.length() > 44 ? gpuName.substring(0, 44) + "..." : gpuName;
		String sub = "Detected: " + shortGpu + " (" + cpuThreads + " threads) · Recommended: " + recommended.label;
		BedrockUi.drawText(ctx, font, Component.literal(sub), px + 14, py + 24, BedrockUi.CYAN);
//? if >=26.4 {
		/*super.extractRenderState(ctx);
*///?} else if >=26.1 {
		/*super.extractRenderState(ctx, mouseX, mouseY, delta);
*///?} else {
		super.render(ctx, mouseX, mouseY, delta);
//?}
	}
}
