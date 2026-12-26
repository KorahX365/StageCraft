package com.tmrwcraft.block;

import com.tmrwcraft.registry.TmrwBlocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;

/**
 * Moving Head fixture (7ch): Pan, Tilt, Dimmer, R, G, B, Strobe.
 */
public class MovingHeadBlockEntity extends DmxFixtureBlockEntity {
	public MovingHeadBlockEntity(BlockPos pos, BlockState state) {
		super(TmrwBlocks.MOVING_HEAD_BLOCK_ENTITY, pos, state);
	}

	@Override
	public int getChannelCount() {
		return 7;
	}

	@Override
	public String getFixtureLabel() {
		return "Moving Head (7ch)";
	}

	@Override
	public String getChannelLayoutHint() {
		return "Ch1:Pan  Ch2:Tilt  Ch3:Dim  Ch4-6:RGB  Ch7:Strobe";
	}
}
