package com.tmrwcraft.block;

//? if >=1.20.5 && <26.3 {
import com.mojang.serialization.MapCodec;
//?}
import com.tmrwcraft.registry.TmrwBlocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.core.BlockPos;

/**
 * DMX-controlled LED Video/Visual Wall panel (6ch):
 * Ch1:Dimmer, Ch2:R, Ch3:G, Ch4:B, Ch5:Pattern(Solid/Pulse/EQ/Wave/Strobe), Ch6:Speed.
 */
public class LedScreenBlock extends AbstractFixtureBlock {
	public static final BooleanProperty BANNER = BooleanProperty.create("banner");
//? if >=1.20.5 && <26.3 {
	public static final MapCodec<LedScreenBlock> CODEC = simpleCodec(LedScreenBlock::new);
//?}

	public LedScreenBlock(Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState().setValue(BANNER, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(BANNER);
	}

//? if >=1.20.5 && <26.3 {
	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}
//?}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new LedScreenBlockEntity(pos, state);
	}

	public static class LedScreenBlockEntity extends DmxFixtureBlockEntity {
		public LedScreenBlockEntity(BlockPos pos, BlockState state) {
			super(TmrwBlocks.LED_SCREEN_BLOCK_ENTITY, pos, state);
		}

		@Override
		public int getChannelCount() {
			return 6;
		}

		@Override
		public String getFixtureLabel() {
			return "LED Video Panel (6ch)";
		}

		@Override
		public String getChannelLayoutHint() {
			return "Ch1:Dim  Ch2-4:RGB  Ch5:Pattern(0-50 Solid, 51-110 Pulse, 111-170 EQ, 171-220 Wave, 221+ Strobe)  Ch6:Speed";
		}
	}
}
