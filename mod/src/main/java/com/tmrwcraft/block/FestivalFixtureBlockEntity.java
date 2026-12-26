package com.tmrwcraft.block;

import com.tmrwcraft.registry.TmrwBlocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;

/**
 * BlockEntity for all 20 {@link FestivalFixtureBlock} types (6 DMX channels each).
 */
public class FestivalFixtureBlockEntity extends DmxFixtureBlockEntity {
	public FestivalFixtureBlockEntity(BlockPos pos, BlockState state) {
		super(TmrwBlocks.FESTIVAL_FIXTURE_BLOCK_ENTITY, pos, state);
	}

	@Override
	public int getChannelCount() {
		return 6;
	}

	@Override
	public String getFixtureLabel() {
		return getFixtureType().getId();
	}

	@Override
	public String getChannelLayoutHint() {
		return "Ch1:Dim, Ch2:R, Ch3:G, Ch4:B, Ch5:FX/Rate, Ch6:Angle/Mode";
	}

	public FestivalFixtureType getFixtureType() {
		if (getBlockState().getBlock() instanceof FestivalFixtureBlock fb) {
			return fb.getFixtureType();
		}
		return FestivalFixtureType.STROBE_BAR;
	}
}
