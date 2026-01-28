package org.karn.supersmashmobs.kit.Skeleton;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.decoration.DisplayEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.Items;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.karn.supersmashmobs.SuperSmashMobsAPI;
import org.karn.supersmashmobs.game.KnockbackType;
import org.karn.supersmashmobs.game.SSMKnockback;
import org.karn.supersmashmobs.game.SSMScheduler;
import org.karn.supersmashmobs.kit.Skill;
import org.karn.supersmashmobs.registry.SSMAttributes;
import org.karn.supersmashmobs.registry.SSMKitRegistryUtil;
import org.karn.supersmashmobs.registry.SSMStatusEffects;
import org.karn.supersmashmobs.util.SSMUtil;

import java.awt.*;
import java.util.List;
import java.util.TimerTask;
import java.util.function.Consumer;

import static org.karn.supersmashmobs.SuperSmashMobs.SSMTimer;

public class SkeletonSkillA extends Skill {
	public static final String skillID = "skeletonskill_a";
	public static final String skillName = "?¤ì¼ˆ?ˆí†¤ ?¤í‚¬A";
	public static final int cooldown = 90;
	public static final int range = 8;
	public static final int speed = 4;
	public static final int step = 4;

	public SkeletonSkillA() {
		super(skillID, skillName, cooldown);
	}

	@Override
	public void useSkill(LivingEntity castor) {
		if (!SSMUtil.ableToUseSkill(castor))
			return;
		SuperSmashMobsAPI sp = (SuperSmashMobsAPI) castor;
		if (sp.getSkillCooldown(0) > 0)
			return;

		castor.addStatusEffect(new StatusEffectInstance(SSMStatusEffects.SOFT_CHANNELING, 10, 14, false, false, false));
		int z = 0;
		while (z < 3) {
			SSMScheduler.INSTANCE.submit(server -> {
				if (SSMUtil.ableToUseSkill(castor))
					shootArrow(castor);
			}, z * 3 + 4);
			z++;
		}
		setSkillACooldown(castor);
	}

	public void shootArrow(LivingEntity castor) {
		ServerWorld world = (ServerWorld) castor.getEntityWorld();
		PersistentProjectileEntity proj = ProjectileUtil.createArrowProjectile(castor, Items.ARROW.getDefaultStack(),
				1F, Items.BOW.getDefaultStack());
		ProjectileEntity.spawn(proj, world, Items.ARROW.getDefaultStack());
		proj.pickupType = PersistentProjectileEntity.PickupPermission.DISALLOWED;
		proj.setPosition(castor.getEyePos());
		proj.setVelocity(castor, castor.getPitch(), castor.getYaw(), 0.0F, 2.0F, 0.0F);
		world.playSound(null, castor.getX(), castor.getY(), castor.getZ(), SoundEvents.ENTITY_ARROW_SHOOT,
				castor.getSoundCategory(), 0.5F, 1.25F);
	}
}
