package org.karn.supersmashmobs.registry;

import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.minecraft.registry.Registry;
import org.karn.supersmashmobs.kit.Kit;
import org.karn.supersmashmobs.kit.Skill;

public class SSMRegistries {
    public static final Registry<Kit> KIT = FabricRegistryBuilder.createSimple(SSMRegistryKeys.KIT).buildAndRegister();
    public static final Registry<Skill> SKILL = FabricRegistryBuilder.createSimple(SSMRegistryKeys.SKILL).buildAndRegister();

    public static void register() {}
}
