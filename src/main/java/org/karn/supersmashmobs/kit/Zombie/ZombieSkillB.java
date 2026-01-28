package org.karn.supersmashmobs.kit.Zombie;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import org.karn.supersmashmobs.SuperSmashMobsAPI;
import org.karn.supersmashmobs.game.KnockbackType;
import org.karn.supersmashmobs.game.SSMScheduler;
import org.karn.supersmashmobs.hitbox.SphereHitbox;
import org.karn.supersmashmobs.kit.Skill;
import org.karn.supersmashmobs.mixin.accessor.EntityAccessor;
import org.karn.supersmashmobs.registry.SSMStatusEffects;
import org.karn.supersmashmobs.util.SSMUtil;

import java.awt.*;

public class ZombieSkillB extends Skill {
	public static final String skillID = "zombieskill_b";
	public static final String skillName = "ì¢€ë¹??¤í‚¬B";
	public static final int cooldown = 140;

	public ZombieSkillB() {
		super(skillID, skillName, cooldown);
	}

	@Override
	public void useSkill(LivingEntity castor) {
		if (!SSMUtil.ableToUseSkill(castor))
			return;
		SuperSmashMobsAPI sp = (SuperSmashMobsAPI) castor;
		if (sp.getSkillCooldown(1) > 0)
			return;

		castor.setVelocity(castor.getRotationVector().x, 1, castor.getRotationVector().z);
		((EntityAccessor) castor).setVelocityDirty(true);
		castor.getEntityWorld().playSound(null, castor.getBlockPos(), SoundEvents.ENTITY_ZOMBIE_HURT,
				SoundCategory.MASTER, 0.75f, 0.75f);
		((ServerWorld) castor.getEntityWorld()).spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
				castor.getX(), castor.getY(), castor.getZ(), 3, 0D, 0D, 0D, 0D);

		SSMScheduler.INSTANCE.submit(s -> {
			checkGround(castor);
		}, 1);

		setSkillBCooldown(castor);
	}

	public static void checkGround(LivingEntity castor) {
		ServerWorld world = (ServerWorld) castor.getEntityWorld();
		if (castor.isOnGround()) {
			SuperSmashMobsAPI sp = (SuperSmashMobsAPI) castor;
			var z = new SphereHitbox(world.getServer(), castor, 4).getLivingEntities();
			z.forEach(entity -> {
				SSMUtil.applyDamage(castor, entity, KnockbackType.POSITIONAL, sp.getKit().AttackDamage * 2F);

			});
			world.playSound(null, castor.getBlockPos(), SoundEvents.ENTITY_ZOMBIE_ATTACK_WOODEN_DOOR,
					SoundCategory.MASTER, 1f, 1f);
			var y = world.getBlockState(castor.getBlockPos().down());
			world.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK_CRUMBLE, y), castor.getX(),
					castor.getY() + 0.5, castor.getZ(),
					100, 1.5D, 0.2D, 1.5D, 0D);
		} else {
			world.spawnParticles(new DustParticleEffect(new Color(75, 150, 75).getRGB(), 2F),
					castor.getX(), castor.getY(), castor.getZ(), 1, 0D, 0D, 0D, 0D);
			SSMScheduler.INSTANCE.submit(s -> {
				checkGround(castor);
			}, 1);
		}
	}
}
