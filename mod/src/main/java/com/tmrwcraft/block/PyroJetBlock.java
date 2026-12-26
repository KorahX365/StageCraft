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
 * DMX-controlled Pyro / Sparkular / CO2 Jet (2ch): Ch1 Mode (0=Off, 21-100=Flame, 101-180=Sparkular, 181-255=CO2), Ch2 Intensity.
 */
public class PyroJetBlock extends AbstractFixtureBlock {
//? if >=1.20.5 && <26.3 {
	public static final MapCodec<PyroJetBlock> CODEC = simpleCodec(PyroJetBlock::new);
//?}

	public PyroJetBlock(Properties properties) {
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
