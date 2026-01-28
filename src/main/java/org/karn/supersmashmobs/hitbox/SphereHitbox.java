package org.karn.supersmashmobs.hitbox;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class SphereHitbox extends Hitbox {
	public static double radius;

	public SphereHitbox(MinecraftServer server, @Nullable Entity originlEntity, double radius) {
		super(server, originlEntity,
				new Box(originlEntity.getX() - radius, originlEntity.getY() - radius,
						originlEntity.getZ() - radius, originlEntity.getX() + radius,
						originlEntity.getY() + radius, originlEntity.getZ() + radius));
		this.radius = radius;
	}

	@Override
	public List<LivingEntity> getLivingEntities() {
		List<LivingEntity> l = super.getLivingEntities();
		List<LivingEntity> l2 = new ArrayList<>();
		Vec3d originPos = new Vec3d(originlEntity.getX(), originlEntity.getY(), originlEntity.getZ());
		l.forEach(entity -> {
			var box = entity.getBoundingBox();
			if (new Vec3d(box.minX, box.minY, box.minZ).distanceTo(originPos) <= radius ||
					new Vec3d(box.minX, box.minY, box.maxZ).distanceTo(originPos) <= radius ||
					new Vec3d(box.minX, box.maxY, box.minZ).distanceTo(originPos) <= radius ||
					new Vec3d(box.minX, box.maxY, box.maxZ).distanceTo(originPos) <= radius ||
					new Vec3d(box.maxX, box.minY, box.minZ).distanceTo(originPos) <= radius ||
					new Vec3d(box.maxX, box.minY, box.maxZ).distanceTo(originPos) <= radius ||
					new Vec3d(box.maxX, box.maxY, box.minZ).distanceTo(originPos) <= radius ||
					new Vec3d(box.maxX, box.maxY, box.maxZ).distanceTo(originPos) <= radius)
				l2.add(entity);
		});
		return l2;
	}

	@Override
	public List<PlayerEntity> getPlayers() {
		List<PlayerEntity> l = super.getPlayers();
		List<PlayerEntity> l2 = new ArrayList<>();
		Vec3d originPos = new Vec3d(originlEntity.getX(), originlEntity.getY(), originlEntity.getZ());
		l.forEach(entity -> {
			if (new Vec3d(entity.getX(), entity.getY(), entity.getZ()).distanceTo(originPos) <= radius)
				l2.add(entity);
		});
		return l2;
	}
}
