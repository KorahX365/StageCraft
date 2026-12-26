package com.tmrwcraft.client.render;

import net.fabricmc.loader.api.FabricLoader;
import org.joml.Vector3f;

import java.lang.reflect.Method;

/**
 * Optional zero-dependency compatibility hooks for Shimmer (colored dynamic lights on 1.20.1)
 * and Iris/Oculus shaderpacks.
 */
public final class ModCompatHooks {
	private static final boolean SHIMMER_LOADED = FabricLoader.getInstance().isModLoaded("shimmer");
	private static final boolean IRIS_LOADED = FabricLoader.getInstance().isModLoaded("iris");

	private static boolean shimmerInitAttempted = false;
	private static Object shimmerLightManager = null;
	private static Method shimmerAddLight = null;
	private static java.lang.reflect.Constructor<?> shimmerLightCtor = null;

	private static boolean irisInitAttempted = false;
	private static Object irisApiInstance = null;
	private static Method irisIsShaderPackInUse = null;

	private ModCompatHooks() {
	}

	public static boolean isIrisShaderActive() {
		if (!IRIS_LOADED) return false;
		if (!irisInitAttempted) {
			irisInitAttempted = true;
			try {
				Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
				irisApiInstance = api.getMethod("getInstance").invoke(null);
				irisIsShaderPackInUse = api.getMethod("isShaderPackInUse");
			} catch (Throwable ignored) {
			}
		}
		if (irisApiInstance != null && irisIsShaderPackInUse != null) {
			try {
				return Boolean.TRUE.equals(irisIsShaderPackInUse.invoke(irisApiInstance));
			} catch (Throwable ignored) {
			}
		}
		return false;
	}

	public static void emitPointLight(float x, float y, float z, float r, float g, float b, float radius) {
		if (!SHIMMER_LOADED) return;
		if (!shimmerInitAttempted) {
			shimmerInitAttempted = true;
			try {
				Class<?> mgrClass = Class.forName("com.lowdragmc.shimmer.client.light.LightManager");
				shimmerLightManager = mgrClass.getField("INSTANCE").get(null);
				Class<?> lightClass = Class.forName("com.lowdragmc.shimmer.client.light.ColorPointLight");
				shimmerLightCtor = lightClass.getConstructor(Vector3f.class, int.class, float.class);
				shimmerAddLight = mgrClass.getMethod("addTransientLight", lightClass);
			} catch (Throwable ignored) {
			}
		}
		if (shimmerLightManager != null && shimmerAddLight != null && shimmerLightCtor != null) {
			try {
				int ri = Math.max(0, Math.min(255, Math.round(r * 255.0f)));
				int gi = Math.max(0, Math.min(255, Math.round(g * 255.0f)));
				int bi = Math.max(0, Math.min(255, Math.round(b * 255.0f)));
				int argb = 0xFF000000 | (ri << 16) | (gi << 8) | bi;
				Object light = shimmerLightCtor.newInstance(new Vector3f(x, y, z), argb, radius);
				shimmerAddLight.invoke(shimmerLightManager, light);
			} catch (Throwable ignored) {
			}
		}
	}
}
