package com.tmrwcraft.block;

import com.mojang.serialization.MapCodec;
import com.tmrwcraft.registry.TmrwBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;

/**
 * DMX-controlled LED Wash Bar (5ch): Dimmer, R, G, B, Strobe.
 */
public class LedBarBlock extends AbstractFixtureBlock {
	public static final MapCodec<LedBarBlock> CODEC = createCodec(LedBarBlock::new);

	public LedBarBlock(Settings settings) {
		super(settings);
	}

	@Override
	protected MapCodec<? extends BlockWithEntity> getCodec() {
		return CODEC;
	}

	@Override
	public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
		return new LedBarBlockEntity(pos, state);
	}

	public static class LedBarBlockEntity extends DmxFixtureBlockEntity {
		public LedBarBlockEntity(BlockPos pos, BlockState state) {
			super(TmrwBlocks.LED_BAR_BLOCK_ENTITY, pos, state);
		}

		@Override
		public int getChannelCount() {
			return 5;
		}

		@Override
		public String getFixtureLabel() {
			return "LED Wash Bar (5ch)";
		}

		@Override
		public String getChannelLayoutHint() {
			return "Ch1:Dimmer  Ch2-4:RGB  Ch5:Strobe";
		}
	}
}
