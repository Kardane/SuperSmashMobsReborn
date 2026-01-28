package org.karn.supersmashmobs.kit.Zombie;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import org.karn.supersmashmobs.SuperSmashMobsAPI;
import org.karn.supersmashmobs.game.KnockbackType;
import org.karn.supersmashmobs.game.SSMKnockback;
import org.karn.supersmashmobs.game.SSMScheduler;
import org.karn.supersmashmobs.hitbox.CyllinderHitbox;
import org.karn.supersmashmobs.kit.Skill;
import org.karn.supersmashmobs.registry.SSMAttributes;
import org.karn.supersmashmobs.registry.SSMStatusEffects;
import org.karn.supersmashmobs.util.SSMUtil;

import java.awt.*;

public class ZombieSkillA extends Skill {
	public static final String skillID = "zombieskill_a";
	public static final String skillName = "ì¢€ë¹??¤í‚¬A";
	public static final int cooldown = 50;

	public ZombieSkillA() {
		super(skillID, skillName, cooldown);
	}

	@Override
	public void useSkill(LivingEntity castor) {
		if (!SSMUtil.ableToUseSkill(castor))
			return;
		SuperSmashMobsAPI sp = (SuperSmashMobsAPI) castor;
		if (sp.getSkillCooldown(0) > 0)
			return;

		ServerWorld world = (ServerWorld) castor.getEntityWorld();
		world.playSound(null, castor.getBlockPos(), SoundEvents.ENTITY_ZOMBIE_HURT, SoundCategory.MASTER, 0.5f, 0.75f);
		castor.addStatusEffect(new StatusEffectInstance(SSMStatusEffects.SOFT_CHANNELING, 8, 19, false, false, false));

		Vec3d vec = SSMUtil.getRelativePosition(castor.getEyePos(), castor.getYaw(), castor.getPitch(), 2.5, 0, 0);
		world.spawnParticles(new DustParticleEffect(new Color(75, 150, 75).getRGB(), 0.7F),
				vec.getX(), vec.getY(), vec.getZ(), 50, 0.7D, 0.1D, 0.7D, 0D);
		var b = new CyllinderHitbox(world.getServer(), castor, 5, 3, 2, castor.getYaw(), 90);
		b.getLivingEntities().forEach(entity -> {
			float z = SSMUtil.applyDamage(castor, entity, KnockbackType.ATTACKER_FORWARD,
					sp.getKit().AttackDamage * 1.5f);
			world.playSound(null, entity.getBlockPos(), SoundEvents.ENTITY_GENERIC_EAT.value(), SoundCategory.MASTER,
					1.0f, 0.75f);
			world.playSound(null, entity.getBlockPos(), SoundEvents.ENTITY_PLAYER_BURP, SoundCategory.MASTER, 1.0f, 1f);
			castor.heal(z);
			((ServerWorld) entity.getEntityWorld()).spawnParticles(ParticleTypes.DAMAGE_INDICATOR, entity.getX(),
					entity.getY() + entity.getHeight() / 2, entity.getZ(), 10, 0.25D, 0.25D, 0.25D, 0D);
		});

		setSkillACooldown(castor);
	}
}
