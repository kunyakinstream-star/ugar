package com.ugar.client;

import com.ugar.network.UgarSyncPayload;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Состояние Угара на клиенте + шатание игрока. */
public final class UgarClientState {
	public static float level;
	public static int tripAge = -1;
	public static int tripLength = 1500;

	private static final Random RNG = new Random();
	private static int age;

	private UgarClientState() {
	}

	public static void apply(UgarSyncPayload payload) {
		level = payload.level();
		tripAge = payload.tripAge();
		tripLength = payload.tripLength();
	}

	public static boolean tripping() {
		return tripAge >= 0;
	}

	/** 0..1 — насколько всё плохо (для оверлея и шатания). */
	public static float intensity() {
		if (tripping()) {
			float t = tripAge / (float) Math.max(1, tripLength);
			// плавно нарастает за первые ~8 секунд, затихает под конец
			float rise = Mth.clamp(tripAge / 160.0F, 0.0F, 1.0F);
			float fall = Mth.clamp((1.0F - t) / 0.08F, 0.0F, 1.0F);
			return Math.max(0.6F, rise * fall);
		}
		return Mth.clamp((level - 15.0F) / 85.0F, 0.0F, 1.0F) * 0.7F;
	}

	public static void tick(Minecraft client) {
		LocalPlayer p = client.player;
		if (p == null) {
			// вышли из мира — сбрасываем состояние, чтобы шкала не «залипала»
			level = 0.0F;
			tripAge = -1;
			return;
		}
		if (client.isPaused()) {
			return;
		}
		age++;
		boolean trip = tripping();
		if (!trip && level < 15.0F) {
			return;
		}
		float k = intensity();
		float t = age;

		// покачивание камеры
		float yawSway = (float) (Math.cos(t * 0.05) * 0.5 + Math.cos(t * 0.021 + 1.3) * 0.35);
		float pitchSway = (float) (Math.sin(t * 0.037) * 0.18);
		p.setYRot(p.getYRot() + yawSway * k * (trip ? 2.2F : 1.0F));
		p.setXRot(Mth.clamp(p.getXRot() + pitchSway * k, -90.0F, 90.0F));

		// шатание вбок (перпендикулярно взгляду) + редкие «рывки»
		float yawRad = p.getYRot() * ((float) Math.PI / 180.0F);
		double rx = -Math.cos(yawRad);
		double rz = -Math.sin(yawRad);
		double side = (Math.sin(t * 0.07) + Math.sin(t * 0.031 + 2.0)) * 0.014 * k * (trip ? 2.0 : 1.0);
		double bx = 0.0;
		double bz = 0.0;
		if (k > 0.3F && RNG.nextInt(trip ? 45 : 140) == 0) {
			double a = RNG.nextDouble() * Math.PI * 2.0;
			bx = Math.cos(a) * 0.28 * k;
			bz = Math.sin(a) * 0.28 * k;
		}
		Vec3 d = p.getDeltaMovement();
		p.setDeltaMovement(d.x + rx * side + bx, d.y, d.z + rz * side + bz);
	}
}
