package org.karn.supersmashmobs.kit.Creeper;

import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import org.karn.supersmashmobs.SuperSmashMobsAPI;
import org.karn.supersmashmobs.game.KnockbackType;
import org.karn.supersmashmobs.game.SSMScheduler;
import org.karn.supersmashmobs.hitbox.SphereHitbox;
import org.karn.supersmashmobs.kit.Skill;
import org.karn.supersmashmobs.mixin.accessor.EntityAccessor;
import org.karn.supersmashmobs.registry.SSMStatusEffects;
import org.karn.supersmashmobs.util.SSMUtil;

import java.awt.*;

public class CreeperSkillC extends Skill {
	public static final String skillID = "creeperskill_c";
	public static final String skillName = "?¬ë¦¬???¤í‚¬C";
	public static final int cooldown = 340;

	public CreeperSkillC() {
		super(skillID, skillName, cooldown);
	}

	@Override
	public void useSkill(LivingEntity castor) {
		if (!SSMUtil.ableToUseSkill(castor))
			return;
		SuperSmashMobsAPI sp = (SuperSmashMobsAPI) castor;
		if (sp.getSkillCooldown(2) > 0)
			return;

		ServerWorld world = (ServerWorld) castor.getEntityWorld();
		MinecraftServer server = world.getServer();
		world.spawnParticles(ParticleTypes.ANGRY_VILLAGER,
				castor.getX(), castor.getY() + 2, castor.getZ(), 1, 0, 0, 0, 0D);
		world.playSound(null, castor.getBlockPos(), SoundEvents.ENTITY_CREEPER_PRIMED, SoundCategory.MASTER, 0.75f, 1f);
		if (castor.hasStatusEffect(SSMStatusEffects.CREEPER_CHARGE)) {
			SSMUtil.executeCommand(server, "disguise @s as minecraft:creeper {Fuse:100,powered:1b,ignited:1b}",
					server.getCommandSource().withSilent().withEntity(castor));
		} else {
			SSMUtil.executeCommand(server, "disguise @s as minecraft:creeper {Fuse:100,ignited:1b}",
					server.getCommandSource().withSilent().withEntity(castor));
		}
		castor.addStatusEffect(new StatusEffectInstance(SSMStatusEffects.SUPERARMOR, 30, 0, false, false, false));
		castor.addStatusEffect(new StatusEffectInstance(SSMStatusEffects.HARD_CHANNELING, 30, 0, false, false, false));
		castor.addStatusEffect(new StatusEffectInstance(SSMStatusEffects.STOPPED, 30, 0, false, false, false));
		SSMScheduler.INSTANCE.submit(s -> {
			explode(castor);
		}, 30);

		setSkillCCooldown(castor);
	}

	public static void explode(LivingEntity castor) {
		SuperSmashMobsAPI sp = (SuperSmashMobsAPI) castor;
		ServerWorld world = (ServerWorld) castor.getEntityWorld();
		MinecraftServer server = world.getServer();
		if (castor.hasStatusEffect(SSMStatusEffects.CREEPER_CHARGE)) {
			world.spawnParticles(new DustParticleEffect(new Color(100, 200, 100).getRGB(), 0.5F),
					castor.getX(), castor.getY(), castor.getZ(), 70, 1D, 1D, 1D, 0D);
			world.spawnParticles(new DustParticleEffect(new Color(255, 255, 200).getRGB(), 0.5F),
					castor.getX(), castor.getY(), castor.getZ(), 70, 1D, 1D, 1D, 0D);
			world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER,
					castor.getX(), castor.getY(), castor.getZ(), 1, 0D, 0D, 0D, 0D);
			world.playSound(null, castor.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE.value(),
					SoundCategory.MASTER, 0.75f, 1f);
			var y = new SphereHitbox(server, castor, 5).getLivingEntities();
			y.stream().filter(victim -> victim != castor).forEach(victim -> {
				SSMUtil.applyDamage(castor, victim, KnockbackType.POSITIONAL, sp.getKit().AttackDamage * 5F, 0, 1);
			});
		} else {
			world.spawnParticles(new DustParticleEffect(new Color(100, 100, 100).getRGB(), 0.5F),
					castor.getX(), castor.getY(), castor.getZ(), 30, 0.5D, 0.5D, 0.5D, 0D);
			world.spawnParticles(new DustParticleEffect(new Color(100, 200, 100).getRGB(), 0.5F),
					castor.getX(), castor.getY(), castor.getZ(), 30, 0.5D, 0.5D, 0.5D, 0D);
			world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER,
					castor.getX(), castor.getY(), castor.getZ(), 1, 0D, 0D, 0D, 0D);
			world.playSound(null, castor.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE.value(),
					SoundCategory.MASTER, 0, 0.5f);
			var y = new SphereHitbox(server, castor, 4).getLivingEntities();
			y.stream().filter(victim -> victim != castor).forEach(victim -> {
				SSMUtil.applyDamage(castor, victim, KnockbackType.POSITIONAL, sp.getKit().AttackDamage * 3F, 0, 1);
			});
		}
		castor.removeStatusEffect(SSMStatusEffects.CREEPER_CHARGE);
		SSMUtil.executeCommand(server, "disguise @s as minecraft:creeper",
				server.getCommandSource().withSilent().withEntity(castor));
		castor.setVelocity(castor.getRotationVector().multiply(2.25));
		((EntityAccessor) castor).setVelocityDirty(true);
	}
}
