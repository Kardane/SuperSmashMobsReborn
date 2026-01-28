package org.karn.supersmashmobs.kit.Enderman;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.network.packet.s2c.play.PositionFlag;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import org.karn.supersmashmobs.SuperSmashMobsAPI;
import org.karn.supersmashmobs.kit.Skill;
import org.karn.supersmashmobs.registry.SSMStatusEffects;
import org.karn.supersmashmobs.util.SSMUtil;

import java.util.EnumSet;
import java.util.Set;

public class EndermanSkillB extends Skill {
	public static final String skillID = "endermanskill_b";
	public static final String skillName = "?”ë”ë§??¤í‚¬B";
	public static final int cooldown = 160;

	public EndermanSkillB() {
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
		var ray = castor.raycast(16, 1, false);
		world.spawnParticles(ParticleTypes.PORTAL,
				castor.getX(), castor.getY(), castor.getZ(), 50, 0.5D, 0.5D, 0.5D, 0D);
		castor.teleport(world, ray.getPos().x, ray.getPos().y, ray.getPos().z, EnumSet.noneOf(PositionFlag.class),
				castor.getYaw(), castor.getPitch(), false);
		world.spawnParticles(ParticleTypes.REVERSE_PORTAL,
				castor.getX(), castor.getY(), castor.getZ(), 50, 0.5D, 0.5D, 0.5D, 0D);
		world.playSound(null, castor.getBlockPos(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.MASTER, 0.75f,
				1f);

		setSkillBCooldown(castor);
	}
}
