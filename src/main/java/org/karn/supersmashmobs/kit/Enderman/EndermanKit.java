package org.karn.supersmashmobs.kit.Enderman;

import net.minecraft.entity.EntityType;
import org.karn.supersmashmobs.kit.Creeper.*;
import org.karn.supersmashmobs.kit.Kit;
import org.karn.supersmashmobs.kit.Skill;
import org.karn.supersmashmobs.registry.SSMKitRegistryUtil;

public class EndermanKit extends Kit {
    public static final EntityType disguiseType = EntityType.ENDERMAN;
    public static final String JOBID = "enderman";
    public static final String displayName = "엔더맨";

    public static final int HEALTH = 160;
    public static final int HEALTHREGEN = 4;
    public static final int KNOCKBACKMULTIPLIER = 110;
    public static final int ATTACKSPEED = 6;
    public static final Float ATTACKDAMAGE = 5.5f;
    public static final Float SPEED = 0.12f;
    public static final Float Scale = 1.7f;

    public static final Skill skillA = new EndermanSkillA();
    public static final Skill skillB = new EndermanSkillB();
    public static final Skill skillC = new EndermanSkillC();
    public static final Skill skillD = new EndermanSkillD();

    public static final int SMASHGAUGE = (int) (ATTACKDAMAGE*130);

    public EndermanKit() {
        super(disguiseType, JOBID,
                HEALTH, HEALTHREGEN, KNOCKBACKMULTIPLIER, ATTACKSPEED, ATTACKDAMAGE, Scale, SPEED,
                skillA, skillB, skillC, skillD, SMASHGAUGE);
    }

    public static void register() {
        SSMKitRegistryUtil.registerJob(JOBID, new EndermanKit());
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
