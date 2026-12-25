package com.tmrwcraft.block;

import com.mojang.serialization.MapCodec;
import com.tmrwcraft.registry.TmrwBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;

/**
 * DMX-controlled Pyro / Sparkular / CO2 Jet (2ch): Ch1 Mode (0=Off, 21-100=Flame, 101-180=Sparkular, 181-255=CO2), Ch2 Intensity.
 */
public class PyroJetBlock extends AbstractFixtureBlock {
	public static final MapCodec<PyroJetBlock> CODEC = createCodec(PyroJetBlock::new);

	public PyroJetBlock(Settings settings) {
		super(settings);
	}

	@Override
	protected MapCodec<? extends BlockWithEntity> getCodec() {
		return CODEC;
	}

	@Override
	public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
		return new PyroJetBlockEntity(pos, state);
	}

	public static class PyroJetBlockEntity extends DmxFixtureBlockEntity {
		public PyroJetBlockEntity(BlockPos pos, BlockState state) {
			super(TmrwBlocks.PYRO_JET_BLOCK_ENTITY, pos, state);
		}

		@Override
		public int getChannelCount() {
			return 2;
		}

		@Override
		public String getFixtureLabel() {
			return "Pyro / Cryo Jet (2ch)";
		}

		@Override
		public String getChannelLayoutHint() {
			return "Ch1:Mode(0=Off, 50=Flame, 140=Spark, 220=CO2)  Ch2:Height";
		}
	}
}
