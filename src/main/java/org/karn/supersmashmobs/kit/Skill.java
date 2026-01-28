package org.karn.supersmashmobs.kit;

import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.world.World;
import org.karn.supersmashmobs.SuperSmashMobsAPI;

public abstract class Skill {
	public String skillID;
	public String skillName;
	public int cooldown;

	public Skill(String skillID, String skillName, int cooldown) {
		this.skillID = skillID;
		this.skillName = skillName;
		this.cooldown = cooldown;
	}

	public boolean isSmashSkill() {
		return false;
	}

	public void setSkillACooldown(LivingEntity castor) {
		if (castor instanceof ServerPlayerEntity) {
			((SuperSmashMobsAPI) castor).setSkillCooldown(0, cooldown);
		}
	}

	public void setSkillBCooldown(LivingEntity castor) {
		if (castor instanceof ServerPlayerEntity) {
			((SuperSmashMobsAPI) castor).setSkillCooldown(1, cooldown);
		}
	}

	public void setSkillCCooldown(LivingEntity castor) {
		if (castor instanceof ServerPlayerEntity) {
			((SuperSmashMobsAPI) castor).setSkillCooldown(2, cooldown);
		}
	}

	public void setSkillDCooldown(LivingEntity castor) {
		if (castor instanceof ServerPlayerEntity) {
			((SuperSmashMobsAPI) castor).setSkillCooldown(3, cooldown);
		}
	}

	public abstract void useSkill(LivingEntity castor);
}
