package com.tmrwcraft.client.render;

import com.tmrwcraft.TmrwCraftClientMod;
import com.tmrwcraft.block.MovingHeadBlockEntity;
import com.tmrwcraft.client.TmrwQualityConfig;
import com.tmrwcraft.dmx.DmxUniverse;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

/**
 * Renders the Moving Head yoke, tilting head, glowing lens, realistic dual-layer beam,
 * and raycasted colored light spot projected onto the floor/surfaces.
 */
public class MovingHeadBlockEntityRenderer implements BlockEntityRenderer<MovingHeadBlockEntity> {
	private static final Identifier HOUSING_TEXTURE = Identifier.ofVanilla("textures/block/gray_concrete.png");
	private static final float MAX_BEAM_LENGTH = 34.0f;

	public MovingHeadBlockEntityRenderer(BlockEntityRendererFactory.Context ctx) {
	}

	@Override
	public void render(
			MovingHeadBlockEntity entity,
			float tickDelta,
			MatrixStack matrices,
			VertexConsumerProvider vertexConsumers,
			int light,
			int overlay
	) {
		DmxUniverse universe = TmrwCraftClientMod.getDmxManager().getUniverse(entity.getUniverse());
		int addr = entity.getStartAddress();

		float targetPan = (universe.getNormalized(addr) - 0.5f) * 540.0f;
		float targetTilt = (universe.getNormalized(addr + 1) - 0.5f) * 360.0f;
		float targetDim = universe.getNormalized(addr + 2);
		float targetR = universe.getNormalized(addr + 3);
		float targetG = universe.getNormalized(addr + 4);
		float targetB = universe.getNormalized(addr + 5);
		int strobeRaw = universe.getChannel(addr + 6);

		FixtureRenderUtils.SmoothState st = FixtureRenderUtils.smooth(
				entity.getPos(), targetPan, targetTilt, 0.0f, targetDim, targetR, targetG, targetB
		);

		float strobeMult = 1.0f;
		if (strobeRaw > 10) {
			double hz = 2.0 + ((strobeRaw - 10) / 245.0) * 18.0;
			double phase = (TmrwCraftClientMod.getDmxManager().getClock().nowMs() / 1000.0) * hz;
			strobeMult = (phase % 1.0) < 0.45 ? 1.0f : 0.0f;
		}
		float intensity = st.dimmer * strobeMult;
		boolean beamOn = intensity > 0.01f && (st.r > 0.01f || st.g > 0.01f || st.b > 0.01f);

		// Compute world-space ray from head center for floor light projection & beam clipping
		TmrwQualityConfig q = TmrwQualityConfig.get();
		var player = net.minecraft.client.MinecraftClient.getInstance().player;
		double distSq = player != null ? player.squaredDistanceTo(entity.getPos().getX() + 0.5, entity.getPos().getY() + 0.5, entity.getPos().getZ() + 0.5) : 0.0;
		if (distSq > (double) q.renderDistance * q.renderDistance) {
			return;
		}
		boolean drawBeam = beamOn && (q.beamRenderPercent >= 100
				|| Math.floorMod(entity.getPos().getX() * 7 + entity.getPos().getZ() * 13 + entity.getPos().getY() * 3, 100) < q.beamRenderPercent);
		Vec3d dir = FixtureRenderUtils.directionFromPanTilt(st.panDeg, st.tiltDeg);
		Vec3d headOrigin = Vec3d.of(entity.getPos()).add(0.5, 0.4875, 0.5).add(dir.multiply(0.15));
		BlockHitResult hit = (drawBeam && q.raycastsEnabled && distSq < 12100.0)
				? FixtureRenderUtils.raycastSurface(entity.getWorld(), entity.getPos(), headOrigin, dir, MAX_BEAM_LENGTH)
				: null;
		float beamLen = hit != null
				? Math.max(0.5f, (float) hit.getPos().distanceTo(headOrigin))
				: (q.raycastsEnabled ? MAX_BEAM_LENGTH : 22.0f);
		float endRadius = 0.14f + beamLen * 0.045f;

		matrices.push();
		matrices.translate(0.5, 0.1875, 0.5);
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(st.panDeg));

		VertexConsumer housing = vertexConsumers.getBuffer(RenderLayer.getEntitySolid(HOUSING_TEXTURE));
		if (distSq < 2500.0) {
			FixtureRenderUtils.drawBox(matrices, housing, -0.24f, 0.0f, -0.06f, -0.16f, 0.34f, 0.06f, light);
			FixtureRenderUtils.drawBox(matrices, housing, 0.16f, 0.0f, -0.06f, 0.24f, 0.34f, 0.06f, light);
		}

		matrices.translate(0.0, 0.30, 0.0);
		matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(st.tiltDeg));
		if (distSq < 6400.0) {
			FixtureRenderUtils.drawBox(matrices, housing, -0.14f, -0.14f, -0.18f, 0.14f, 0.14f, 0.18f, light);
		}

		if (drawBeam) {
			matrices.translate(0.0, 0.14, 0.0);
			FixtureRenderUtils.renderBeamCone(
					matrices, vertexConsumers,
					st.r, st.g, st.b, intensity,
					beamLen, 0.12f, endRadius, 8, distSq < 3600.0
			);
		}
		matrices.pop();

		if (drawBeam && q.floorFootprints && hit != null) {
			FixtureRenderUtils.renderProjectedBeamFootprint(
					matrices, vertexConsumers, entity.getPos(), hit, dir,
					st.r, st.g, st.b, intensity, Math.min(4.2f, endRadius * 1.25f)
			);
		}
	}

	@Override
	public boolean rendersOutsideBoundingBox(MovingHeadBlockEntity blockEntity) {
		return true;
	}

	@Override
	public int getRenderDistance() {
		return TmrwQualityConfig.get().renderDistance;
	}
}
