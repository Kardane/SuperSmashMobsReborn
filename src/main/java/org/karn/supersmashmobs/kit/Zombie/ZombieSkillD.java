package org.karn.supersmashmobs.kit.Zombie;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import org.karn.supersmashmobs.SuperSmashMobsAPI;
import org.karn.supersmashmobs.game.SSMScheduler;
import org.karn.supersmashmobs.kit.Skill;
import org.karn.supersmashmobs.registry.SSMStatusEffects;
import org.karn.supersmashmobs.util.SSMMessage;
import org.karn.supersmashmobs.util.SSMUtil;

public class ZombieSkillD extends Skill {
	public static final String skillID = "zombieskill_d";
	public static final String skillName = "ì¢€ë¹??¤í‚¬D";
	public static final int cooldown = 1200;

	public ZombieSkillD() {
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
		SSMUtil.executeCommand(server, "hud popup show all zombie_smash");
		SSMUtil.executeCommand(server,
				"execute as @a at @s run playsound supersmashmobs:finalsmash master @s ~ ~ ~ 0.5 1.0");

		castor.addStatusEffect(new StatusEffectInstance(SSMStatusEffects.SUPERARMOR, 100, 0, false, false, false));

		for (int i = 0; i < 50; i++) {
			int finalI = i;
			SSMScheduler.INSTANCE.submit(s -> {
				summonZombie(castor, finalI);
			}, i * 8);
		}
		SSMUtil.executeCommand(server, "time set 13000t");

		setSkillDCooldown(castor);
		sp.setSmashGauge(0);
	}

	public void summonZombie(LivingEntity castor, int i) {
		MinecraftServer server = castor.getEntityWorld().getServer();
		SSMMessage.sendPersonal((ServerPlayerEntity) castor, Text.of("ì¢€ë¹„ë? ?Œí™˜?©ë‹ˆ?? (" + (i + 1) + "/50)"), true);
		SSMUtil.executeCommand(server, "summon zombie 0 -10 0 {Tags:[\"" + i + "\",\"prop\"],Team:\""
				+ castor.getUuidAsString()
				+ "\",Health:0.001f,PersistenceRequired:1b,attributes:[{id:\"minecraft:follow_range\",base:64},{id:\"minecraft:movement_speed\",base:0.2},{id:\"minecraft:spawn_reinforcements\",base:0}]}");
		SSMUtil.executeCommand(server,
				"execute positioned 0 -10 0 run spreadplayers 0 0 30 100 false @n[type=minecraft:zombie,tag=" + i
						+ ",team=" + castor.getUuidAsString() + "]");
		SSMScheduler.INSTANCE.submit(s -> {
			SSMUtil.executeCommand(castor.getEntityWorld().getServer(),
					"kill @n[type=minecraft:zombie,tag=" + i + ",team=" + castor.getUuidAsString() + "]");
		}, 1000);
	}
}
