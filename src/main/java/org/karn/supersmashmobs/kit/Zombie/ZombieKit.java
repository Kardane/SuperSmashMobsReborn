package org.karn.supersmashmobs.kit.Zombie;

import net.minecraft.entity.EntityType;
import org.karn.supersmashmobs.kit.Kit;
import org.karn.supersmashmobs.kit.Skeleton.*;
import org.karn.supersmashmobs.kit.Skill;
import org.karn.supersmashmobs.registry.SSMKitRegistryUtil;

public class ZombieKit extends Kit {
    public static final EntityType disguiseType = EntityType.ZOMBIE;
    public static final String JOBID = "zombie";
    public static final String displayName = "좀비";

    public static final int HEALTH = 150;
    public static final int HEALTHREGEN = 5;
    public static final int KNOCKBACKMULTIPLIER = 105;
    public static final int ATTACKSPEED = 8;
    public static final Float ATTACKDAMAGE = 4f;
    public static final Float SPEED = 0.115f;

    public static final Skill skillA = new ZombieSkillA();
    public static final Skill skillB = new ZombieSkillB();
    public static final Skill skillC = new ZombieSkillC();
    public static final Skill skillD = new ZombieSkillD();

    public static final int SMASHGAUGE = (int) (ATTACKDAMAGE*130);

    public ZombieKit() {
        super(disguiseType, JOBID,
                HEALTH, HEALTHREGEN, KNOCKBACKMULTIPLIER, ATTACKSPEED, ATTACKDAMAGE, SPEED,
                skillA, skillB, skillC, skillD, SMASHGAUGE);
    }

    public static void register() {
        SSMKitRegistryUtil.registerJob(JOBID, new ZombieKit());
        SSMKitRegistryUtil.registerSkill(skillA.skillID, skillA);
        SSMKitRegistryUtil.registerSkill(skillB.skillID, skillB);
        SSMKitRegistryUtil.registerSkill(skillC.skillID, skillC);
        SSMKitRegistryUtil.registerSkill(skillD.skillID, skillD);
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }
}
