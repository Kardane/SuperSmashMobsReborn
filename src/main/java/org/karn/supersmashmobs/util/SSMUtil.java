package org.karn.supersmashmobs.util;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.command.CommandSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.network.packet.s2c.play.PositionFlag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;
import org.karn.supersmashmobs.SuperSmashMobsAPI;
import org.karn.supersmashmobs.game.KnockbackType;
import org.karn.supersmashmobs.game.SSMKnockback;
import org.karn.supersmashmobs.registry.SSMAttributes;
import org.karn.supersmashmobs.registry.SSMStatusEffects;

import java.util.EnumSet;

import static org.karn.supersmashmobs.game.MainGame.announceStyle;

public class SSMUtil {
	public static boolean isVoidDamage(DamageSource source) {
		return source.isOf(DamageTypes.GENERIC) || source.isOf(DamageTypes.OUT_OF_WORLD)
				|| source.isOf(DamageTypes.FALL);
	}

	public static void playSoundToAll(MinecraftServer server, SoundEvent sound, SoundCategory category, float volume,
			float pitch) {
		for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
			player.getEntityWorld().playSound(null, player.getX(), player.getY(), player.getZ(), sound, category,
					volume, pitch);
		}
	}

	public static void playSound(ServerPlayerEntity player, SoundEvent sound, SoundCategory category, float volume,
			float pitch) {
		player.getEntityWorld().playSound(null, player.getX(), player.getY(), player.getZ(), sound, category, volume,
				pitch);
	}

	public static boolean ableToUseSkill(LivingEntity player) {
		return !player.isSpectator() && !player.hasStatusEffect(SSMStatusEffects.PUSHED);
	}

	public static void useSmashSkill(LivingEntity player) {
		player.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 100, 0, false, false, false));
		SSMMessage.sendAll(player.getEntityWorld().getServer(), Text.empty().append(Text.of("[!] "))
				.append(Text.of(player.getName())).append(Text.of("??Í∞Ä) ?§Îß§???§ÌÇ¨???¨Ïö©?©Îãà??")).setStyle(announceStyle));
		player.getEntityWorld().getServer().getPlayerManager().getPlayerList().forEach(p -> {
			if (p != player) {
				SuperSmashMobsAPI sp = (SuperSmashMobsAPI) p;
				sp.setSkillCooldown(3, 20);
			}
		});
	}

	public static void executeCommand(MinecraftServer server, String command) {
		try {
			server.getCommandManager().getDispatcher().execute(command, server.getCommandSource().withSilent());
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static void executeCommand(MinecraftServer server, String command, ServerCommandSource source) {
		try {
			server.getCommandManager().getDispatcher().execute(command, source);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static Vec3d getRelativePosition(Vec3d vec, float yaw, float pitch, double forward, double right,
			double up) {
		// ?îÌã∞?∞Ïùò ?ÑÏû¨ ?ÑÏπò
		Vec3d pos = vec;

		// yawÎ•??ºÎîî?àÏúºÎ°?Î≥Ä??(ÎßàÏù∏?¨Îûò?ÑÌä∏??degree ?¨Ïö©)
		float yawR = (float) Math.toRadians(yaw);
		float pitchR = (float) Math.toRadians(pitch);

		// ????Î∞©Ìñ• Í≥ÑÏÇ∞
		double xzLen = Math.cos(pitchR);
		double dx = -Math.sin(yawR) * xzLen;
		double dz = Math.cos(yawR) * xzLen;
		double dy = -Math.sin(pitchR);

		// ?§Î•∏Ï™??ºÏ™Ω Î∞©Ìñ• Í≥ÑÏÇ∞ (yaw?êÏÑú 90???åÏ†Ñ)
		double rx = -Math.sin(yawR - Math.PI / 2);
		double rz = Math.cos(yawR - Math.PI / 2);

		// ÏµúÏ¢Ö ?ÑÏπò Í≥ÑÏÇ∞
		double x = pos.x + forward * dx + right * rx;
		double y = pos.y + forward * dy + up;
		double z = pos.z + forward * dz + right * rz;

		return new Vec3d(x, y, z);
	}

	public static Vec3d getRelativePosition(Entity entity, double forward, double right, double up) {
		return getRelativePosition(new Vec3d(entity.getX(), entity.getY(), entity.getZ()), entity.getYaw(),
				entity.getPitch(), forward, right, up);
	}

	public static float applyDamage(LivingEntity castor, LivingEntity victim, KnockbackType knockbackType, float damage,
			double normalknocback, double fixedKnockback, double scaleKnockback) {
		float finalAmount = (float) (damage * victim.getAttributeValue(SSMAttributes.PROTECTION) / 100);
		victim.damage((ServerWorld) castor.getEntityWorld(), castor.getDamageSources().mobAttack(castor), finalAmount);
		new SSMKnockback(castor.getDamageSources().mobAttack(castor), victim, finalAmount, knockbackType,
				normalknocback, fixedKnockback, scaleKnockback).applyKnockback();
		return finalAmount;
	}

	public static float applyDamage(LivingEntity castor, LivingEntity victim, KnockbackType knockbackType,
			float damage) {
		return applyDamage(castor, victim, knockbackType, damage, 0, 0, 1);
	}

	public static float applyDamage(LivingEntity castor, LivingEntity victim, KnockbackType knockbackType, float damage,
			double normalknockback) {
		return applyDamage(castor, victim, knockbackType, damage, normalknockback, 0, 1);
	}

	public static float applyDamage(LivingEntity castor, LivingEntity victim, KnockbackType knockbackType, float damage,
			double normalknockback, double fixedKnockback) {
		return applyDamage(castor, victim, knockbackType, damage, normalknockback, fixedKnockback, 1);
	}

	public static void teleport(Entity entity, Vec3d pos) {
		entity.teleport((ServerWorld) entity.getEntityWorld(), pos.x, pos.y, pos.z, EnumSet.noneOf(PositionFlag.class),
				entity.getYaw(), entity.getPitch(), false);
	}

	public static void teleport(Entity entity, Vec3d pos, float yaw, float pitch) {
		entity.teleport((ServerWorld) entity.getEntityWorld(), pos.x, pos.y, pos.z, EnumSet.noneOf(PositionFlag.class),
				yaw, pitch, false);
	}
}
