package com.ugar;

import com.ugar.entity.DievEntity;
import com.ugar.entity.ModEntityTypes;
import com.ugar.network.UgarSyncPayload;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * Вся логика шкалы «Угар» (на стороне сервера).
 *
 * - каждая бутылка Муската добавляет 20 Угара; шкала медленно падает;
 * - с 20+ начинает «плыть» экран (тошнота волнами), с 50+ — замедление;
 * - при 100 (пять бутылок) начинается ТРИП (~75 секунд): тошнота, темнота, слепота,
 *   шатание (на клиенте), рвота жёлто-зелёной жижей с кусочками мяса, ложные звуки;
 * - после трипа через ~7 секунд приходит босс Диев.
 */
public final class UgarManager {
	public static final float MAX = 100.0F;
	public static final int TRIP_LENGTH = 1500;           // 75 секунд
	private static final float DECAY_PER_TICK = 0.011F;   // бутылка выветривается ~90 секунд
	private static final int[] VOMIT_STARTS = {40, 260, 520, 800, 1080, 1330};
	private static final int VOMIT_LENGTH = 36;
	private static final int DIEV_DELAY = 140;            // 7 секунд после трипа

	private static final BlockState[] SLURRY = {
			Blocks.YELLOW_CONCRETE_POWDER.defaultBlockState(),
			Blocks.LIME_CONCRETE_POWDER.defaultBlockState(),
			Blocks.SLIME_BLOCK.defaultBlockState(),
			Blocks.YELLOW_CONCRETE_POWDER.defaultBlockState(),
	};
	private static final BlockState[] MEAT = {
			Blocks.NETHER_WART_BLOCK.defaultBlockState(),
			Blocks.RED_TERRACOTTA.defaultBlockState(),
	};
	private static final SoundEvent[] HALLUCINATIONS = {
			SoundEvents.CREEPER_PRIMED, SoundEvents.ENDERMAN_STARE, SoundEvents.GHAST_SCREAM,
			SoundEvents.WARDEN_HEARTBEAT, SoundEvents.ENDER_DRAGON_GROWL, SoundEvents.ZOMBIE_AMBIENT,
			SoundEvents.WITHER_AMBIENT, SoundEvents.PHANTOM_SWOOP,
	};

	private static final Map<UUID, PlayerState> STATES = new HashMap<>();

	private static final class PlayerState {
		float level;
		int tripAge = -1;
		int dievCountdown = -1;
		int syncTimer;
		boolean wasActive;
	}

	private UgarManager() {
	}

	/** Добавить Угар игроку (вызывается при выпивании). */
	public static void addUgar(ServerPlayer player, float amount) {
		PlayerState s = STATES.computeIfAbsent(player.getUUID(), id -> new PlayerState());
		if (s.tripAge >= 0) {
			return; // уже в трипе
		}
		s.level = Math.min(MAX, s.level + amount);
		if (s.level >= MAX) {
			startTrip(player, s);
		}
		sync(player, s);
	}

	public static void tick(MinecraftServer server) {
		List<ServerPlayer> players = server.getPlayerList().getPlayers();
		Set<UUID> online = new HashSet<>();
		for (ServerPlayer p : players) {
			online.add(p.getUUID());
		}
		STATES.keySet().removeIf(id -> !online.contains(id));

		for (ServerPlayer p : players) {
			PlayerState s = STATES.get(p.getUUID());
			if (s == null) {
				continue;
			}
			if (!p.isAlive()) {
				ServerPlayNetworking.send(p, new UgarSyncPayload(0.0F, -1, TRIP_LENGTH));
				STATES.remove(p.getUUID());
				continue;
			}
			if (!(p.level() instanceof ServerLevel level)) {
				continue;
			}
			tickPlayer(p, level, s);
		}
	}

	private static void tickPlayer(ServerPlayer p, ServerLevel level, PlayerState s) {
		if (s.tripAge >= 0) {
			tickTrip(p, level, s);
		} else if (s.level > 0.0F) {
			s.level = Math.max(0.0F, s.level - DECAY_PER_TICK);
			tickDrunk(p, level, s);
		}

		if (s.dievCountdown > 0) {
			s.dievCountdown--;
			if (s.dievCountdown == 0) {
				spawnDiev(p, level);
				s.dievCountdown = -1;
			}
		}

		boolean active = s.level > 0.0F || s.tripAge >= 0;
		if (active != s.wasActive) {
			s.wasActive = active;
			s.syncTimer = 0;
			sync(p, s);
		} else if (active && ++s.syncTimer >= 4) {
			s.syncTimer = 0;
			sync(p, s);
		}
	}

	// ------------------------------------------------------------------ лёгкое опьянение

	private static void tickDrunk(ServerPlayer p, ServerLevel level, PlayerState s) {
		if (s.level < 20.0F) {
			return;
		}
		int t = p.tickCount;
		RandomSource r = p.getRandom();
		if (t % 20 == 0) {
			// «волны»: чем выше Угар, тем больше секунд из десяти экран плывёт
			int phase = (t / 20) % 10;
			if (phase < (int) (s.level / 10.0F)) {
				p.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 70, 0, false, false, false));
			}
			if (s.level >= 50.0F) {
				p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 50, s.level >= 80.0F ? 1 : 0, false, false, false));
			}
		}
		if (s.level >= 40.0F && r.nextInt(500) == 0) {
			level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 0.9F, 0.9F + r.nextFloat() * 0.3F);
		}
		if (s.level >= 70.0F && r.nextInt(400) == 0) {
			p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 25, 0, false, false, false));
		}
	}

	// ------------------------------------------------------------------ ТРИП

	private static void startTrip(ServerPlayer p, PlayerState s) {
		s.tripAge = 0;
		s.level = MAX;
		p.sendSystemMessage(Component.literal("Угар накрыл тебя с головой...").withStyle(ChatFormatting.YELLOW));
		p.level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 1.5F, 0.7F);
	}

	private static void tickTrip(ServerPlayer p, ServerLevel level, PlayerState s) {
		int age = s.tripAge;
		RandomSource r = p.getRandom();

		if (age % 20 == 0) {
			p.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 100, 0, false, false, false));
			p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 0, false, false, false));
		}
		if (age == 300 || age == 900) {
			p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 160, 0, false, false, false));
		}
		if (age > 60 && r.nextInt(120) == 0) {
			p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0, false, false, false));
		}
		for (int start : VOMIT_STARTS) {
			int rel = age - start;
			if (rel >= 0 && rel < VOMIT_LENGTH) {
				vomit(p, level, rel);
			}
		}
		// «глюки»: звуки, которых нет (слышит только сам игрок)
		if (age % 90 == 45 && r.nextInt(3) != 0) {
			SoundEvent ev = HALLUCINATIONS[r.nextInt(HALLUCINATIONS.length)];
			p.playNotifySound(ev, SoundSource.HOSTILE, 1.0F, 0.8F + r.nextFloat() * 0.4F);
		}

		s.tripAge++;
		if (s.tripAge >= TRIP_LENGTH) {
			endTrip(p, s);
		}
	}

	private static void endTrip(ServerPlayer p, PlayerState s) {
		s.tripAge = -1;
		s.level = 0.0F;
		p.removeEffect(MobEffects.NAUSEA);
		p.sendSystemMessage(Component.literal("Отпустило... Но по твоим следам уже идёт Диев.").withStyle(ChatFormatting.GRAY));
		s.dievCountdown = DIEV_DELAY;
	}

	/** Рвота: жёлто-зелёная жижа и кусочки мяса летят изо рта игрока. */
	private static void vomit(ServerPlayer p, ServerLevel level, int rel) {
		RandomSource r = p.getRandom();
		if (rel == 0) {
			p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 2, false, false, false));
			p.addEffect(new MobEffectInstance(MobEffects.HUNGER, 120, 1, false, false, false));
			p.causeFoodExhaustion(3.0F);
		}
		if (rel % 5 == 0) {
			level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.SLIME_SQUISH, SoundSource.PLAYERS, 1.0F, 0.5F + r.nextFloat() * 0.3F);
		}
		Vec3 look = p.getLookAngle();
		Vec3 mouth = p.getEyePosition().add(look.scale(0.3)).add(0.0, -0.3, 0.0);
		for (int i = 0; i < 8; i++) {
			BlockState st = r.nextInt(6) == 0 ? MEAT[r.nextInt(MEAT.length)] : SLURRY[r.nextInt(SLURRY.length)];
			double speed = 0.35 + r.nextDouble() * 0.35;
			double vx = look.x + (r.nextDouble() - 0.5) * 0.35;
			double vy = look.y - 0.1 + (r.nextDouble() - 0.5) * 0.35;
			double vz = look.z + (r.nextDouble() - 0.5) * 0.35;
			level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, st), mouth.x, mouth.y, mouth.z, 0, vx, vy, vz, speed);
		}
	}

	// ------------------------------------------------------------------ Диев

	private static void spawnDiev(ServerPlayer p, ServerLevel level) {
		if (!level.getEntitiesOfClass(DievEntity.class, p.getBoundingBox().inflate(128.0)).isEmpty()) {
			return; // один Диев на район — достаточно
		}
		double ang = p.getRandom().nextDouble() * Math.PI * 2.0;
		int dx = (int) (Math.cos(ang) * 14.0);
		int dz = (int) (Math.sin(ang) * 14.0);
		BlockPos spot = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.blockPosition().offset(dx, 0, dz));
		if (Math.abs(spot.getY() - p.blockPosition().getY()) > 10) {
			spot = p.blockPosition().offset(dx / 3, 0, dz / 3); // пещера/потолок — ставим ближе
		}
		DievEntity diev = new DievEntity(ModEntityTypes.DIEV, level);
		diev.setPos(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5);
		diev.setPersistenceRequired();
		diev.setTarget(p);
		level.addFreshEntity(diev);

		level.playSound(null, spot.getX(), spot.getY(), spot.getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 3.0F, 0.8F);
		p.sendSystemMessage(Component.literal("Диев пришёл за тобой!").withStyle(ChatFormatting.DARK_RED));
	}

	private static void sync(ServerPlayer p, PlayerState s) {
		ServerPlayNetworking.send(p, new UgarSyncPayload(s.level, s.tripAge, TRIP_LENGTH));
	}
}
