package org.karn.supersmashmobs.game.effect;

import eu.pb4.polymer.core.api.other.PolymerStatusEffect;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.AttributeContainer;
import net.minecraft.entity.effect.InstantStatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import org.karn.supersmashmobs.SuperSmashMobsAPI;
import org.karn.supersmashmobs.kit.Creeper.CreeperKit;
import org.karn.supersmashmobs.registry.SSMStatusEffects;
import org.karn.supersmashmobs.util.SSMUtil;

import java.awt.*;

public class CreeperChargeEffect extends InstantStatusEffect implements PolymerStatusEffect {
	public CreeperChargeEffect() {
		super(StatusEffectCategory.BENEFICIAL, 999);
	}

	@Override
	public void onApplied(LivingEntity entity, int amplifier) {
		super.onApplied(entity, amplifier);
		SuperSmashMobsAPI sp = (SuperSmashMobsAPI) entity;
		if (sp.getKit() instanceof CreeperKit) {
			MinecraftServer server = entity.getEntityWorld().getServer();
			SSMUtil.executeCommand(server, "disguise @s as minecraft:creeper {powered:1b}",
					server.getCommandSource().withSilent().withEntity(entity));
		}
	}

	@Override
	public boolean applyUpdateEffect(ServerWorld world, LivingEntity entity, int amplifier) {
		SuperSmashMobsAPI sp = (SuperSmashMobsAPI) entity;
		if (sp.getKit() instanceof CreeperKit) {
			if (entity.getStatusEffect(SSMStatusEffects.CREEPER_CHARGE).getDuration() <= 1) {
				MinecraftServer server = world.getServer();
				SSMUtil.executeCommand(server, "disguise @s as minecraft:creeper",
						server.getCommandSource().withSilent().withEntity(entity));
			}
			world.spawnParticles(new DustParticleEffect(new Color(160, 160, 255).getRGB(), 0.5F),
					entity.getX(), entity.getY() + 1, entity.getZ(), 2, 0.5D, 0.5D, 0.5D, 0D);
			world.spawnParticles(new DustParticleEffect(new Color(255, 255, 255).getRGB(), 0.5F),
					entity.getX(), entity.getY() + 1, entity.getZ(), 2, 0.5D, 0.5D, 0.5D, 0D);
		}
		return true;
	}
}
