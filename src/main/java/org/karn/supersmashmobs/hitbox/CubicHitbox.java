package org.karn.supersmashmobs.hitbox;

import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.Box;
import org.jetbrains.annotations.Nullable;

public class CubicHitbox extends Hitbox {
	public CubicHitbox(MinecraftServer server, @Nullable Entity originlEntity, double width, double height) {
		super(server, originlEntity,
				new Box(originlEntity.getX() - width / 2, originlEntity.getY(),
						originlEntity.getZ() - width / 2, originlEntity.getX() + width / 2,
						originlEntity.getY() + height, originlEntity.getZ() + width / 2));
	}
}
