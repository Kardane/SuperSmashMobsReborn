package org.karn.supersmashmobs;

import net.minecraft.util.math.Vec3d;
import org.karn.supersmashmobs.kit.Kit;

public interface SuperSmashMobsAPI {
	int getAfkTimer();

	void setAfkTimer(int timer);

	int getSkillCooldown(int slot);

	void setSkillCooldown(int slot, int cooldown);

	int getAttackCooldown();

	void setAttackCooldown(int cooldown);

	int getSmashGauge();

	void setSmashGauge(int gauge);

	int getLife();

	void setLife(int life);

	double getKnockbackValue();

	void setKnockbackValue(double value);

	boolean canJump();

	void setCanJump(boolean canJump);

	Kit getKit();

	boolean hasKit();

	void setKit(Kit kit);
}
