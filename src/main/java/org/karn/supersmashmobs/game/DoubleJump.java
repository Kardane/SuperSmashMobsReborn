package org.karn.supersmashmobs.game;

import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import org.karn.supersmashmobs.SuperSmashMobsAPI;
import org.karn.supersmashmobs.mixin.accessor.EntityAccessor;
import org.karn.supersmashmobs.registry.SSMAttributes;
import org.karn.supersmashmobs.registry.SSMStatusEffects;

import java.awt.*;

import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;

public class DoubleJump {
	public static void doDoubleJump(ServerPlayerEntity player) {
		SuperSmashMobsAPI p = (SuperSmashMobsAPI) player;
		if (player.hasStatusEffect(SSMStatusEffects.PUSHED) || !p.canJump()) {
			return;
		} else {
			player.setVelocity(player.getRotationVector().x / 2.5, 100 / player.getAttributeValue(SSMAttributes.WEIGHT),
					player.getRotationVector().z / 2.5);
			((EntityAccessor) player).setVelocityDirty(true);
			player.networkHandler.sendPacket(new EntityVelocityUpdateS2CPacket(player));
			ServerWorld world = (ServerWorld) player.getEntityWorld();
			world.playSound(null, player.getX(), player.getY(), player.getZ(),
					SoundEvents.ENTITY_BLAZE_SHOOT, SoundCategory.MASTER, 0.5F,
					(float) (130 / player.getAttributeValue(SSMAttributes.WEIGHT)));
			world.spawnParticles(ParticleTypes.CLOUD, player.getX(), player.getY(), player.getZ(), 1, 0, 0, 0, 0);
			p.setCanJump(false);
		}
	}
}
