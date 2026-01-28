package org.karn.supersmashmobs.game;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.NotNull;
import org.karn.supersmashmobs.SuperSmashMobsAPI;
import org.karn.supersmashmobs.LivingEntityExtend;
import org.karn.supersmashmobs.mixin.accessor.EntityAccessor;
import org.karn.supersmashmobs.registry.SSMAttributes;
import org.karn.supersmashmobs.registry.SSMStatusEffects;

public class SSMKnockback {
	public DamageSource source;
	public LivingEntity target;
	public float dmg = 0;
	public double normalKnockback = 0;
	public double fixedKnockback = 0;
	public double scaleKnockback = 1;
	public KnockbackType type = KnockbackType.TARGET_BACKWARD;

	public SSMKnockback(@NotNull DamageSource source, @NotNull LivingEntity target, float dmg, KnockbackType type,
			double normalKnockback, double fixedKnockback, double scaleKnockback) {
		this.source = source;
		this.target = target;
		this.dmg = dmg;
		this.type = type;
		this.normalKnockback = normalKnockback;
		this.fixedKnockback = fixedKnockback;
		this.scaleKnockback = scaleKnockback;
	}

	public SSMKnockback(@NotNull DamageSource source, @NotNull LivingEntity target, float dmg, KnockbackType type) {
		this.source = source;
		this.target = target;
		this.dmg = dmg;
		this.type = type;
	}

	public SSMKnockback(@NotNull DamageSource source, @NotNull LivingEntity target, float dmg, KnockbackType type,
			double normalKnockback) {
		this.source = source;
		this.target = target;
		this.dmg = dmg;
		this.normalKnockback = normalKnockback;
		this.type = type;
	}

	public SSMKnockback(@NotNull DamageSource source, @NotNull LivingEntity target, float dmg, KnockbackType type,
			double normalKnockback, double fixedKnockback) {
		this.source = source;
		this.target = target;
		this.dmg = dmg;
		this.normalKnockback = normalKnockback;
		this.fixedKnockback = fixedKnockback;
		this.type = type;
	}
	// ===================================================================================================

	public double applyKnockback() {
		if (this.dmg <= 0)
			return 0;
		if (this.target.hasStatusEffect(SSMStatusEffects.SUPERARMOR))
			return 0;
		if (this.source.getAttacker() instanceof ServerPlayerEntity) {
			ServerPlayerEntity attacker = (ServerPlayerEntity) this.source.getAttacker();
			SuperSmashMobsAPI p = (SuperSmashMobsAPI) attacker;
			if (!attacker.isCreative() && !attacker.isSpectator() && p.hasKit() && p.getSkillCooldown(3) <= 0) {
				p.setSmashGauge(Math.clamp(p.getSmashGauge() + (int) this.dmg, 0, p.getKit().getMaxSmashGauge()));
			}
		}
		// this.target.damage((ServerWorld) this.target.getWorld(),
		// this.target.getDamageSources().generic(), this.dmg);
		if (this.target instanceof ServerPlayerEntity) {
			ServerPlayerEntity player = (ServerPlayerEntity) this.target;
			if (player.isCreative() || player.isSpectator())
				return 0;
			double currentKnockback = ((SuperSmashMobsAPI) player).getKnockbackValue();

			double finalKnockback = 1 + ((this.dmg + this.normalKnockback + currentKnockback + 5) * 2
					/ player.getAttributeValue(SSMAttributes.WEIGHT) + this.fixedKnockback) * this.scaleKnockback;
			if (currentKnockback + finalKnockback > 300) {
				MainGame.kill(player.getEntityWorld().getServer(), player);
				return finalKnockback;
			}

			if (this.type == KnockbackType.TARGET_BACKWARD)
				knockbackTargetBackward(finalKnockback);
			else if (this.type == KnockbackType.ATTACKER_FORWARD)
				knockbackAttackerForward(finalKnockback);
			else if (this.type == KnockbackType.POSITIONAL)
				knockbackPositional(finalKnockback);

			((SuperSmashMobsAPI) player).setKnockbackValue(currentKnockback + finalKnockback);
			return ((SuperSmashMobsAPI) player).getKnockbackValue();
		} else {
			double finalKnockback = (this.dmg + this.normalKnockback + this.fixedKnockback) * this.scaleKnockback;
			if (this.type == KnockbackType.TARGET_BACKWARD)
				knockbackTargetBackward(finalKnockback);
			else if (this.type == KnockbackType.ATTACKER_FORWARD)
				knockbackAttackerForward(finalKnockback);
			else if (this.type == KnockbackType.POSITIONAL)
				knockbackPositional(finalKnockback);
			return (int) finalKnockback;
		}
	}

	public void knockbackTargetBackward(double knockback) {
		LivingEntity e = this.target;
		Vec3d v = new Vec3d(e.getRotationVector().x, 0, e.getRotationVector().z);
		pushEntity(target, v.multiply(knockback * -1).add(0, knockback / 4, 0), knockback);
	}

	public void knockbackAttackerForward(double knockback) {
		Entity e = this.source.getAttacker();
		Vec3d v = new Vec3d(e.getRotationVector().x, 0, e.getRotationVector().z);
		pushEntity(target, v.multiply(knockback).add(0, knockback / 4, 0), knockback);
	}

	public void knockbackPositional(double knockback) {
		Entity attacker = this.source.getAttacker();
		LivingEntity target = this.target;
		Vec3d v = new Vec3d(attacker.getX() - target.getX(), 0, attacker.getZ() - target.getZ()).normalize()
				.multiply(-1);
		pushEntity(target, v.multiply(knockback).add(0, knockback / 4, 0), knockback);
	}

	public void pushEntity(LivingEntity player, Vec3d vec, double knockback) {
		// System.out.println(player.getName() + " | " + knockback);
		if (knockback < 2) {
			player.setVelocity(vec.multiply(1, 0.5, 1));
			((EntityAccessor) player).setVelocityDirty(true);
		} else if (!player.isPlayer()) {
			player.setVelocity(vec.multiply(0.5));
			((EntityAccessor) player).setVelocityDirty(true);
		} else {
			LivingEntityExtend p = (LivingEntityExtend) player;
			p.setLastKnockbackDirection(vec.multiply(1));
			player.addStatusEffect(new StatusEffectInstance(SSMStatusEffects.PUSHED,
					(int) (Math.clamp(knockback, 1, 100) * 3), 99, true, true), this.source.getAttacker());
		}
	}

	public boolean checkEqualSource() {
		return source.getAttacker() == source.getSource();
	}

	public boolean noKnockback() {
		return normalKnockback == 0 && fixedKnockback == 0 && scaleKnockback == 0;
	}
}
