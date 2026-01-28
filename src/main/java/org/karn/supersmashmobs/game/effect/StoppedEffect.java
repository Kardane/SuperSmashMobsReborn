package org.karn.supersmashmobs.game.effect;

import eu.pb4.polymer.core.api.other.PolymerStatusEffect;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.InstantStatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.network.packet.s2c.play.PositionFlag;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.server.world.ServerWorld;
import org.karn.supersmashmobs.SuperSmashMobsAPI;
import org.karn.supersmashmobs.kit.Creeper.CreeperKit;
import org.karn.supersmashmobs.registry.SSMStatusEffects;
import org.karn.supersmashmobs.util.SSMUtil;

import java.awt.*;
import java.util.EnumSet;

public class StoppedEffect extends InstantStatusEffect implements PolymerStatusEffect {
	public StoppedEffect() {
		super(StatusEffectCategory.HARMFUL, 999);
	}

	@Override
	public boolean applyUpdateEffect(ServerWorld world, LivingEntity entity, int amplifier) {
		entity.teleport(world, entity.getX(), entity.getY(), entity.getZ(), EnumSet.noneOf(PositionFlag.class),
				entity.getYaw(), entity.getPitch(), false);
		return true;
	}
}
