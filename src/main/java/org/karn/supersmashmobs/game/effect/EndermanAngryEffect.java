package org.karn.supersmashmobs.game.effect;

import eu.pb4.polymer.core.api.other.PolymerStatusEffect;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.InstantStatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import org.karn.supersmashmobs.SuperSmashMobsAPI;
import org.karn.supersmashmobs.kit.Creeper.CreeperKit;
import org.karn.supersmashmobs.kit.Enderman.EndermanKit;
import org.karn.supersmashmobs.registry.SSMAttributes;
import org.karn.supersmashmobs.registry.SSMStatusEffects;
import org.karn.supersmashmobs.util.SSMUtil;

import java.awt.*;

public class EndermanAngryEffect extends InstantStatusEffect implements PolymerStatusEffect {
	public EndermanAngryEffect() {
		super(StatusEffectCategory.BENEFICIAL, 999);
		this.addAttributeModifier(EntityAttributes.MOVEMENT_SPEED, Identifier.of("enderman_angry_speed"), 0.15,
				EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
		this.addAttributeModifier(SSMAttributes.ATTACK_SPEED, Identifier.of("enderman_angry_as"), 0.15,
				EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
	}

	@Override
	public void onApplied(LivingEntity entity, int amplifier) {
		super.onApplied(entity, amplifier);
		SuperSmashMobsAPI sp = (SuperSmashMobsAPI) entity;
		if (sp.getKit() instanceof EndermanKit) {
			MinecraftServer server = entity.getEntityWorld().getServer();
			SSMUtil.executeCommand(server, "disguise @s as minecraft:enderman {AngryAt:[I;0,0,0,0],AngerTime:400b}",
					server.getCommandSource().withSilent().withEntity(entity));
		}
	}

	@Override
	public boolean applyUpdateEffect(ServerWorld world, LivingEntity entity, int amplifier) {
		SuperSmashMobsAPI sp = (SuperSmashMobsAPI) entity;
		if (sp.getKit() instanceof EndermanKit) {
			if (entity.getStatusEffect(SSMStatusEffects.ENDERMAN_ANGRY).getDuration() <= 1) {
				MinecraftServer server = world.getServer();
				SSMUtil.executeCommand(server, "disguise @s as minecraft:enderman",
						server.getCommandSource().withSilent().withEntity(entity));
			}
			world.spawnParticles(new DustParticleEffect(new Color(255, 50, 50).getRGB(), 0.5F),
					entity.getX(), entity.getY() + 1, entity.getZ(), 2, 0.5D, 0.5D, 0.5D, 0D);
		}
		return true;
	}
}
