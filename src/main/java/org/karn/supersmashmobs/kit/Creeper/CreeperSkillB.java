package org.karn.supersmashmobs.kit.Creeper;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import org.karn.supersmashmobs.SuperSmashMobsAPI;
import org.karn.supersmashmobs.kit.Skill;
import org.karn.supersmashmobs.registry.SSMStatusEffects;
import org.karn.supersmashmobs.util.SSMUtil;

import java.awt.*;

public class CreeperSkillB extends Skill {
	public static final String skillID = "creeperskill_b";
	public static final String skillName = "?¬ë¦¬???¤í‚¬B";
	public static final int cooldown = 260;

	public CreeperSkillB() {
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
		world.spawnParticles(new DustParticleEffect(new Color(160, 160, 255).getRGB(), 0.5F),
				castor.getX(), castor.getY() + 1, castor.getZ(), 50, 0.5D, 0.5D, 0.5D, 0D);
		world.spawnParticles(ParticleTypes.END_ROD,
				castor.getX(), castor.getY() + 1, castor.getZ(), 10, 0.5D, 0.5D, 0.5D, 0D);
		castor.addStatusEffect(new StatusEffectInstance(SSMStatusEffects.CREEPER_CHARGE, 100, 0, false, false, false));
		world.playSound(null, castor.getBlockPos(), SoundEvents.ENTITY_CREEPER_HURT, SoundCategory.MASTER, 0.75f,
				0.75f);
		sp.setSkillCooldown(0, 0);
		sp.setSkillCooldown(2, 0);
		setSkillBCooldown(castor);
	}
}
