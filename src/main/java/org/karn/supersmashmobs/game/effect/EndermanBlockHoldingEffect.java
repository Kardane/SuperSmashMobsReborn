package org.karn.supersmashmobs.game.effect;

import eu.pb4.polymer.core.api.other.PolymerStatusEffect;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.InstantStatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import org.karn.supersmashmobs.SuperSmashMobsAPI;
import org.karn.supersmashmobs.kit.Enderman.EndermanKit;
import org.karn.supersmashmobs.registry.SSMAttributes;
import org.karn.supersmashmobs.registry.SSMStatusEffects;
import org.karn.supersmashmobs.util.SSMUtil;

import java.awt.*;

public class EndermanBlockHoldingEffect extends InstantStatusEffect implements PolymerStatusEffect {
    public EndermanBlockHoldingEffect() {
        super(StatusEffectCategory.BENEFICIAL, 999);
    }

    public void onApplied(LivingEntity entity, int amplifier) {
        super.onApplied(entity, amplifier);
        SuperSmashMobsAPI sp = (SuperSmashMobsAPI) entity;
        if(sp.getKit() instanceof EndermanKit){
            //SSMUtil.executeCommand(entity.getServer(),"disguise @s as minecraft:enderman {AngerTime:400b}",entity.getServer().getCommandSource().withSilent().withEntity(entity));
        }
    }

    public boolean applyUpdateEffect(ServerWorld world, LivingEntity entity, int amplifier) {
        SuperSmashMobsAPI sp = (SuperSmashMobsAPI) entity;
        return true;
    }
}
