package com.tmrwcraft.block;

import com.mojang.serialization.MapCodec;
import com.tmrwcraft.registry.TmrwBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;

/**
 * DMX-controlled LED Video/Visual Wall panel (6ch):
 * Ch1:Dimmer, Ch2:R, Ch3:G, Ch4:B, Ch5:Pattern(Solid/Pulse/EQ/Wave/Strobe), Ch6:Speed.
 */
public class LedScreenBlock extends AbstractFixtureBlock {
	public static final BooleanProperty BANNER = BooleanProperty.of("banner");
	public static final MapCodec<LedScreenBlock> CODEC = createCodec(LedScreenBlock::new);

	public LedScreenBlock(Settings settings) {
		super(settings);
		setDefaultState(getDefaultState().with(BANNER, false));
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
		super.appendProperties(builder);
		builder.add(BANNER);
	}

	@Override
	protected MapCodec<? extends BlockWithEntity> getCodec() {
		return CODEC;
	}

	@Override
	public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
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
