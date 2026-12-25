package com.tmrwcraft.client.screen;

import com.tmrwcraft.client.TmrwQualityConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/**
 * Interactive graphics quality & hardware-preset screen.
 * Shown automatically on first join to any server or singleplayer world,
 * and accessible anytime via /tmrwc quality or the FOH console.
 */
public class QualitySettingsScreen extends Screen {
	private final String worldKey;
	private final boolean firstJoinPrompt;
	private final TmrwQualityConfig.Preset recommended;
	private final String gpuName;
	private final int cpuThreads;

	public QualitySettingsScreen(String worldKey, boolean firstJoinPrompt) {
		super(Text.literal("TmrwCraft - Ajustes de Calidad Gráfica"));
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
		clearChildren();
		init();
	}

	@Override
	protected void init() {
		TmrwQualityConfig q = TmrwQualityConfig.get();
		int cx = width / 2;
		int top = Math.max(46, height / 2 - 110);

		// Preset bar (5 presets)
		TmrwQualityConfig.Preset[] presets = TmrwQualityConfig.Preset.values();
		int pw = 76;
		int gap = 4;
		int startX = cx - (presets.length * pw + (presets.length - 1) * gap) / 2;
		for (int i = 0; i < presets.length; i++) {
			TmrwQualityConfig.Preset p = presets[i];
			String tag = (q.preset == p ? "★ " : "") + switch (p) {
				case POTATO -> "Patata";
				case LOW -> "Bajo";
				case MEDIUM -> "Medio";
				case HIGH -> "Alto";
				case ULTRA -> "Ultra";
			};
			addDrawableChild(ButtonWidget.builder(Text.literal(tag), b -> {
				q.applyPreset(p);
				rebuild();
			}).dimensions(startX + i * (pw + gap), top, pw, 20).build());
		}

		// Manual editable settings (2 columns)
		int y = top + 28;
		int leftX = cx - 196;
		int rightX = cx + 4;
		int bw = 192;

		addDrawableChild(ButtonWidget.builder(Text.literal("Haces Focos: " + q.beamRenderPercent + "%"), b -> {
			q.beamRenderPercent = switch (q.beamRenderPercent) {
				case 25 -> 35;
				case 35 -> 50;
				case 50 -> 75;
				case 75 -> 100;
				default -> 25;
			};
			rebuild();
		}).dimensions(leftX, y, bw, 20).build());

		addDrawableChild(ButtonWidget.builder(Text.literal("Raycasts Suelo: " + (q.raycastsEnabled ? "ON" : "OFF")), b -> {
			q.raycastsEnabled = !q.raycastsEnabled;
			if (!q.raycastsEnabled) q.floorFootprints = false;
			rebuild();
		}).dimensions(rightX, y, bw, 20).build());

		addDrawableChild(ButtonWidget.builder(Text.literal("Manchas de Luz: " + (q.floorFootprints ? "ON" : "OFF")), b -> {
			q.floorFootprints = !q.floorFootprints;
			if (q.floorFootprints) q.raycastsEnabled = true;
			rebuild();
		}).dimensions(leftX, y + 24, bw, 20).build());

		addDrawableChild(ButtonWidget.builder(Text.literal("Rayos por Láser: " + q.laserBeamsMax), b -> {
			q.laserBeamsMax = switch (q.laserBeamsMax) {
				case 1 -> 3;
				case 3 -> 5;
				case 5 -> 7;
				default -> 1;
			};
			rebuild();
		}).dimensions(rightX, y + 24, bw, 20).build());

		String ledTxt = switch (q.ledWallQuality) {
			case 1 -> "Baja (15Hz)";
			case 2 -> "Media (24Hz)";
			case 4 -> "Ultra (60Hz)";
			default -> "Alta (30Hz)";
		};
		addDrawableChild(ButtonWidget.builder(Text.literal("Pantalla LED: " + ledTxt), b -> {
			q.ledWallQuality = (q.ledWallQuality % 4) + 1;
			rebuild();
		}).dimensions(leftX, y + 48, bw, 20).build());

		String pTxt = !q.particlesEnabled ? "OFF" : (q.particleDensity <= 0.4f ? "Baja" : (q.particleDensity <= 0.7f ? "Media" : "Alta"));
		addDrawableChild(ButtonWidget.builder(Text.literal("Partículas Pyro/Humo: " + pTxt), b -> {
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
		}).dimensions(rightX, y + 48, bw, 20).build());

		addDrawableChild(ButtonWidget.builder(Text.literal("Distancia Render: " + q.renderDistance + "m"), b -> {
			q.renderDistance = switch (q.renderDistance) {
				case 96 -> 128;
				case 128 -> 160;
				case 160 -> 224;
				case 224 -> 256;
				default -> 96;
			};
			rebuild();
		}).dimensions(leftX, y + 72, bw, 20).build());

		addDrawableChild(ButtonWidget.builder(Text.literal("Fixtures Extra (U12): " + (q.extraFixturesEnabled ? "ON" : "OFF")), b -> {
			q.extraFixturesEnabled = !q.extraFixturesEnabled;
			rebuild();
		}).dimensions(rightX, y + 72, bw, 20).build());

		// Bottom action buttons
		addDrawableChild(ButtonWidget.builder(Text.literal("↺ Auto-Detectar (" + recommended.label + ")"), b -> {
			q.applyPreset(recommended);
			rebuild();
		}).dimensions(leftX, y + 104, bw, 22).build());

		addDrawableChild(ButtonWidget.builder(Text.literal("✔ Guardar y Aplicar"), b -> {
			if (worldKey != null) {
				q.markWorldConfigured(worldKey);
			} else {
				q.save();
			}
			close();
		}).dimensions(rightX, y + 104, bw, 22).build());
	}

	@Override
	public void close() {
		if (firstJoinPrompt && worldKey != null && !TmrwQualityConfig.get().isWorldConfigured(worldKey)) {
			TmrwQualityConfig.get().markWorldConfigured(worldKey);
		}
		super.close();
	}

	@Override
	public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
		super.render(ctx, mouseX, mouseY, delta);
		int cx = width / 2;
		int top = Math.max(46, height / 2 - 110);
		ctx.drawCenteredTextWithShadow(textRenderer, title, cx, top - 34, 0xFFB300);
		String shortGpu = gpuName.length() > 42 ? gpuName.substring(0, 42) + "..." : gpuName;
		String sub = firstJoinPrompt
				? "Primera entrada aquí — Recomendado: " + recommended.label + " (" + shortGpu + ", " + cpuThreads + " hilos)"
				: "Detectado: " + shortGpu + " (" + cpuThreads + " hilos) — Mismo show para cualquier PC";
		ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(sub), cx, top - 18, 0xB8E0FF);
	}
}
