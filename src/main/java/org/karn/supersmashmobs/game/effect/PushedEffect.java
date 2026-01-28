package org.karn.supersmashmobs.game.effect;

import eu.pb4.polymer.core.api.other.PolymerStatusEffect;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.InstantStatusEffect;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import org.karn.supersmashmobs.LivingEntityExtend;
import org.karn.supersmashmobs.mixin.accessor.EntityAccessor;

public class PushedEffect extends InstantStatusEffect implements PolymerStatusEffect {
	public PushedEffect() {
		super(StatusEffectCategory.HARMFUL, 111);
	}

	@Override
	public boolean applyUpdateEffect(ServerWorld world, LivingEntity entity, int amplifier) {
		if (world.getServer().getTicks() % 2 == 0) {
			world.spawnParticles(ParticleTypes.EXPLOSION, entity.getX(), entity.getY() + entity.getHeight() / 2,
					entity.getZ(), 1, 0, 0, 0, 0);
			world.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
					SoundEvents.ENTITY_FIREWORK_ROCKET_LARGE_BLAST_FAR, SoundCategory.MASTER, 0.33f, 1F);
		}
		LivingEntityExtend e = (LivingEntityExtend) entity;
		entity.setVelocity(e.getLastKnockbackDirection());
		((EntityAccessor) entity).setVelocityDirty(true);
		return true;
	}
}
