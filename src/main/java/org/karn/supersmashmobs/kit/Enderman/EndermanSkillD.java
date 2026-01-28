package org.karn.supersmashmobs.kit.Enderman;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import org.karn.supersmashmobs.SuperSmashMobsAPI;
import org.karn.supersmashmobs.game.SSMScheduler;
import org.karn.supersmashmobs.kit.Skill;
import org.karn.supersmashmobs.mixin.accessor.EntityAccessor;
import org.karn.supersmashmobs.registry.SSMStatusEffects;
import org.karn.supersmashmobs.util.SSMUtil;

public class EndermanSkillD extends Skill {
	public static final String skillID = "endermanskill_d";
	public static final String skillName = "?”ë”ë§??¤í‚¬D";
	public static final int cooldown = 500;

	public EndermanSkillD() {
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
		SSMUtil.executeCommand(server, "hud popup show all enderman_smash");
		SSMUtil.executeCommand(server,
				"execute as @a at @s run playsound supersmashmobs:finalsmash master @s ~ ~ ~ 0.5 1.0");
		castor.addStatusEffect(new StatusEffectInstance(SSMStatusEffects.SUPERARMOR, 100, 0, false, false, false));
		castor.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 100, 0, false, false, false));
		castor.addStatusEffect(new StatusEffectInstance(SSMStatusEffects.HARD_CHANNELING, 19, 0, false, false, false));
		castor.addStatusEffect(new StatusEffectInstance(SSMStatusEffects.STOPPED, 19, 0, false, false, false));
		SSMUtil.playSoundToAll(server, SoundEvents.ENTITY_ENDERMAN_SCREAM, SoundCategory.MASTER, 1F, 1F);

		SSMScheduler.INSTANCE.submit(s -> {
			jump(castor);
		}, 20);
		SSMScheduler.INSTANCE.submit(s -> {
			rideDragon(castor);
		}, 40);

		setSkillDCooldown(castor);
		sp.setSmashGauge(0);
	}

	public void jump(LivingEntity castor) {
		ServerWorld world = (ServerWorld) castor.getEntityWorld();
		MinecraftServer server = world.getServer();
		castor.setVelocity(0, 3, 0);
		((EntityAccessor) castor).setVelocityDirty(true);
		world.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
				castor.getX(), castor.getY(), castor.getZ(), 50, 1D, 0D, 1D, 0.1D);
		SSMUtil.playSoundToAll(server, SoundEvents.ENTITY_BAT_TAKEOFF, SoundCategory.MASTER, 1F, 0.5F);
	}

	public void rideDragon(LivingEntity castor) {
		SuperSmashMobsAPI sp = (SuperSmashMobsAPI) castor;
		ServerWorld world = (ServerWorld) castor.getEntityWorld();
		MinecraftServer server = world.getServer();
		var z = new EnderDragonEntity(EntityType.ENDER_DRAGON, world);
		SSMUtil.teleport(z, new Vec3d(castor.getX(), castor.getY(), castor.getZ()), castor.getYaw() + 180,
				castor.getPitch());
		z.setInvulnerable(true);
		z.addCommandTag(castor.getUuidAsString());
		server.getScoreboard().addScoreHolderToTeam(z.getNameForScoreboard(),
				server.getScoreboard().getTeam(castor.getUuidAsString()));
		server.getScoreboard().addScoreHolderToTeam(castor.getNameForScoreboard(),
				server.getScoreboard().getTeam(castor.getUuidAsString()));

		world.spawnEntity(z);
		castor.startRiding(z);
		world.spawnParticles(ParticleTypes.EXPLOSION,
				castor.getX(), castor.getY(), castor.getZ(), 50, 3D, 3D, 3D, 0D);
		SSMUtil.playSoundToAll(server, SoundEvents.ENTITY_ENDER_DRAGON_GROWL, SoundCategory.MASTER, 1F, 1F);

		sp.setSkillCooldown(0, 400);
		sp.setSkillCooldown(1, 400);
		sp.setSkillCooldown(2, 400);
		sp.setSkillCooldown(3, 800);

		for (var i = 0; i < 400; i++) {
			SSMScheduler.INSTANCE.submit(s -> {
				((ServerWorld) castor.getEntityWorld()).spawnParticles(ParticleTypes.REVERSE_PORTAL,
						castor.getX(), castor.getY(), castor.getZ(), 10, 3D, 3D, 3D, 0D);
				castor.startRiding(z);
				SSMUtil.teleport(z,
						SSMUtil.getRelativePosition(new Vec3d(z.getX(), z.getY(), z.getZ()), castor.getYaw(),
								castor.getPitch(), 1, 0, 0),
						castor.getYaw() + 180, castor.getPitch());
			}, i);
		}

		SSMScheduler.INSTANCE.submit(s -> {
			castor.setVelocity(0, 2, 0);
			((EntityAccessor) castor).setVelocityDirty(true);
			sp.setCanJump(true);
			SSMUtil.playSoundToAll(castor.getEntityWorld().getServer(), SoundEvents.ENTITY_ENDER_DRAGON_HURT,
					SoundCategory.MASTER, 1F, 1F);
			z.kill((ServerWorld) z.getEntityWorld());
		}, 400);
	}
}
