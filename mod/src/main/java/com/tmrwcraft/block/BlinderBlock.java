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
 * DMX-controlled Stage Blinder (5ch): Dimmer, R, G, B, Strobe.
 */
public class BlinderBlock extends AbstractFixtureBlock {
//? if >=1.20.5 && <26.3 {
	public static final MapCodec<BlinderBlock> CODEC = simpleCodec(BlinderBlock::new);
//?}

	public BlinderBlock(Properties properties) {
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
