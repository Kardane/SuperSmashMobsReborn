package org.karn.supersmashmobs.kit.Creeper;

import net.minecraft.entity.EntityType;
import org.karn.supersmashmobs.kit.Kit;
import org.karn.supersmashmobs.kit.Skill;
import org.karn.supersmashmobs.kit.Zombie.*;
import org.karn.supersmashmobs.registry.SSMKitRegistryUtil;

public class CreeperKit extends Kit {
    public static final EntityType disguiseType = EntityType.CREEPER;
    public static final String JOBID = "creeper";
    public static final String displayName = "크리퍼";

    public static final int HEALTH = 160;
    public static final int HEALTHREGEN = 2;
    public static final int KNOCKBACKMULTIPLIER = 100;
    public static final int ATTACKSPEED = 10;
    public static final Float ATTACKDAMAGE = 3f;
    public static final Float SPEED = 0.1f;

    public static final Skill skillA = new CreeperSkillA();
    public static final Skill skillB = new CreeperSkillB();
    public static final Skill skillC = new CreeperSkillC();
    public static final Skill skillD = new CreeperSkillD();

    public static final int SMASHGAUGE = (int) (ATTACKDAMAGE*130);

    public CreeperKit() {
        super(disguiseType, JOBID,
                HEALTH, HEALTHREGEN, KNOCKBACKMULTIPLIER, ATTACKSPEED, ATTACKDAMAGE, SPEED,
                skillA, skillB, skillC, skillD, SMASHGAUGE);
    }

    public static void register() {
        SSMKitRegistryUtil.registerJob(JOBID, new CreeperKit());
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
