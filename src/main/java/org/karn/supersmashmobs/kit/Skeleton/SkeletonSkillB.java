package org.karn.supersmashmobs.kit.Skeleton;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.Items;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import org.karn.supersmashmobs.SuperSmashMobsAPI;
import org.karn.supersmashmobs.game.SSMScheduler;
import org.karn.supersmashmobs.kit.Skill;
import org.karn.supersmashmobs.mixin.accessor.EntityAccessor;
import org.karn.supersmashmobs.util.SSMUtil;

public class SkeletonSkillB extends Skill {
	public static final String skillID = "skeletonskill_b";
	public static final String skillName = "?¤ì¼ˆ?ˆí†¤ ?¤í‚¬B";
	public static final int cooldown = 200;
	public static final int speed = 4;

	public SkeletonSkillB() {
		super(skillID, skillName, cooldown);
	}

	@Override
	public void useSkill(LivingEntity castor) {
		if (!SSMUtil.ableToUseSkill(castor))
			return;
		SuperSmashMobsAPI sp = (SuperSmashMobsAPI) castor;
		if (sp.getSkillCooldown(1) > 0)
			return;

		ServerWorld world = (ServerWorld) castor.getEntityWorld();
		PersistentProjectileEntity proj = ProjectileUtil.createArrowProjectile(castor, Items.ARROW.getDefaultStack(),
				1F, Items.BOW.getDefaultStack());
		ProjectileEntity.spawn(proj, world, Items.ARROW.getDefaultStack());
		proj.pickupType = PersistentProjectileEntity.PickupPermission.DISALLOWED;
		proj.setCritical(true);
		proj.setDamage(sp.getKit().AttackDamage * 2.5);
		proj.setPosition(castor.getEyePos());
		proj.setVelocity(castor, castor.getPitch(), castor.getYaw(), 0.0F, 2.0F, 0.0F);
		world.playSound(null, castor.getX(), castor.getY(), castor.getZ(), SoundEvents.ENTITY_ARROW_SHOOT,
				castor.getSoundCategory(), 1F, 0.5F);

		checkGround(castor, proj);

		setSkillBCooldown(castor);
	}

	public static void checkGround(LivingEntity castor, ProjectileEntity proj) {
		if (!proj.isAlive() && proj.getY() > -45) {
			Vec3d v = new Vec3d(proj.getX() - castor.getX(), 1, proj.getZ() - castor.getZ()).normalize();
			castor.setVelocity(v.x * 1.5, 1, v.z * 1.5);
			((EntityAccessor) castor).setVelocityDirty(true);
			castor.getEntityWorld().playSound(null, castor.getX(), castor.getY(), castor.getZ(),
					SoundEvents.ENTITY_ARROW_HIT, castor.getSoundCategory(), 1F, 0.5F);
			proj.kill((ServerWorld) castor.getEntityWorld());
		} else {
			((ServerWorld) proj.getEntityWorld()).spawnParticles(
					new DustParticleEffect(Integer.parseInt("966223", 16), 1F), proj.getX(), proj.getY(), proj.getZ(),
					1, 0, 0, 0, 0);
			SSMScheduler.INSTANCE.submit(s -> {
				checkGround(castor, proj);
			}, 1);
		}
	}
}
