package com.tmrwcraft.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;

/**
 * DMX-controlled Moving Head stage fixture.
 */
public class MovingHeadBlock extends AbstractFixtureBlock {
	public static final MapCodec<MovingHeadBlock> CODEC = createCodec(MovingHeadBlock::new);

	public MovingHeadBlock(Settings settings) {
		super(settings);
	}

	@Override
	protected MapCodec<? extends BlockWithEntity> getCodec() {
		return CODEC;
	}

	@Override
	public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
		return new MovingHeadBlockEntity(pos, state);
	}
}
