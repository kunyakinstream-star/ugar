package com.ugar.entity;

import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Диев — злой моб-человек. В одной руке «розочка», в другой нож (нарисованы прямо в модели).
 * Сверху экрана — босс-бар с его здоровьем. В бою призывает аниме-девочек и драконов.
 * После смерти выпадает бутылка водки (см. data/ugar/loot_table/entities/diev.json).
 */
public class DievEntity extends Monster {
	private final ServerBossEvent bossEvent = new ServerBossEvent(
			UUID.randomUUID(),
			Component.translatable("entity.ugar.diev"),
			BossEvent.BossBarColor.RED,
			BossEvent.BossBarOverlay.PROGRESS
	);
	private int summonCooldown = 100;
	private boolean enraged;

	public DievEntity(EntityType<? extends DievEntity> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createDievAttributes() {
		return PathfinderMob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 300.0)
				.add(Attributes.ATTACK_DAMAGE, 9.0)
				.add(Attributes.MOVEMENT_SPEED, 0.30)
				.add(Attributes.FOLLOW_RANGE, 48.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.7)
				.add(Attributes.ARMOR, 6.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, false));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		this.bossEvent.addPlayer(player);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		this.bossEvent.removePlayer(player);
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		this.bossEvent.setProgress(Mth.clamp(this.getHealth() / this.getMaxHealth(), 0.0F, 1.0F));

		if (!this.enraged && this.getHealth() < this.getMaxHealth() * 0.5F) {
			this.enraged = true;
			AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
			if (speed != null) {
				speed.setBaseValue(0.37);
			}
			this.summonCooldown = 0;
			say(level, "Диев в ярости!", ChatFormatting.DARK_RED);
		}

		LivingEntity target = this.getTarget();
		if (target == null || !target.isAlive()) {
			return;
		}
		if (--this.summonCooldown <= 0) {
			castSummon(level, target);
			this.summonCooldown = (this.enraged ? 110 : 170) + this.random.nextInt(60);
		}
	}

	private void castSummon(ServerLevel level, LivingEntity target) {
		List<Mob> minions = level.getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(40.0),
				m -> m instanceof AnimeGirlEntity || m instanceof DragonEntity);
		if (minions.size() >= 8) {
			return;
		}
		if (this.random.nextInt(5) < 3) {
			say(level, "Диев: «Девочки, ко мне!»", ChatFormatting.LIGHT_PURPLE);
			for (int i = 0; i < 3; i++) {
				AnimeGirlEntity girl = new AnimeGirlEntity(ModEntityTypes.ANIME_GIRL, level);
				girl.setPos(this.getX() + (this.random.nextDouble() - 0.5) * 6.0, this.getY(), this.getZ() + (this.random.nextDouble() - 0.5) * 6.0);
				girl.setTarget(target);
				level.addFreshEntity(girl);
			}
			level.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + 2.0, this.getZ(), 16, 1.5, 0.8, 1.5, 0.05);
		} else {
			say(level, "Диев призывает дракона!", ChatFormatting.GOLD);
			DragonEntity dragon = new DragonEntity(ModEntityTypes.DRAGON, level);
			dragon.setVariant(this.random.nextInt(3));
			dragon.setPos(this.getX() + (this.random.nextDouble() - 0.5) * 4.0, this.getY() + 2.5, this.getZ() + (this.random.nextDouble() - 0.5) * 4.0);
			dragon.setTarget(target);
			level.addFreshEntity(dragon);
			level.sendParticles(ParticleTypes.PORTAL, this.getX(), this.getY() + 2.0, this.getZ(), 40, 1.0, 1.0, 1.0, 0.5);
		}
		level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.HOSTILE, 1.5F, 0.9F);
	}

	@Override
	public void die(DamageSource source) {
		super.die(source);
		if (this.level() instanceof ServerLevel serverLevel) {
			for (Mob m : serverLevel.getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(48.0),
					mob -> mob instanceof AnimeGirlEntity || mob instanceof DragonEntity)) {
				serverLevel.sendParticles(ParticleTypes.POOF, m.getX(), m.getY() + 0.5, m.getZ(), 8, 0.3, 0.3, 0.3, 0.02);
				m.discard();
			}
			say(serverLevel, "Диев повержен!", ChatFormatting.GREEN);
		}
	}

	private void say(ServerLevel level, String text, ChatFormatting color) {
		for (ServerPlayer p : level.players()) {
			if (p.distanceToSqr(this) < 4096.0) {
				p.sendSystemMessage(Component.literal(text).withStyle(color));
			}
		}
	}
}
