package org.karn.supersmashmobs.mixin;

import net.minecraft.util.math.Vec3d;

public interface LivingEntityExtend {
    Vec3d getLastKnockbackDirection();

    void setLastKnockbackDirection(Vec3d direction);
}
