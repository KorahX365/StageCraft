package com.tmrwcraft.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;

/**
 * Generic DMX fixture block backed by {@link FestivalFixtureType}.
 */
public class FestivalFixtureBlock extends AbstractFixtureBlock {
	public static final MapCodec<FestivalFixtureBlock> CODEC = createCodec(
			s -> new FestivalFixtureBlock(s, FestivalFixtureType.STROBE_BAR)
	);
	private final FestivalFixtureType fixtureType;

	public FestivalFixtureBlock(Settings settings, FestivalFixtureType fixtureType) {
		super(settings);
		this.fixtureType = fixtureType;
	}

	@Override
	protected MapCodec<? extends BlockWithEntity> getCodec() {
		return CODEC;
	}

	public FestivalFixtureType getFixtureType() {
		return fixtureType;
	}

	@Override
	public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
		return new FestivalFixtureBlockEntity(pos, state);
	}
}
