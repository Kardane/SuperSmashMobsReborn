package org.karn.supersmashmobs.util;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class HitboxUtil {

	/**
	 * Raycasts for an entity from a source entity's eye position.
	 *
	 * @param source      The source entity (shooter/caster).
	 * @param maxDistance The maximum distance to raycast.
	 * @param filter      Predicate to filter potential targets.
	 * @return The EntityHitResult if an entity is hit, or null.
	 */
	public static EntityHitResult raycastEntity(LivingEntity source, double maxDistance, Predicate<Entity> filter) {
		Vec3d start = source.getCameraPosVec(1.0F);
		Vec3d direction = source.getRotationVec(1.0F);
		Vec3d end = start.add(direction.multiply(maxDistance));
		Box box = source.getBoundingBox().stretch(direction.multiply(maxDistance)).expand(1.0D, 1.0D, 1.0D);

		return ProjectileUtil.raycast(source, start, end, box, filter, maxDistance * maxDistance);
	}

	/**
	 * Gets all entities within a cylinder/capsule shape along a path.
	 * Useful for dash skills or linear beam attacks.
	 *
	 * @param start  Start position.
	 * @param end    End position.
	 * @param radius Radius of the path.
	 * @param filter Entity filter.
	 * @param world  ServerWorld.
	 * @return List of entities in the path.
	 */
	public static List<Entity> getEntitiesInPath(Vec3d start, Vec3d end, double radius, Predicate<Entity> filter,
			World world) {
		List<Entity> caughtEntities = new ArrayList<>();
		Vec3d direction = end.subtract(start).normalize();
		double length = start.distanceTo(end);

		// Create a bounding box that covers the entire path
		double minX = Math.min(start.x, end.x) - radius;
		double minY = Math.min(start.y, end.y) - radius;
		double minZ = Math.min(start.z, end.z) - radius;
		double maxX = Math.max(start.x, end.x) + radius;
		double maxY = Math.max(start.y, end.y) + radius;
		double maxZ = Math.max(start.z, end.z) + radius;
		Box searchBox = new Box(minX, minY, minZ, maxX, maxY, maxZ);

		List<Entity> candidates = world.getOtherEntities(null, searchBox, filter);

		for (Entity entity : candidates) {
			// Check if entity is mostly within the cylinder defined by start-end-radius.
			// Simple distance check from the line segment.
			if (distanceToSegment(entity.getPos(), start, end) <= radius + entity.getWidth() / 2.0) {
				caughtEntities.add(entity);
			}
		}
		return caughtEntities;
	}

	/**
	 * Gets entities within a spherical radius.
	 */
	public static List<Entity> getEntitiesInRadius(World world, Vec3d center, double radius, Predicate<Entity> filter) {
		Box loopBox = new Box(center.x - radius, center.y - radius, center.z - radius,
				center.x + radius, center.y + radius, center.z + radius);
		return world.getOtherEntities(null, loopBox, entity -> {
			return filter.test(entity) && entity.squaredDistanceTo(center) <= radius * radius;
		});
	}

	private static double distanceToSegment(Vec3d p, Vec3d a, Vec3d b) {
		Vec3d ab = b.subtract(a);
		Vec3d ap = p.subtract(a);
		double t = ap.dotProduct(ab) / ab.lengthSquared();
		if (t < 0.0)
			return p.distanceTo(a);
		if (t > 1.0)
			return p.distanceTo(b);
		return p.distanceTo(a.add(ab.multiply(t)));
	}
}
