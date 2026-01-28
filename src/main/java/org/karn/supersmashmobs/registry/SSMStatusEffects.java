package org.karn.supersmashmobs.registry;

import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import org.karn.supersmashmobs.game.effect.*;

import static org.karn.supersmashmobs.SuperSmashMobs.MODID;

public class SSMStatusEffects {
    public static final RegistryEntry<StatusEffect> PUSHED = register("pushed", new PushedEffect());
    public static final RegistryEntry<StatusEffect> SOFT_CHANNELING = register("soft_channeling", new SoftChannelingEffect());
    public static final RegistryEntry<StatusEffect> HARD_CHANNELING = register("hard_channeling", new HardChannelingEffect());
    public static final RegistryEntry<StatusEffect> SUPERARMOR = register("superarmor", new SuperArmorEffect());
    public static final RegistryEntry<StatusEffect> CREEPER_CHARGE = register("creeper_charge", new CreeperChargeEffect());
    public static final RegistryEntry<StatusEffect> STOPPED = register("stopped", new StoppedEffect());
    public static final RegistryEntry<StatusEffect> ENDERMAN_ANGRY = register("enderman_angry", new EndermanAngryEffect());
    public static final RegistryEntry<StatusEffect> ENDERMAN_BLOCK_HOLDING = register("enderman_block_holding", new EndermanBlockHoldingEffect());

    private static RegistryEntry<StatusEffect> register(String id, StatusEffect effect) {
        return Registry.registerReference(Registries.STATUS_EFFECT, Identifier.of(MODID,id), effect);
    }

    public static void init() {}
}
