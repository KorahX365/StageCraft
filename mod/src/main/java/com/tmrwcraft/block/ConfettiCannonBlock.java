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
 * DMX-controlled Confetti Cannon (2ch): Ch1 Trigger (>127 fires), Ch2 Color Palette.
 */
public class ConfettiCannonBlock extends AbstractFixtureBlock {
//? if >=1.20.5 && <26.3 {
	public static final MapCodec<ConfettiCannonBlock> CODEC = simpleCodec(ConfettiCannonBlock::new);
//?}

	public ConfettiCannonBlock(Properties properties) {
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
