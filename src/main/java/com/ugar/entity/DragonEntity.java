package com.ugar.entity;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Летающий дракон. Три вида: 0 — огненный, 1 — ледяной, 2 — дракон Бездны.
 * Дышит на цель (частицы + эффект), кусается. Исчезает через две минуты.
 */
public class DragonEntity extends Monster {
	private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(DragonEntity.class, EntityDataSerializers.INT);

	public DragonEntity(EntityType<? extends DragonEntity> type, Level level) {
		super(type, level);
		this.moveControl = new FlyingMoveControl(this, 20, true);
		this.setNoGravity(true);
	}

	public static AttributeSupplier.Builder createDragonAttributes() {
		return PathfinderMob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 40.0)
				.add(Attributes.ATTACK_DAMAGE, 6.0)
				.add(Attributes.MOVEMENT_SPEED, 0.25)
				.add(Attributes.FLYING_SPEED, 0.6)
				.add(Attributes.FOLLOW_RANGE, 40.0);
	}

	@Override
	protected PathNavigation createNavigation(Level level) {
		return new FlyingPathNavigation(this, level);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2, true));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16.0F));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(VARIANT, 0);
	}

	public int getVariant() {
		return this.entityData.get(VARIANT);
	}

	public void setVariant(int variant) {
		this.entityData.set(VARIANT, Mth.clamp(variant, 0, 2));
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (this.tickCount > 2400) {
			this.discard();
			return;
		}
		LivingEntity target = this.getTarget();
		if (target == null || !target.isAlive()) {
			return;
		}
		if (this.tickCount % 20 == 0 && this.distanceToSqr(target) < 144.0) {
			breathe(level, target);
		}
	}

	private void breathe(ServerLevel level, LivingEntity target) {
		Vec3 from = new Vec3(this.getX(), this.getEyeY(), this.getZ());
		Vec3 dir = new Vec3(target.getX() - from.x, target.getEyeY() - from.y, target.getZ() - from.z).normalize();
		ParticleOptions particle = switch (this.getVariant()) {
			case 0 -> ParticleTypes.FLAME;
			case 1 -> ParticleTypes.SNOWFLAKE;
			default -> ParticleTypes.PORTAL;
		};
		for (int i = 0; i < 12; i++) {
			double speed = 0.4 + this.random.nextDouble() * 0.5;
			level.sendParticles(particle,
					from.x + dir.x * 0.8, from.y + dir.y * 0.8, from.z + dir.z * 0.8, 0,
					dir.x + (this.random.nextDouble() - 0.5) * 0.25,
					dir.y + (this.random.nextDouble() - 0.5) * 0.25,
					dir.z + (this.random.nextDouble() - 0.5) * 0.25,
					speed);
		}
		level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.0F, 0.7F);

		if (this.distanceToSqr(target) < 25.0) {
			switch (this.getVariant()) {
				case 0 -> target.setRemainingFireTicks(80);
				case 1 -> target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 1));
				default -> target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
			}
		}
	}
}
