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
 * DMX-controlled Laser Projector (8ch): Pan, Tilt, FanSpread, Pattern, Dimmer, R, G, B.
 */
public class LaserProjectorBlock extends AbstractFixtureBlock {
//? if >=1.20.5 && <26.3 {
	public static final MapCodec<LaserProjectorBlock> CODEC = simpleCodec(LaserProjectorBlock::new);
//?}

	public LaserProjectorBlock(Properties properties) {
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
		return new LaserProjectorBlockEntity(pos, state);
	}

	public static class LaserProjectorBlockEntity extends DmxFixtureBlockEntity {
		public LaserProjectorBlockEntity(BlockPos pos, BlockState state) {
			super(TmrwBlocks.LASER_PROJECTOR_BLOCK_ENTITY, pos, state);
		}

		@Override
		public int getChannelCount() {
			return 8;
		}

		@Override
		public String getFixtureLabel() {
			return "Laser Projector (8ch)";
		}

		@Override
		public String getChannelLayoutHint() {
			return "Ch1:Pan  Ch2:Tilt  Ch3:Spread  Ch4:Beams  Ch5:Dim  Ch6-8:RGB";
		}
	}
}
