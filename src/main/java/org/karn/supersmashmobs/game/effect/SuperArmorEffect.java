package org.karn.supersmashmobs.game.effect;

import eu.pb4.polymer.core.api.other.PolymerStatusEffect;
import net.minecraft.entity.effect.InstantStatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;

public class SuperArmorEffect extends InstantStatusEffect implements PolymerStatusEffect {
    public SuperArmorEffect() {
        super(StatusEffectCategory.BENEFICIAL, 990);
    }
}
