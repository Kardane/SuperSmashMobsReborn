package org.karn.supersmashmobs.kit.None;

import net.minecraft.entity.EntityType;
import org.karn.supersmashmobs.kit.Kit;
import org.karn.supersmashmobs.kit.Skill;
import org.karn.supersmashmobs.registry.SSMKitRegistryUtil;

public class NoneKit extends Kit {
    public static final EntityType disguiseType = EntityType.PLAYER;
    public static final String JOBID = "none";
    public static final String displayName = "무능력";

    public static final int HEALTH = 100;
    public static final int HEALTHREGEN = 1;
    public static final int KNOCKBACKMULTIPLIER = 100;
    public static final int ATTACKSPEED = 20;
    public static final Float ATTACKDAMAGE = 1f;
    public static final Float SPEED = 0.1f;

    public static final Skill skillA = new NoneSkill();

    public static final int SMASHGAUGE = 100;

    public NoneKit() {
        super(disguiseType, JOBID,
                HEALTH, HEALTHREGEN, KNOCKBACKMULTIPLIER, ATTACKSPEED, ATTACKDAMAGE, SPEED
                , skillA, skillA, skillA, skillA, SMASHGAUGE);
    }

    public static void register() {
        SSMKitRegistryUtil.registerJob(JOBID, new NoneKit());
        SSMKitRegistryUtil.registerSkill(skillA.skillID, skillA);
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }
}
