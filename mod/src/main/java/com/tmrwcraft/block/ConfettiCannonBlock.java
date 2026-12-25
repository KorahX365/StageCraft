package com.tmrwcraft.block;

import com.mojang.serialization.MapCodec;
import com.tmrwcraft.registry.TmrwBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;

/**
 * DMX-controlled Confetti Cannon (2ch): Ch1 Trigger (>127 fires), Ch2 Color Palette.
 */
public class ConfettiCannonBlock extends AbstractFixtureBlock {
	public static final MapCodec<ConfettiCannonBlock> CODEC = createCodec(ConfettiCannonBlock::new);

	public ConfettiCannonBlock(Settings settings) {
		super(settings);
	}

	@Override
	protected MapCodec<? extends BlockWithEntity> getCodec() {
		return CODEC;
	}

	@Override
	public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
		return new ConfettiCannonBlockEntity(pos, state);
	}

	public static class ConfettiCannonBlockEntity extends DmxFixtureBlockEntity {
		public ConfettiCannonBlockEntity(BlockPos pos, BlockState state) {
			super(TmrwBlocks.CONFETTI_CANNON_BLOCK_ENTITY, pos, state);
		}

		@Override
		public int getChannelCount() {
			return 2;
		}

		@Override
		public String getFixtureLabel() {
			return "Confetti Cannon (2ch)";
		}

		@Override
		public String getChannelLayoutHint() {
			return "Ch1:Trigger(>127 Fire)  Ch2:Color/Spread";
		}
	}
}
