package org.karn.supersmashmobs.mixin.accessor;

import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Entity.class)
public interface EntityAccessor {
	@Accessor("velocityDirty")
	void setVelocityDirty(boolean value);

	@Accessor("velocityDirty")
	boolean getVelocityDirty();
}
