package com.tmrwcraft.block;

//? if >=1.20.5 && <26.3 {
import com.mojang.serialization.MapCodec;
//?}
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;

/**
 * Generic DMX fixture block backed by {@link FestivalFixtureType}.
 */
public class FestivalFixtureBlock extends AbstractFixtureBlock {
//? if >=1.20.5 && <26.3 {
	public static final MapCodec<FestivalFixtureBlock> CODEC = simpleCodec(
			s -> new FestivalFixtureBlock(s, FestivalFixtureType.STROBE_BAR)
	);
//?}
	private final FestivalFixtureType fixtureType;

	public FestivalFixtureBlock(Properties properties, FestivalFixtureType fixtureType) {
		super(properties);
		this.fixtureType = fixtureType;
	}

//? if >=1.20.5 && <26.3 {
	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}
//?}

	public FestivalFixtureType getFixtureType() {
		return fixtureType;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new FestivalFixtureBlockEntity(pos, state);
	}
}
