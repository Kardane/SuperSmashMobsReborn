package org.karn.supersmashmobs.kit.Creeper;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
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
import org.karn.supersmashmobs.registry.SSMStatusEffects;
import org.karn.supersmashmobs.util.SSMUtil;

import java.awt.*;

public class CreeperSkillD extends Skill {
	public static final String skillID = "creeperskill_d";
	public static final String skillName = "?¬ë¦¬???¤í‚¬D";
	public static final int cooldown = 200;

	public CreeperSkillD() {
		super(skillID, skillName, cooldown);
	}

	@Override
	public void useSkill(LivingEntity castor) {
		SuperSmashMobsAPI sp = (SuperSmashMobsAPI) castor;
		if (!SSMUtil.ableToUseSkill(castor))
			return;
		if (sp.getSkillCooldown(3) > 0)
			return;
		if (sp.getSmashGauge() < sp.getKit().getMaxSmashGauge())
			return;

		ServerWorld world = (ServerWorld) castor.getEntityWorld();
		MinecraftServer server = world.getServer();

		SSMUtil.useSmashSkill(castor);
		SSMUtil.executeCommand(server, "hud popup show all creeper_smash");
		SSMUtil.executeCommand(server,
				"execute as @a at @s run playsound supersmashmobs:finalsmash master @s ~ ~ ~ 0.5 1.0");

		castor.addStatusEffect(new StatusEffectInstance(SSMStatusEffects.SUPERARMOR, 100, 0, false, false, false));
		castor.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 100, 0, false, false, false));
		castor.addStatusEffect(new StatusEffectInstance(SSMStatusEffects.HARD_CHANNELING, 100, 0, false, false, false));
		castor.addStatusEffect(new StatusEffectInstance(SSMStatusEffects.STOPPED, 100, 0, false, false, false));
		SSMUtil.playSoundToAll(server, SoundEvents.ENTITY_CREEPER_PRIMED, SoundCategory.MASTER, 1F, 1F);
		SSMUtil.executeCommand(server, "disguise @s as minecraft:creeper {Fuse:120,ignited:1b}",
				server.getCommandSource().withSilent().withEntity(castor));
		for (int i = 0; i < 5; i++) {
			int finalI = i;
			SSMScheduler.INSTANCE.submit(s -> {
				ServerWorld w = (ServerWorld) castor.getEntityWorld();
				MinecraftServer sv = w.getServer();
				w.spawnParticles(new DustParticleEffect(new Color(100, 200, 100).getRGB(), 3F),
						true, true, castor.getX(), castor.getY(), castor.getZ(), 300, 10D, 10D, 10D, 0D);
				w.spawnParticles(new DustParticleEffect(new Color(255, 255, 200).getRGB(), 0.5F),
						true, true, castor.getX(), castor.getY(), castor.getZ(), 300, 10D, 10D, 10D, 0D);
				SSMUtil.playSoundToAll(sv, SoundEvents.ENTITY_CREEPER_PRIMED, SoundCategory.MASTER, 1F,
						2 - finalI * 0.3F);
				SSMUtil.playSoundToAll(sv, SoundEvents.ENTITY_CREEPER_HURT, SoundCategory.MASTER, 1F,
						2 - finalI * 0.3F);
			}, i * 20);
		}
		SSMScheduler.INSTANCE.submit(s -> {
			explode(castor);
		}, 100);

		setSkillDCooldown(castor);
		sp.setSmashGauge(0);
	}

	public static void explode(LivingEntity castor) {
		SuperSmashMobsAPI sp = (SuperSmashMobsAPI) castor;
		ServerWorld world = (ServerWorld) castor.getEntityWorld();
		MinecraftServer server = world.getServer();
		world.spawnParticles(new DustParticleEffect(new Color(100, 200, 100).getRGB(), 3F),
				true, true, castor.getX(), castor.getY(), castor.getZ(), 300, 10D, 10D, 10D, 0D);
		world.spawnParticles(new DustParticleEffect(new Color(100, 100, 100).getRGB(), 0.5F),
				true, true, castor.getX(), castor.getY(), castor.getZ(), 300, 10D, 10D, 10D, 0D);
		world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER,
				true, true, castor.getX(), castor.getY(), castor.getZ(), 60, 12D, 12D, 12D, 0D);
		SSMUtil.playSoundToAll(server, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.MASTER, 1F, 1F);
		var y = new SphereHitbox(server, castor, 25).getLivingEntities();
		y.stream().filter(victim -> victim != castor).forEach(victim -> {
			SSMUtil.applyDamage(castor, victim, KnockbackType.POSITIONAL, sp.getKit().AttackDamage * 15F, 0, 4);
		});
		SSMUtil.executeCommand(server, "disguise @s as minecraft:creeper",
				server.getCommandSource().withSilent().withEntity(castor));
	}
}
