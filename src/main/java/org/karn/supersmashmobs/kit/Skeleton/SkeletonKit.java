package org.karn.supersmashmobs.kit.Skeleton;

import net.minecraft.entity.EntityType;
import org.karn.supersmashmobs.kit.Kit;
import org.karn.supersmashmobs.kit.None.NoneKit;
import org.karn.supersmashmobs.kit.Skill;
import org.karn.supersmashmobs.registry.SSMKitRegistryUtil;

public class SkeletonKit extends Kit {
    public static final EntityType disguiseType = EntityType.SKELETON;
    public static final String JOBID = "skeleton";
    public static final String displayName = "스켈레톤";

    public static final int HEALTH = 130;
    public static final int HEALTHREGEN = 2;
    public static final int KNOCKBACKMULTIPLIER = 97;
    public static final int ATTACKSPEED = 10;
    public static final Float ATTACKDAMAGE = 3f;
    public static final Float SPEED = 0.1f;

    public static final Skill skillA = new SkeletonSkillA();
    public static final Skill skillB = new SkeletonSkillB();
    public static final Skill skillC = new SkeletonSkillC();
    public static final Skill skillD = new SkeletonSkillD();

    public static final int SMASHGAUGE = (int) (ATTACKDAMAGE*150);

    public SkeletonKit() {
        super(disguiseType, JOBID,
                HEALTH, HEALTHREGEN, KNOCKBACKMULTIPLIER, ATTACKSPEED, ATTACKDAMAGE, SPEED,
                skillA, skillB, skillC, skillD, SMASHGAUGE);
    }

    public static void register() {
        SSMKitRegistryUtil.registerJob(JOBID, new SkeletonKit());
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
