package com.tmrwcraft.block;

/**
 * 18 real-world audio, stage-building, and festival decor prop blocks.
 */
public enum FestivalPropType {
	SUBWOOFER_BOX("subwoofer_box"),
	LINE_ARRAY_TOP("line_array_top"),
	STAGE_MONITOR("stage_monitor"),
	AMP_RACK("amp_rack"),
	DJ_BOOTH_RISER("dj_booth_riser"),
	STAGE_DECK("stage_deck"),
	STAGE_STAIRS("stage_stairs"),
	TRUSS_CORNER("truss_corner"),
	CABLE_RAMP("cable_ramp"),
	CROWD_BARRIER("crowd_barrier"),
	FESTIVAL_ARCH_PILLAR("festival_arch_pillar"),
	GOLD_TRIM_BLOCK("gold_trim_block"),
	FESTIVAL_FLAG("festival_flag"),
	TIKI_TORCH("tiki_torch"),
	VIP_SOFA("vip_sofa"),
	MERCH_STAND("merch_stand"),
	LASER_WARNING_SIGN("laser_warning_sign"),
	LED_TILE_FLOOR("led_tile_floor");

	private final String id;

	FestivalPropType(String id) {
		this.id = id;
	}

	public String getId() {
		return id;
	}
}
