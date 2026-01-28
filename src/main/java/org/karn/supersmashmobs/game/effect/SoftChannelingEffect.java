package org.karn.supersmashmobs.game.effect;

import eu.pb4.polymer.core.api.other.PolymerStatusEffect;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.InstantStatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.util.Identifier;

public class SoftChannelingEffect extends InstantStatusEffect implements PolymerStatusEffect {
    public SoftChannelingEffect() {
        super(StatusEffectCategory.NEUTRAL, 0);
        this.addAttributeModifier(EntityAttributes.MOVEMENT_SPEED, Identifier.of("soft_channeling"), -0.01, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }
}
