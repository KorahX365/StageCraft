package com.tmrwcraft.block;

import com.mojang.serialization.MapCodec;
import com.tmrwcraft.registry.TmrwBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;

/**
 * DMX-controlled Laser Projector (8ch): Pan, Tilt, FanSpread, Pattern, Dimmer, R, G, B.
 */
public class LaserProjectorBlock extends AbstractFixtureBlock {
	public static final MapCodec<LaserProjectorBlock> CODEC = createCodec(LaserProjectorBlock::new);

	public LaserProjectorBlock(Settings settings) {
		super(settings);
	}

	@Override
	protected MapCodec<? extends BlockWithEntity> getCodec() {
		return CODEC;
	}

	@Override
	public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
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
