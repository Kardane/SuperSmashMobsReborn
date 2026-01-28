package org.karn.supersmashmobs.kit.None;

import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;
import org.karn.supersmashmobs.kit.Skill;
import org.karn.supersmashmobs.registry.SSMKitRegistryUtil;
import org.karn.supersmashmobs.util.SSMMessage;

public class NoneSkill extends Skill {
    public static final String skillID = "none";
    public static final String skillName = "NoneSkill";
    public static final int cooldown = 0;

    public NoneSkill() {
        super(skillID, skillName, cooldown);
    }

    @Override
    public void useSkill(LivingEntity castor) {
        //System.out.println("NoneSkill used by " + castor);
        //SSMMessage.sendAll(castor.getServer(), Text.of("NoneSkill used"));
    }

    public static void register() {
        SSMKitRegistryUtil.registerSkill(skillID, new NoneSkill());
    }
}
