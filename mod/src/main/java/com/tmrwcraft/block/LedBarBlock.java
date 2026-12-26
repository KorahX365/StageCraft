package com.tmrwcraft.block;

//? if >=1.20.5 && <26.3 {
import com.mojang.serialization.MapCodec;
//?}
import com.tmrwcraft.registry.TmrwBlocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;

/**
 * DMX-controlled LED Wash Bar (5ch): Dimmer, R, G, B, Strobe.
 */
public class LedBarBlock extends AbstractFixtureBlock {
//? if >=1.20.5 && <26.3 {
	public static final MapCodec<LedBarBlock> CODEC = simpleCodec(LedBarBlock::new);
//?}

	public LedBarBlock(Properties properties) {
		super(properties);
	}

//? if >=1.20.5 && <26.3 {
	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}
//?}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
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
