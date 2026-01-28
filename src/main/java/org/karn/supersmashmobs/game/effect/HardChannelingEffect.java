package org.karn.supersmashmobs.game.effect;

import eu.pb4.polymer.core.api.other.PolymerStatusEffect;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.InstantStatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.util.Identifier;
import org.karn.supersmashmobs.registry.SSMAttributes;

public class HardChannelingEffect extends InstantStatusEffect implements PolymerStatusEffect {
    public HardChannelingEffect() {
        super(StatusEffectCategory.NEUTRAL, 0);
        this.addAttributeModifier(EntityAttributes.MOVEMENT_SPEED, Identifier.of("hard_channeling"), -1, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        this.addAttributeModifier(EntityAttributes.ATTACK_DAMAGE, Identifier.of("hard_channeling"), -1, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        this.addAttributeModifier(EntityAttributes.ATTACK_SPEED, Identifier.of("hard_channeling"), -1, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        this.addAttributeModifier(EntityAttributes.WATER_MOVEMENT_EFFICIENCY, Identifier.of("hard_channeling"), -1, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        this.addAttributeModifier(EntityAttributes.BLOCK_INTERACTION_RANGE, Identifier.of("hard_channeling"), -1, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        this.addAttributeModifier(EntityAttributes.ENTITY_INTERACTION_RANGE, Identifier.of("hard_channeling"), -1, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        this.addAttributeModifier(SSMAttributes.ATTACK_DMG, Identifier.of("hard_channeling"), -1, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        this.addAttributeModifier(SSMAttributes.ATTACK_SPEED, Identifier.of("hard_channeling"), -1, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }
}
