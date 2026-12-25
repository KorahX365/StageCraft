package com.tmrwcraft.block;

/**
 * 38 real-world festival, kinetic, pyro, optical & stage DMX fixture types.
 * Each has 6 DMX channels: Dimmer, R, G, B, Effect/Rate, Pan/Tilt or Mode.
 */
public enum FestivalFixtureType {
	STROBE_BAR("strobe_bar", Category.STROBE_BAR),
	LED_RING("led_ring", Category.RING_HALO),
	WASH_PAR("wash_par", Category.WASH_CONE),
	BEAM_FAN("beam_fan", Category.BEAM_FAN),
	MIRROR_BALL("mirror_ball", Category.MIRROR_BALL),
	HAZE_MACHINE("haze_machine", Category.PARTICLE_HAZE),
	LOW_FOG("low_fog", Category.PARTICLE_LOW_FOG),
	BUBBLE_CANNON("bubble_cannon", Category.PARTICLE_BUBBLE),
	SNOW_MACHINE("snow_machine", Category.PARTICLE_SNOW),
	SPARK_FOUNTAIN("spark_fountain", Category.PARTICLE_SPARK),
	CO2_GUN_ARRAY("co2_gun_array", Category.PARTICLE_CO2),
	FLAME_CAULDRON("flame_cauldron", Category.PARTICLE_FLAME),
	UV_BLACKLIGHT("uv_blacklight", Category.GLOW_BAR),
	FLOOR_UPLIGHT("floor_uplight", Category.WASH_CONE),
	PIXEL_TUBE("pixel_tube", Category.PIXEL_TUBE),
	MATRIX_PANEL("matrix_panel", Category.MATRIX_5X5),
	FOLLOW_SPOT("follow_spot", Category.NARROW_SPOT),
	SKY_TRACKER("sky_tracker", Category.SKY_BEAM),
	WATER_FOUNTAIN("water_fountain", Category.PARTICLE_WATER),
	LED_TOTEM("led_totem", Category.TOTEM_CRYSTAL),

	// Iluminación Motorizada & Óptica
	GOBO_SPOT("gobo_spot", Category.GOBO_SPOT),
	TILT_STROBE_BAR("tilt_strobe_bar", Category.TILT_STROBE_BAR),
	BEYE_KALEIDOSCOPE("beye_kaleidoscope", Category.BEYE_KALEIDOSCOPE),
	SUNSTRIP_ACTIVE("sunstrip_active", Category.SUNSTRIP_ACTIVE),
	SEARCHLIGHT_CANNON("searchlight_cannon", Category.SEARCHLIGHT_CANNON),
	ACL_PINSPOT("acl_pinspot", Category.ACL_PINSPOT),

	// Cinética & Escenario Dinámico
	KINETIC_WINCH("kinetic_winch", Category.KINETIC_WINCH),
	MOVING_TRUSS_POD("moving_truss_pod", Category.MOVING_TRUSS_POD),

	// Pirotecnia & SFX
	FIREWORK_MORTAR("firework_mortar", Category.FIREWORK_MORTAR),
	PYRO_MINE_FAN("pyro_mine_fan", Category.PYRO_MINE_FAN),
	PYRO_WATERFALL("pyro_waterfall", Category.PYRO_WATERFALL),
	FLASH_POT("flash_pot", Category.FLASH_POT),
	STREAMER_CANNON("streamer_cannon", Category.STREAMER_CANNON),
	CONFETTI_BLOWER("confetti_blower", Category.CONFETTI_BLOWER),
	FOAM_CANNON("foam_cannon", Category.FOAM_CANNON),
	STAGE_WIND_FAN("stage_wind_fan", Category.STAGE_WIND_FAN),

	// Público, Pista & Arquitectura
	LED_DANCE_FLOOR("led_dance_floor", Category.LED_DANCE_FLOOR),
	LED_NEON_FLEX("led_neon_flex", Category.LED_NEON_FLEX),
	DJ_BOOTH_VISUALIZER("dj_booth_visualizer", Category.DJ_BOOTH_VISUALIZER);

	public enum Category {
		STROBE_BAR, RING_HALO, WASH_CONE, BEAM_FAN, MIRROR_BALL,
		GLOW_BAR, PIXEL_TUBE, MATRIX_5X5, NARROW_SPOT, SKY_BEAM, TOTEM_CRYSTAL,
		PARTICLE_HAZE, PARTICLE_LOW_FOG, PARTICLE_BUBBLE, PARTICLE_SNOW,
		PARTICLE_SPARK, PARTICLE_CO2, PARTICLE_FLAME, PARTICLE_WATER,
		GOBO_SPOT, TILT_STROBE_BAR, BEYE_KALEIDOSCOPE, SUNSTRIP_ACTIVE, SEARCHLIGHT_CANNON, ACL_PINSPOT,
		KINETIC_WINCH, MOVING_TRUSS_POD,
		FIREWORK_MORTAR, PYRO_MINE_FAN, PYRO_WATERFALL, FLASH_POT,
		STREAMER_CANNON, CONFETTI_BLOWER, FOAM_CANNON, STAGE_WIND_FAN,
		LED_DANCE_FLOOR, LED_NEON_FLEX, DJ_BOOTH_VISUALIZER
	}

	private final String id;
	private final Category category;

	FestivalFixtureType(String id, Category category) {
		this.id = id;
		this.category = category;
	}

	public String getId() {
		return id;
	}

	public Category getCategory() {
		return category;
	}
}
