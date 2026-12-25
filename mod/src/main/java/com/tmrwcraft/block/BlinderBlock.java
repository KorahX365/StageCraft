package com.tmrwcraft.block;

import com.mojang.serialization.MapCodec;
import com.tmrwcraft.registry.TmrwBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;

/**
 * DMX-controlled Stage Blinder (5ch): Dimmer, R, G, B, Strobe.
 */
public class BlinderBlock extends AbstractFixtureBlock {
	public static final MapCodec<BlinderBlock> CODEC = createCodec(BlinderBlock::new);

	public BlinderBlock(Settings settings) {
		super(settings);
	}

	@Override
	protected MapCodec<? extends BlockWithEntity> getCodec() {
		return CODEC;
	}

	@Override
	public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
		return new BlinderBlockEntity(pos, state);
	}

	public static class BlinderBlockEntity extends DmxFixtureBlockEntity {
		public BlinderBlockEntity(BlockPos pos, BlockState state) {
			super(TmrwBlocks.BLINDER_BLOCK_ENTITY, pos, state);
		}

		@Override
		public int getChannelCount() {
			return 5;
		}

		@Override
		public String getFixtureLabel() {
			return "Audience Blinder (5ch)";
		}

		@Override
		public String getChannelLayoutHint() {
			return "Ch1:Dimmer  Ch2-4:RGB  Ch5:Strobe";
		}
	}
}
