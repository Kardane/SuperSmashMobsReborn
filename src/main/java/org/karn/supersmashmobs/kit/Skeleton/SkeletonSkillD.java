package org.karn.supersmashmobs.kit.Skeleton;

import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.decoration.DisplayEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.Items;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.karn.supersmashmobs.SuperSmashMobsAPI;
import org.karn.supersmashmobs.game.KnockbackType;
import org.karn.supersmashmobs.game.SSMKnockback;
import org.karn.supersmashmobs.game.SSMScheduler;
import org.karn.supersmashmobs.kit.Skill;
import org.karn.supersmashmobs.registry.SSMAttributes;
import org.karn.supersmashmobs.registry.SSMKitRegistryUtil;
import org.karn.supersmashmobs.registry.SSMSounds;
import org.karn.supersmashmobs.registry.SSMStatusEffects;
import org.karn.supersmashmobs.util.SSMUtil;

import java.awt.*;
import java.util.List;

public class SkeletonSkillD extends Skill {
	public static final String skillID = "skeletonskill_d";
	public static final String skillName = "?¤ì¼ˆ?ˆí†¤ ?¤í‚¬D";
	public static final int cooldown = 300;

	public SkeletonSkillD() {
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

		MinecraftServer server = castor.getEntityWorld().getServer();
		SSMUtil.useSmashSkill(castor);
		SSMUtil.executeCommand(server, "hud popup show all skeleton_smash");
		SSMUtil.executeCommand(server,
				"execute as @a at @s run playsound supersmashmobs:finalsmash master @s ~ ~ ~ 0.5 1.0");

		castor.addStatusEffect(new StatusEffectInstance(SSMStatusEffects.SUPERARMOR, 100, 0, false, false, false));
		// castor.addStatusEffect(new
		// StatusEffectInstance(SSMStatusEffects.HARD_CHANNELING, 20,
		// 14,false,false,false));
		// castor.addStatusEffect(new
		// StatusEffectInstance(SSMStatusEffects.SOFT_CHANNELING, 120,
		// 4,false,false,false));
		int z = 0;
		while (z < 50) {
			SSMScheduler.INSTANCE.submit(s -> {
				if (SSMUtil.ableToUseSkill(castor))
					shootArrow(castor);
			}, z * 2 + 4);
			SSMScheduler.INSTANCE.submit(s -> {
				if (SSMUtil.ableToUseSkill(castor))
					shootArrow(castor);
			}, z * 2 + 4);
			z++;
		}

		setSkillDCooldown(castor);
		sp.setSmashGauge(0);
	}

	public void shootArrow(LivingEntity castor) {
		ServerWorld world = (ServerWorld) castor.getEntityWorld();
		PersistentProjectileEntity proj = ProjectileUtil.createArrowProjectile(castor, Items.ARROW.getDefaultStack(),
				1F, Items.BOW.getDefaultStack());
		ProjectileEntity.spawn(proj, world, Items.ARROW.getDefaultStack());
		proj.pickupType = PersistentProjectileEntity.PickupPermission.DISALLOWED;
		proj.setPosition(
				castor.getEyePos().add((Math.random() - 0.5), -0.25 + (Math.random() - 0.5), (Math.random() - 0.5)));
		proj.setVelocity(castor, castor.getPitch(), castor.getYaw(), 0.0F, 2.0F, 0.0F);
		world.playSound(null, castor.getX(), castor.getY(), castor.getZ(), SoundEvents.ENTITY_ARROW_SHOOT,
				castor.getSoundCategory(), 0.5F, 0.75F);
		world.playSound(null, castor.getX(), castor.getY(), castor.getZ(), SoundEvents.ENTITY_SKELETON_HURT,
				castor.getSoundCategory(), 0.5F, 2F);
	}

	@Override
	public boolean isSmashSkill() {
		return true;
	}
}
