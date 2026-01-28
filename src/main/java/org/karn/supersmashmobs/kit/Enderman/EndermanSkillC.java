package org.karn.supersmashmobs.kit.Enderman;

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

public class EndermanSkillC extends Skill {
	public static final String skillID = "endermanskill_c";
	public static final String skillName = "?”ë”ë§??¤í‚¬C";
	public static final int cooldown = 300;

	public EndermanSkillC() {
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
		world.spawnParticles(ParticleTypes.ANGRY_VILLAGER,
				castor.getX(), castor.getY() + 3, castor.getZ(), 1, 0D, 0D, 0D, 0D);
		castor.addStatusEffect(new StatusEffectInstance(SSMStatusEffects.ENDERMAN_ANGRY, 140, 0, false, false, false));
		world.playSound(null, castor.getBlockPos(), SoundEvents.ENTITY_ENDERMAN_SCREAM, SoundCategory.MASTER, 0.75f,
				1f);
		sp.setSkillCooldown(0, 0);
		sp.setSkillCooldown(1, 0);
		setSkillCCooldown(castor);
	}
}
