package org.karn.supersmashmobs.registry;

import net.minecraft.registry.Registry;
import org.karn.supersmashmobs.kit.Kit;
import org.karn.supersmashmobs.kit.None.NoneKit;
import org.karn.supersmashmobs.kit.Skill;

import static org.karn.supersmashmobs.SuperSmashMobs.MODID;

public class SSMJobRegistryUtil {

    public static void registerSkill(String id, Skill skill) {
        Registry.register(SSMRegistries.SKILL, MODID +":" +id, skill);
    }

    public static void registerJob(String id, Kit kit) {
        Registry.register(SSMRegistries.KIT, MODID +":" +id, kit);
    }

    public static void registerKits() {
        NoneKit.register();
    }
}
