package org.karn.supersmashmobs.registry;

import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;
import org.karn.supersmashmobs.kit.Kit;
import org.karn.supersmashmobs.kit.Skill;

import static org.karn.supersmashmobs.SuperSmashMobs.MODID;

public final class SSMRegistryKeys {
    public static final RegistryKey<Registry<Kit>> KIT = RegistryKey.ofRegistry(Identifier.of(MODID, "kit"));
    public static final RegistryKey<Registry<Skill>> SKILL = RegistryKey.ofRegistry(Identifier.of(MODID, "skill"));

    public static void register() {}
}
