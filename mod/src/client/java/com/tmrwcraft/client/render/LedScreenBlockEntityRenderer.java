package com.tmrwcraft.client.render;

import com.tmrwcraft.TmrwCraftClientMod;
import com.tmrwcraft.TmrwCraftMod;
import com.tmrwcraft.block.LedScreenBlock;
import com.tmrwcraft.client.TmrwQualityConfig;
import com.tmrwcraft.dmx.DmxUniverse;
import net.minecraft.client.Minecraft;
//? if <26.1 {
import net.minecraft.client.renderer.LightTexture;
//?}
import net.minecraft.client.renderer.texture.OverlayTexture;
//? if <1.21.11 {
import net.minecraft.client.renderer.RenderType;
//?}
import com.mojang.blaze3d.vertex.VertexConsumer;
//? if <1.21.9 {
import net.minecraft.client.renderer.MultiBufferSource;
//?}
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import com.mojang.blaze3d.platform.NativeImage;
//? if >=26.4 {
/*import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
*///?} else {
import net.minecraft.client.renderer.texture.DynamicTexture;
//?}
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;

/**
 * High-Resolution (4x4 sub-pixels per block) DMX LED Video Wall renderer.
 * Patterns: Solid, Pulse, HD Equalizer, Butterfly Wings, Plus/Diamond, Radial Tunnel, Hyper Strobe.
 */
//? if >=1.21.9 {
/*public class LedScreenBlockEntityRenderer implements BlockEntityRenderer<LedScreenBlock.LedScreenBlockEntity, FixtureRenderUtils.CompatRenderState<LedScreenBlock.LedScreenBlockEntity>> {
*///?} else {
public class LedScreenBlockEntityRenderer implements BlockEntityRenderer<LedScreenBlock.LedScreenBlockEntity> {
//?}
	private static final int SUB = 3; // 3x3 HD sub-pixels per block (315x105 full-wall resolution)
	private static int wallMinX = Integer.MAX_VALUE;
	private static int wallMaxX = Integer.MIN_VALUE;
	private static int wallMinY = Integer.MAX_VALUE;
	private static int wallMaxY = Integer.MIN_VALUE;
	private static long lastResetMs = 0L;

	private static final ResourceLocation VIDEO_TEX_ID = ResourceLocation.fromNamespaceAndPath(TmrwCraftMod.MOD_ID, "dynamic/led_video");
//? if <26.4 {
	private static DynamicTexture videoTex;
//?}
	private static int videoTexW = 0;
	private static int videoTexH = 0;
	private static long uploadedVideoSeq = -1L;

	private static final ResourceLocation PROC_TEX_ID = ResourceLocation.fromNamespaceAndPath(TmrwCraftMod.MOD_ID, "dynamic/led_proc");
	private static int procW = 192;
	private static int procH = 64;
//? if <26.4 {
	private static DynamicTexture procTex;
//?} else {
	/*private static boolean procTexRegistered = false;
	private static boolean videoTexRegistered = false;
*///?}

	private static boolean hasVideoTex() {
//? if <26.4 {
		return videoTex != null;
//?} else {
		/*return videoTexRegistered;
*///?}
	}

	private static boolean hasProcTex() {
//? if <26.4 {
		return procTex != null;
//?} else {
		/*return procTexRegistered;
*///?}
	}
	private static long lastProcUpdateMs = 0L;
	private static int lastProcPattern = -1;
	private static double lastProcAspect = -1.0;

	private static void ensureProcTextureUpdated(long nowMs, int pattern, double t, double aspect, int quality) {
		int targetW = switch (quality) {
			case 1 -> 160;
			case 2 -> 240;
			case 4 -> 420;
			default -> 320;
		};
		int targetH = switch (quality) {
			case 1 -> 54;
			case 2 -> 80;
			case 4 -> 140;
			default -> 108;
		};
		long intervalMs = switch (quality) {
			case 1 -> 50L;
			case 2 -> 33L;
			case 4 -> 16L;
			default -> 33L;
		};
//? if >=26.4 {
		/*if (procTexRegistered && procW == targetW && procH == targetH && pattern == lastProcPattern && Math.abs(aspect - lastProcAspect) < 0.05 && (nowMs - lastProcUpdateMs) < intervalMs) {
			return;
		}
		procW = targetW;
		procH = targetH;
		lastProcUpdateMs = nowMs;
		lastProcPattern = pattern;
		lastProcAspect = aspect;
		NativeImage ni = new NativeImage(procW, procH, false);
		for (int py = 0; py < procH; py++) {
			double ny = 1.0 - (2.0 * (py + 0.5) / procH);
			int gy = py;
			for (int px = 0; px < procW; px++) {
				double nx = (2.0 * (px + 0.5) / procW) - 1.0;
				float mod = evalPattern(pattern, nx, ny, aspect, px, gy, t);
				int a = mod <= 0.02f ? 0 : Math.max(0, Math.min(255, Math.round(mod * 255.0f)));
				int v = mod > 0.88f ? 255 : 235;
				ni.setPixelABGR(px, py, (a << 24) | (v << 16) | (v << 8) | v);
			}
		}
		TextureResources res = TextureResources.from2dImage(() -> "stagecraft_led_proc", ni);
		Minecraft.getInstance().getTextureManager().registerProvider(PROC_TEX_ID, new ExternalTextureProvider(res));
		procTexRegistered = true;
*///?} else {
		if (procTex == null || procW != targetW || procH != targetH) {
			if (procTex != null) procTex.close();
			procW = targetW;
			procH = targetH;
//? if >=1.21.5 {
			/*procTex = new DynamicTexture(() -> "stagecraft_led_proc", procW, procH, false);
*///?} else {
			procTex = new DynamicTexture(procW, procH, false);
//?}
			Minecraft.getInstance().getTextureManager().register(PROC_TEX_ID, procTex);
			lastProcPattern = -1;
		}
		if (pattern == lastProcPattern && Math.abs(aspect - lastProcAspect) < 0.05 && (nowMs - lastProcUpdateMs) < intervalMs) {
			return;
		}
		lastProcUpdateMs = nowMs;
		lastProcPattern = pattern;
		lastProcAspect = aspect;
		NativeImage ni = procTex.getPixels();
		if (ni == null) return;
		for (int py = 0; py < procH; py++) {
			double ny = 1.0 - (2.0 * (py + 0.5) / procH);
			int gy = py;
			for (int px = 0; px < procW; px++) {
				double nx = (2.0 * (px + 0.5) / procW) - 1.0;
				float mod = evalPattern(pattern, nx, ny, aspect, px, gy, t);
				int a = mod <= 0.02f ? 0 : Math.max(0, Math.min(255, Math.round(mod * 255.0f)));
				int v = mod > 0.88f ? 255 : 235;
//? if >=1.21.2 {
				/*ni.setPixelABGR(px, py, (a << 24) | (v << 16) | (v << 8) | v);
*///?} else {
				ni.setPixelRGBA(px, py, (a << 24) | (v << 16) | (v << 8) | v);
//?}
			}
		}
		procTex.upload();
//?}
	}

	public LedScreenBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
	}

	private static void ensureVideoTextureUploaded(long seq, byte[] jpgOrRaw) {
		if (seq == uploadedVideoSeq || jpgOrRaw == null || jpgOrRaw.length < 4) return;
		uploadedVideoSeq = seq;
		try {
			BufferedImage img = ImageIO.read(new ByteArrayInputStream(jpgOrRaw));
			if (img == null) return;
			int w = img.getWidth();
			int h = img.getHeight();
//? if >=26.4 {
			/*videoTexW = w;
			videoTexH = h;
			NativeImage ni = new NativeImage(w, h, false);
			for (int y = 0; y < h; y++) {
				for (int x = 0; x < w; x++) {
					int argb = img.getRGB(x, y);
					int r = (argb >> 16) & 0xFF;
					int g = (argb >> 8) & 0xFF;
					int b = argb & 0xFF;
					ni.setPixelABGR(x, y, (0xFF << 24) | (b << 16) | (g << 8) | r);
				}
			}
			TextureResources res = TextureResources.from2dImage(() -> "stagecraft_led_video", ni);
			Minecraft.getInstance().getTextureManager().registerProvider(VIDEO_TEX_ID, new ExternalTextureProvider(res));
*///?} else {
			if (videoTex == null || videoTexW != w || videoTexH != h) {
				if (videoTex != null) videoTex.close();
//? if >=1.21.5 {
				/*videoTex = new DynamicTexture(() -> "stagecraft_led_video", w, h, false);
*///?} else {
				videoTex = new DynamicTexture(w, h, false);
//?}
				videoTexW = w;
				videoTexH = h;
				Minecraft.getInstance().getTextureManager().register(VIDEO_TEX_ID, videoTex);
			}
			NativeImage ni = videoTex.getPixels();
			if (ni == null) return;
			for (int y = 0; y < h; y++) {
				for (int x = 0; x < w; x++) {
					int argb = img.getRGB(x, y);
					int r = (argb >> 16) & 0xFF;
					int g = (argb >> 8) & 0xFF;
					int b = argb & 0xFF;
//? if >=1.21.2 {
					/*ni.setPixelABGR(x, y, (0xFF << 24) | (b << 16) | (g << 8) | r);
*///?} else {
					ni.setPixelRGBA(x, y, (0xFF << 24) | (b << 16) | (g << 8) | r);
//?}
				}
			}
			videoTex.upload();
//?}
		} catch (Exception ignored) {
		}
	}

	/**
	 * Renders the full stage LED screen (live video or procedural shader) fitted into a 0..1 quad (used by PcMonitorBlock).
	 */
	public static void renderFullStageMirror(
			Matrix4f m,
			FixtureRenderUtils.CompatBufferSource vertexConsumers,
			float x0, float y0, float x1, float y1, float z) {
		DmxUniverse universe = TmrwCraftClientMod.getDmxManager().getUniverse(11);
		int addr = 463;
		float dim = universe.getNormalized(addr);
		float r = universe.getNormalized(addr + 1);
		float g = universe.getNormalized(addr + 2);
		float b = universe.getNormalized(addr + 3);
		int pattern = universe.getChannel(addr + 4);
		float speed = 0.5f + universe.getNormalized(addr + 5) * 3.5f;

		if (dim <= 0.01f || (r <= 0.01f && g <= 0.01f && b <= 0.01f)) {
			VertexConsumer vc = vertexConsumers.getBuffer(FixtureRenderUtils.BEAM_RENDER_LAYER);
			drawQuad(vc, m, x0, y0, x1, y1, z, 0.03f, 0.04f, 0.06f, 0.96f);
			return;
		}

		long nowMs = TmrwCraftClientMod.getDmxManager().getClock().nowMs();
		double t = (nowMs / 1000.0) * speed;
		var dmxMgr = TmrwCraftClientMod.getDmxManager();
		if (dmxMgr.isVideoActive()) {
			ensureVideoTextureUploaded(dmxMgr.getVideoSeq(), dmxMgr.getVideoRgb());
			if (hasVideoTex()) {
				VertexConsumer tvc = vertexConsumers.getBuffer(FixtureRenderUtils.textLayer(VIDEO_TEX_ID));
				int fb = 0x00F000F0;
				int aB = Math.max(10, Math.min(255, Math.round(250 * dim)));
				FixtureRenderUtils.vUv(tvc, m, x0, y0, z, 255, 255, 255, aB, 0f, 1f, fb);
				FixtureRenderUtils.vUv(tvc, m, x0, y1, z, 255, 255, 255, aB, 0f, 0f, fb);
				FixtureRenderUtils.vUv(tvc, m, x1, y1, z, 255, 255, 255, aB, 1f, 0f, fb);
				FixtureRenderUtils.vUv(tvc, m, x1, y0, z, 255, 255, 255, aB, 1f, 1f, fb);
				return;
			}
		}

		if (pattern <= 65 || pattern >= 248) {
			float mod = 1.0f;
			if (pattern > 35 && pattern <= 65) {
				mod = 0.30f + 0.70f * (float) (0.5 + 0.5 * Math.sin(t * 3.2));
			} else if (pattern >= 248) {
				mod = ((t * 7.5) % 1.0) < 0.45 ? 1.0f : 0.0f;
			}
			float alpha = Math.min(0.95f, 0.88f * dim * mod);
			if (alpha > 0.02f) {
				VertexConsumer vc = vertexConsumers.getBuffer(FixtureRenderUtils.BEAM_RENDER_LAYER);
				drawQuad(vc, m, x0, y0, x1, y1, z, r, g, b, alpha);
			}
			return;
		}

		double aspect = (wallMaxX > wallMinX && wallMaxY > wallMinY)
				? (double) (wallMaxX - wallMinX + 1) / Math.max(1.0, (double) (wallMaxY - wallMinY + 1))
				: 3.0;
		ensureProcTextureUpdated(nowMs, pattern, t, aspect, TmrwQualityConfig.get().ledWallQuality);
		if (hasProcTex()) {
			VertexConsumer tvc = vertexConsumers.getBuffer(FixtureRenderUtils.textLayer(PROC_TEX_ID));
			int fb = 0x00F000F0;
			int rB = Math.max(0, Math.min(255, Math.round(r * 255.0f)));
			int gB = Math.max(0, Math.min(255, Math.round(g * 255.0f)));
			int bB = Math.max(0, Math.min(255, Math.round(b * 255.0f)));
			int aB = Math.max(10, Math.min(255, Math.round(Math.min(0.96f, 0.92f * dim) * 255.0f)));
			FixtureRenderUtils.vUv(tvc, m, x0, y0, z, rB, gB, bB, aB, 0f, 1f, fb);
			FixtureRenderUtils.vUv(tvc, m, x0, y1, z, rB, gB, bB, aB, 0f, 0f, fb);
			FixtureRenderUtils.vUv(tvc, m, x1, y1, z, rB, gB, bB, aB, 1f, 0f, fb);
			FixtureRenderUtils.vUv(tvc, m, x1, y0, z, rB, gB, bB, aB, 1f, 1f, fb);
		}
	}

//? if >=1.21.9 {
	/*@Override
	public FixtureRenderUtils.CompatRenderState<LedScreenBlock.LedScreenBlockEntity> createRenderState() {
		return new FixtureRenderUtils.CompatRenderState<>();
	}

	@Override
	public void extractRenderState(LedScreenBlock.LedScreenBlockEntity be, FixtureRenderUtils.CompatRenderState<LedScreenBlock.LedScreenBlockEntity> state, float tickDelta, net.minecraft.world.phys.Vec3 cam, net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay crumbling) {
		state.be = be;
		state.tickDelta = tickDelta;
	}

	@Override
	public void submit(FixtureRenderUtils.CompatRenderState<LedScreenBlock.LedScreenBlockEntity> state, PoseStack matrices, net.minecraft.client.renderer.SubmitNodeCollector collector, net.minecraft.client.renderer.state.CameraRenderState camera) {
		FixtureRenderUtils.submitCompat(state, matrices, collector, this::renderCompat);
	}
*///?} else {
	@Override
	public void render(LedScreenBlock.LedScreenBlockEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
		renderCompat(entity, tickDelta, matrices, vertexConsumers::getBuffer, light, overlay);
	}
//?}

	private void renderCompat(
			LedScreenBlock.LedScreenBlockEntity entity,
			float tickDelta,
			PoseStack matrices,
			FixtureRenderUtils.CompatBufferSource vertexConsumers,
			int light,
			int overlay
	) {
		DmxUniverse universe = TmrwCraftClientMod.getDmxManager().getUniverse(entity.getUniverse());
		int addr = entity.getStartAddress();

		float dim = universe.getNormalized(addr);
		float r = universe.getNormalized(addr + 1);
		float g = universe.getNormalized(addr + 2);
		float b = universe.getNormalized(addr + 3);
		int pattern = universe.getChannel(addr + 4);
		float speed = 0.5f + universe.getNormalized(addr + 5) * 3.5f;

		if (dim <= 0.01f || (r <= 0.01f && g <= 0.01f && b <= 0.01f)) {
			return;
		}

		long nowMs = TmrwCraftClientMod.getDmxManager().getClock().nowMs();
		int bx = entity.getBlockPos().getX();
		int by = entity.getBlockPos().getY();
		boolean isBanner = entity.getBlockState().hasProperty(LedScreenBlock.BANNER) && entity.getBlockState().getValue(LedScreenBlock.BANNER);
		if (isBanner) {
			double t = (nowMs / 1000.0) * speed;
			matrices.pushPose();
			FixtureRenderUtils.applyFacing(matrices, entity.getBlockState());
			VertexConsumer vc = vertexConsumers.getBuffer(FixtureRenderUtils.BEAM_RENDER_LAYER);
			Matrix4f m = matrices.last().pose();
			var dmxMgr = TmrwCraftClientMod.getDmxManager();
			if (dmxMgr.isVideoActive()) {
				ensureVideoTextureUploaded(dmxMgr.getVideoSeq(), dmxMgr.getVideoRgb());
				if (hasVideoTex() && wallMaxX > wallMinX) {
					float u0 = Math.max(0f, Math.min(1f, (float) ((bx - wallMinX) / Math.max(1.0, (double) (wallMaxX - wallMinX + 1)))));
					float u1 = Math.max(0f, Math.min(1f, (float) ((bx + 1 - wallMinX) / Math.max(1.0, (double) (wallMaxX - wallMinX + 1)))));
					float v0 = ((by & 1) == 1) ? 0.65f : 0.82f;
					float v1 = ((by & 1) == 1) ? 0.82f : 1.0f;
					VertexConsumer tvc = vertexConsumers.getBuffer(FixtureRenderUtils.textLayer(VIDEO_TEX_ID));
					int fullBright = 0x00F000F0;
					int alphaByte = Math.max(10, Math.min(255, Math.round(250 * dim)));
					FixtureRenderUtils.vUv(tvc, m, 0.0f, 0.0f, -0.005f, 255, 255, 255, alphaByte, u0, v1, fullBright);
					FixtureRenderUtils.vUv(tvc, m, 0.0f, 1.0f, -0.005f, 255, 255, 255, alphaByte, u0, v0, fullBright);
					FixtureRenderUtils.vUv(tvc, m, 1.0f, 1.0f, -0.005f, 255, 255, 255, alphaByte, u1, v0, fullBright);
					FixtureRenderUtils.vUv(tvc, m, 1.0f, 0.0f, -0.005f, 255, 255, 255, alphaByte, u1, v1, fullBright);
					matrices.popPose();
					return;
				}
			}
			double centerX = (wallMinX != Integer.MAX_VALUE) ? (wallMinX + wallMaxX) * 0.5 : bx;
			double relX = Math.abs(bx - centerX);
			float wave = 0.45f + 0.55f * (float) Math.sin(t * 2.5 - relX * 0.35 + (by & 1) * 0.8);
			float br = Math.min(1f, dim * wave);
			FixtureRenderUtils.v(vc, m, 0.0f, 0.0f, -0.004f, r, g, b, br);
			FixtureRenderUtils.v(vc, m, 0.0f, 1.0f, -0.004f, r, g, b, br);
			FixtureRenderUtils.v(vc, m, 1.0f, 1.0f, -0.004f, r, g, b, br);
			FixtureRenderUtils.v(vc, m, 1.0f, 0.0f, -0.004f, r, g, b, br);
			matrices.popPose();
			return;
		}
		if (wallMinX == Integer.MAX_VALUE || Math.abs(bx - (wallMinX + wallMaxX) * 0.5) > 200) {
			wallMinX = bx;
			wallMaxX = bx;
			wallMinY = by;
			wallMaxY = by;
		} else {
			if (bx < wallMinX) wallMinX = bx;
			if (bx > wallMaxX) wallMaxX = bx;
			if (by < wallMinY) wallMinY = by;
			if (by > wallMaxY) wallMaxY = by;
		}

		double cx = (wallMinX + wallMaxX + 1) * 0.5 * SUB;
		double cy = (wallMinY + wallMaxY + 1) * 0.5 * SUB;
		double halfW = Math.max(8.0, (wallMaxX - wallMinX + 1) * 0.5 * SUB);
		double halfH = Math.max(6.0, (wallMaxY - wallMinY + 1) * 0.5 * SUB);
		double aspect = halfW / halfH;

		double t = (nowMs / 1000.0) * speed;

		matrices.pushPose();
		FixtureRenderUtils.applyFacing(matrices, entity.getBlockState());
		VertexConsumer vc = vertexConsumers.getBuffer(FixtureRenderUtils.BEAM_RENDER_LAYER);
		Matrix4f m = matrices.last().pose();

		// Resolume HD GPU-Textured Video / Photo / GIF Mode (600x200+ JPEG -> single textured quad per block!)
		var dmxMgr = TmrwCraftClientMod.getDmxManager();
		if (dmxMgr.isVideoActive()) {
			ensureVideoTextureUploaded(dmxMgr.getVideoSeq(), dmxMgr.getVideoRgb());
			if (hasVideoTex()) {
				float u0 = (float) ((bx - wallMinX) / Math.max(1.0, (double) (wallMaxX - wallMinX + 1)));
				float u1 = (float) ((bx + 1 - wallMinX) / Math.max(1.0, (double) (wallMaxX - wallMinX + 1)));
				float v0 = (float) ((wallMaxY - by) / Math.max(1.0, (double) (wallMaxY - wallMinY + 1)));
				float v1 = (float) ((wallMaxY - by + 1) / Math.max(1.0, (double) (wallMaxY - wallMinY + 1)));
				VertexConsumer tvc = vertexConsumers.getBuffer(FixtureRenderUtils.textLayer(VIDEO_TEX_ID));
				int fullBright = 0x00F000F0;
				int alphaByte = Math.max(10, Math.min(255, Math.round(250 * dim)));
				FixtureRenderUtils.vUv(tvc, m, 0.0f, 0.0f, -0.005f, 255, 255, 255, alphaByte, u0, v1, fullBright);
				FixtureRenderUtils.vUv(tvc, m, 0.0f, 1.0f, -0.005f, 255, 255, 255, alphaByte, u0, v0, fullBright);
				FixtureRenderUtils.vUv(tvc, m, 1.0f, 1.0f, -0.005f, 255, 255, 255, alphaByte, u1, v0, fullBright);
				FixtureRenderUtils.vUv(tvc, m, 1.0f, 0.0f, -0.005f, 255, 255, 255, alphaByte, u1, v1, fullBright);
				matrices.popPose();
				return;
			}
		}

		// Fast path for Solid / Pulse / Strobe (1 quad per block)
		if (pattern <= 65 || pattern >= 248) {
			float mod = 1.0f;
			if (pattern > 35 && pattern <= 65) {
				mod = 0.30f + 0.70f * (float) (0.5 + 0.5 * Math.sin(t * 3.2));
			} else if (pattern >= 248) {
				mod = ((t * 7.5) % 1.0) < 0.45 ? 1.0f : 0.0f;
			}
			float alpha = Math.min(0.95f, 0.88f * dim * mod);
			if (alpha > 0.02f) {
				drawQuad(vc, m, 0.0f, 0.0f, 1.0f, 1.0f, -0.005f, r, g, b, alpha);
			}
			matrices.popPose();
			return;
		}

		// High-Resolution shared GPU procedural texture (1 single quad per block!)
		ensureProcTextureUpdated(nowMs, pattern, t, aspect, TmrwQualityConfig.get().ledWallQuality);
		if (hasProcTex()) {
			float u0 = (float) ((bx - wallMinX) / Math.max(1.0, (double) (wallMaxX - wallMinX + 1)));
			float u1 = (float) ((bx + 1 - wallMinX) / Math.max(1.0, (double) (wallMaxX - wallMinX + 1)));
			float v0 = (float) ((wallMaxY - by) / Math.max(1.0, (double) (wallMaxY - wallMinY + 1)));
			float v1 = (float) ((wallMaxY - by + 1) / Math.max(1.0, (double) (wallMaxY - wallMinY + 1)));
			VertexConsumer tvc = vertexConsumers.getBuffer(FixtureRenderUtils.textLayer(PROC_TEX_ID));
			int fullBright = 0x00F000F0;
			int rB = Math.max(0, Math.min(255, Math.round(r * 255.0f)));
			int gB = Math.max(0, Math.min(255, Math.round(g * 255.0f)));
			int bB = Math.max(0, Math.min(255, Math.round(b * 255.0f)));
			int aB = Math.max(10, Math.min(255, Math.round(Math.min(0.96f, 0.92f * dim) * 255.0f)));
			FixtureRenderUtils.vUv(tvc, m, 0.0f, 0.0f, -0.005f, rB, gB, bB, aB, u0, v1, fullBright);
			FixtureRenderUtils.vUv(tvc, m, 0.0f, 1.0f, -0.005f, rB, gB, bB, aB, u0, v0, fullBright);
			FixtureRenderUtils.vUv(tvc, m, 1.0f, 1.0f, -0.005f, rB, gB, bB, aB, u1, v0, fullBright);
			FixtureRenderUtils.vUv(tvc, m, 1.0f, 0.0f, -0.005f, rB, gB, bB, aB, u1, v1, fullBright);
		}

		matrices.popPose();
	}

	private static float smoothstep(double edge0, double edge1, double x) {
		double t = Math.max(0.0, Math.min(1.0, (x - edge0) / (edge1 - edge0)));
		return (float) (t * t * (3.0 - 2.0 * t));
	}

	private static float evalPattern(int pattern, double nx, double ny, double aspect, int gx, int gy, double t) {
		int pIdx = Math.max(0, pattern - 66);
		int baseEffect = pIdx % 26;
		int variant = (pIdx / 26) % 7;

		// Single unified full-wall geometric transforms (never split or duplicate into 2x2 / 3x panels)
		double tx = nx;
		double ty = ny;
		double tt = t;
		boolean invert = false;
		switch (variant) {
			case 3 -> {
				double ang = t * 0.35;
				double c = Math.cos(ang), s = Math.sin(ang);
				tx = nx * c - ny * s;
				ty = nx * s + ny * c;
			}
			case 5 -> invert = true;
			case 6 -> {
				double sc = 0.82 + 0.22 * Math.sin(t * 2.0);
				tx = nx * sc;
				ty = ny * sc;
			}
			default -> {}
		}

		float val = evalBaseEffect(baseEffect, tx, ty, aspect, gx, gy, tt);
		return invert ? Math.max(0.05f, 1.0f - val * 0.92f) : val;
	}

	private static float evalBaseEffect(int effectId, double nx, double ny, double aspect, int gx, int gy, double t) {
		double ax = nx * aspect;
		return switch (effectId) {
			case 0 -> { // HD Equalizer Bars
				double barH = -0.82 + 1.65 * Math.pow(Math.abs(Math.sin(t * 4.8 + nx * 6.5)), 1.25);
				yield ny <= barH ? (ny > barH - 0.10 ? 1.0f : 0.78f) : 0.05f;
			}
			case 1 -> { // Tomorrowland Butterfly Wings
				double wx = Math.abs(nx);
				double wing = Math.sin(wx * Math.PI * 1.4 + t * 2.4) * 0.68;
				double dist = Math.abs(ny - wing * (0.3 + 0.7 * wx));
				yield 0.05f + 0.95f * (1.0f - smoothstep(0.08, 0.34, dist));
			}
			case 2 -> { // Cross & Expanding Diamonds
				boolean isCross = Math.abs(ax) <= 0.13 || Math.abs(ny) <= 0.13;
				double manhattan = (Math.abs(ax) + Math.abs(ny)) * 2.6;
				double pulse = 0.5 + 0.5 * Math.sin(t * 5.8 - manhattan * 2.2);
				yield isCross ? (float) (0.58 + 0.42 * pulse) : (0.06f + 0.86f * smoothstep(0.55, 0.90, pulse));
			}
			case 3 -> { // Kaleidoscope Mandala Starburst
				double ang = Math.atan2(ny, ax);
				double r = Math.sqrt(ax * ax + ny * ny);
				double k = Math.sin(ang * 8.0 + t * 2.8) * Math.cos(r * 5.5 - t * 4.2);
				yield 0.05f + 0.95f * smoothstep(-0.15, 0.45, k);
			}
			case 4 -> { // Radial Warp Tunnel
				double dist = Math.sqrt(ax * ax + ny * ny);
				double ring = 0.5 + 0.5 * Math.sin(t * 6.5 - dist * 8.0);
				yield 0.07f + 0.93f * smoothstep(0.45, 0.85, ring);
			}
			case 5 -> { // Synthwave Sun & Perspective Grid
				if (ny >= -0.05) {
					double sunDist = Math.sqrt(ax * ax + (ny - 0.10) * (ny - 0.10));
					float sun = 1.0f - smoothstep(0.66, 0.75, sunDist);
					if (sun > 0.02f) {
						yield (ny < 0.35 && (Math.floorMod(gy, 6) == 0)) ? 0.10f : sun;
					}
					yield 0.04f;
				}
				double persp = 1.0 / (0.12 - ny);
				boolean gridX = Math.abs((nx * persp * 1.4) % 1.0) < 0.13;
				boolean gridY = (((persp * 0.45) + t * 1.6) % 1.0) < 0.20;
				yield (gridX || gridY) ? 0.95f : 0.06f;
			}
			case 6 -> { // Twin DNA Helix
				double w1 = Math.sin(nx * 5.5 + t * 3.5) * 0.65;
				double w2 = Math.sin(nx * 5.5 + t * 3.5 + Math.PI) * 0.65;
				float ribbon = Math.max(1.0f - smoothstep(0.06, 0.18, Math.abs(ny - w1)), 1.0f - smoothstep(0.06, 0.18, Math.abs(ny - w2)));
				if (ribbon > 0.1f) yield ribbon;
				if (Math.floorMod(gx, 10) == 0 && ny >= Math.min(w1, w2) && ny <= Math.max(w1, w2)) yield 0.55f;
				yield 0.05f;
			}
			case 7 -> { // Digital Matrix Rain
				double normY = (ny + 1.0) * 0.5;
				double spd = 0.35 + (Math.floorMod(gx * 7, 11)) * 0.06;
				double head = 1.0 - ((t * spd + (Math.floorMod(gx * 13, 37) / 37.0)) % 1.0);
				double diff = normY - head;
				if (diff >= 0 && diff < 0.05) yield 1.0f;
				if (diff >= 0.05 && diff < 0.36) yield (float) Math.max(0.06, 0.85 - diff * 2.3);
				yield 0.03f;
			}
			case 8 -> { // Hex Shockwave Rings
				double hex = Math.max(Math.abs(ny), Math.abs(ax) * 0.866 + Math.abs(ny) * 0.5);
				double wave = 0.5 + 0.5 * Math.sin(t * 7.5 - hex * 7.0);
				yield 0.04f + 0.96f * smoothstep(0.55, 0.88, wave);
			}
			case 9 -> { // Blooming Lotus
				double ang = Math.atan2(ny, ax);
				double r = Math.sqrt(ax * ax + ny * ny);
				double petals = 0.45 + 0.40 * Math.cos(ang * 8.0 + t * 0.8) + 0.15 * Math.sin(t * 2.2);
				float core = 1.0f - smoothstep(0.18, 0.28, r);
				yield Math.max(core, 0.04f + 0.96f * (1.0f - smoothstep(0.04, 0.16, Math.abs(r - petals))));
			}
			case 10 -> { // Aurora Borealis Ribbons
				double y1 = 0.35 * Math.sin(nx * 3.2 + t * 1.4) + 0.18 * Math.cos(nx * 7.0 - t * 2.1);
				double y2 = -0.25 * Math.sin(nx * 4.0 - t * 1.7) + 0.15 * Math.sin(nx * 6.5 + t * 1.2);
				yield Math.max(0.05f, Math.max(1.0f - smoothstep(0.05, 0.32, Math.abs(ny - y1)), (1.0f - smoothstep(0.05, 0.32, Math.abs(ny - y2))) * 0.85f));
			}
			case 11 -> { // Galaxy Vortex Spiral
				double ang = Math.atan2(ny, ax);
				double r = Math.sqrt(ax * ax + ny * ny);
				double sp = Math.sin(ang * 4.0 + r * 6.5 - t * 5.0);
				yield 0.04f + 0.96f * smoothstep(0.25, 0.80, sp) * (1.0f - smoothstep(1.2, 2.2, r));
			}
			case 12 -> { // Neon Seismic Waveform
				double wave = 0.55 * Math.sin(nx * 10.0 - t * 6.0) * Math.exp(-nx * nx * 1.4);
				yield 0.04f + 0.96f * (1.0f - smoothstep(0.03, 0.14, Math.abs(ny - wave)));
			}
			case 13 -> { // Laser Fan Sweep
				double a1 = Math.atan2(ny + 1.0, ax + 1.2);
				double a2 = Math.atan2(ny + 1.0, ax - 1.2);
				double b1 = Math.abs(Math.sin(a1 * 9.0 + t * 3.2));
				double b2 = Math.abs(Math.sin(a2 * 9.0 - t * 3.2));
				yield 0.04f + 0.96f * smoothstep(0.86, 0.98, Math.max(b1, b2));
			}
			case 14 -> { // Psychedelic Plasma Interference
				double p = Math.sin(ax * 3.1 + t * 2.1) + Math.sin(ny * 3.7 - t * 1.9)
						+ Math.sin((ax + ny) * 2.5 + t * 1.4) + Math.sin(Math.sqrt(ax * ax + ny * ny) * 4.0 - t * 3.0);
				yield 0.06f + 0.94f * smoothstep(-0.5, 2.2, p);
			}
			case 15 -> { // Supernova Starburst
				double ang = Math.atan2(ny, ax);
				double r = Math.sqrt(ax * ax + ny * ny);
				double rays = 0.5 + 0.5 * Math.cos(ang * 12.0 - t * 3.5);
				float center = 1.0f - smoothstep(0.15, 0.55, r);
				yield Math.max(center, (float) (0.04 + 0.90 * Math.pow(rays, 3.0) * (1.0 - smoothstep(0.4, 2.4, r))));
			}
			case 16 -> { // Cyber Checkerboard Warp
				double u = ax / (1.35 - Math.abs(ny) * 0.55) + Math.sin(t * 1.8) * 0.6;
				double v = ny * 2.2 + t * 1.5;
				boolean chk = (Math.floorMod((int) Math.floor(u * 3.0), 2) ^ Math.floorMod((int) Math.floor(v * 3.0), 2)) == 0;
				yield chk ? 0.92f : 0.06f;
			}
			case 17 -> { // Electric Lightning Arcs
				double yArc1 = 0.42 * Math.sin(nx * 7.0 + t * 11.0) + 0.16 * Math.sin(nx * 23.0 - t * 17.0);
				double yArc2 = -0.38 * Math.cos(nx * 6.0 - t * 9.0) + 0.14 * Math.cos(nx * 19.0 + t * 15.0);
				yield Math.max(0.04f, Math.max(1.0f - smoothstep(0.02, 0.11, Math.abs(ny - yArc1)), 1.0f - smoothstep(0.02, 0.11, Math.abs(ny - yArc2))));
			}
			case 18 -> { // Concentric Hearts Pulse
				double hx = ax * 0.85;
				double hy = ny * 0.95 + 0.18;
				double q = hx * hx + Math.pow(hy - Math.sqrt(Math.abs(hx)) * 0.65, 2.0);
				double ring = 0.5 + 0.5 * Math.sin(t * 5.0 - Math.sqrt(q) * 10.0);
				yield 0.05f + 0.95f * smoothstep(0.55, 0.90, ring);
			}
			case 19 -> { // Atomic Orbiting Rings
				double r1 = Math.abs(Math.sqrt(ax * ax * 0.35 + ny * ny * 1.6) - 0.72);
				double ang = 0.95;
				double rx = ax * Math.cos(ang) - ny * Math.sin(ang);
				double ry = ax * Math.sin(ang) + ny * Math.cos(ang);
				double r2 = Math.abs(Math.sqrt(rx * rx * 0.35 + ry * ry * 1.6) - 0.72);
				float glow = Math.max(1.0f - smoothstep(0.04, 0.15, r1), 1.0f - smoothstep(0.04, 0.15, r2));
				yield Math.max(0.05f, glow);
			}
			case 20 -> { // Vertical Strobe Pillars
				double col = 0.5 + 0.5 * Math.sin(nx * 11.0 - t * 5.5);
				double env = 0.5 + 0.5 * Math.cos(ny * 1.5 + t * 2.0);
				yield 0.04f + 0.96f * smoothstep(0.65, 0.96, col * env);
			}
			case 21 -> { // Symmetrical Audio Spectrum Mirror
				double h = 0.12 + 0.82 * Math.pow(Math.abs(Math.sin(nx * 8.0 + t * 4.5) * Math.cos(nx * 3.0 - t * 2.2)), 1.1);
				yield Math.abs(ny) <= h ? (Math.abs(ny) > h - 0.09 ? 1.0f : 0.78f) : 0.04f;
			}
			case 22 -> { // Liquid Lava Metaballs
				double d1 = Math.sqrt(Math.pow(ax - 0.8 * Math.sin(t * 1.1), 2) + Math.pow(ny - 0.4 * Math.cos(t * 1.4), 2));
				double d2 = Math.sqrt(Math.pow(ax + 0.9 * Math.cos(t * 0.9), 2) + Math.pow(ny + 0.45 * Math.sin(t * 1.3), 2));
				double d3 = Math.sqrt(Math.pow(ax - 0.4 * Math.cos(t * 1.7), 2) + Math.pow(ny + 0.3 * Math.cos(t * 0.8), 2));
				double field = 0.28 / (d1 + 0.08) + 0.28 / (d2 + 0.08) + 0.24 / (d3 + 0.08);
				yield 0.04f + 0.96f * smoothstep(0.85, 1.35, field);
			}
			case 23 -> { // Radar Sonar Sweep
				double ang = Math.atan2(ny, ax);
				double r = Math.sqrt(ax * ax + ny * ny);
				double diff = ((ang - t * 2.8) % (Math.PI * 2.0) + Math.PI * 2.0) % (Math.PI * 2.0);
				float sweep = diff < 0.75 ? (float) (1.0 - diff / 0.75) : 0.0f;
				float rings = 1.0f - smoothstep(0.02, 0.07, Math.abs((r * 3.0) % 1.0 - 0.5));
				yield Math.max(0.04f, Math.max(sweep * 0.9f, rings * 0.45f));
			}
			case 24 -> { // Sacred Diamond Lattice
				double d = Math.abs(Math.sin((ax + ny) * 4.5 + t * 2.4)) * Math.abs(Math.sin((ax - ny) * 4.5 - t * 2.4));
				yield 0.04f + 0.96f * smoothstep(0.35, 0.78, d);
			}
			default -> { // Fireworks Particle Burst
				double ang = Math.atan2(ny, ax);
				double r = Math.sqrt(ax * ax + ny * ny);
				double burst = Math.sin(r * 14.0 - t * 6.5) * Math.cos(ang * 16.0);
				yield 0.04f + 0.96f * smoothstep(0.35, 0.85, burst) * (1.0f - smoothstep(0.8, 2.2, r));
			}
		};
	}

	private static void drawQuad(
			VertexConsumer vc, Matrix4f m,
			float x0, float y0, float x1, float y1, float z,
			float r, float g, float b, float alpha
	) {
		FixtureRenderUtils.v(vc, m, x0, y0, z, r, g, b, alpha);
		FixtureRenderUtils.v(vc, m, x0, y1, z, r, g, b, alpha);
		FixtureRenderUtils.v(vc, m, x1, y1, z, r, g, b, alpha);
		FixtureRenderUtils.v(vc, m, x1, y0, z, r, g, b, alpha);
	}

	@Override
	public int getViewDistance() {
		return TmrwQualityConfig.get().renderDistance;
	}
}
