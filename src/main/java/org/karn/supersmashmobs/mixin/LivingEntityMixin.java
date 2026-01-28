package org.karn.supersmashmobs.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import org.karn.supersmashmobs.LivingEntityExtend;
import org.karn.supersmashmobs.registry.SSMAttributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class LivingEntityMixin implements LivingEntityExtend {
    private final LivingEntity entity = (LivingEntity) (Object) this;
    private Vec3d lastKnockbackDirection = Vec3d.ZERO;

    @Override public Vec3d getLastKnockbackDirection() {return this.lastKnockbackDirection;}
    @Override public void setLastKnockbackDirection(Vec3d direction) {this.lastKnockbackDirection = direction;}



    @Inject(method = "createLivingAttributes", at = @At("RETURN"), require = 1, allow = 1)
    private static void SSM$registerCustomAttributes(CallbackInfoReturnable<DefaultAttributeContainer.Builder> cir) {
        cir.getReturnValue().add(SSMAttributes.ATTACK_DMG).add(SSMAttributes.ATTACK_SPEED)
                .add(SSMAttributes.HEALTH_REGEN).add(SSMAttributes.WEIGHT).add(SSMAttributes.PROTECTION);
    }

    @Inject(method = "damage", at = @At("HEAD"), cancellable = true)
    private void SSM$checkTag(ServerWorld world, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (entity.getCommandTags().contains("spawnprop")) cir.setReturnValue(false);
    }
}
