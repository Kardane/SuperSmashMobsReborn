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

public class CyllinderHitbox extends Hitbox {
	private final double radius;
	private final double height;
	private final float yaw;
	private final double angle;
	private final Entity originEntity;
	private final double down;

	public CyllinderHitbox(MinecraftServer server, Entity originEntity, double radius, double height, double down,
			float yaw, double angle) {
		super(server, originEntity, new Box(originEntity.getX() - radius, originEntity.getY() - down,
				originEntity.getZ() - radius, originEntity.getX() + radius,
				originEntity.getY() + height, originEntity.getZ() + radius));
		this.radius = radius;
		this.height = height;
		// Minecraft의 yaw를 수학적 각도로 변환 (시계방향, 동쪽이 0도)
		this.yaw = yaw % 360;
		this.angle = angle;
		this.originEntity = originEntity;
		this.down = down;
	}

	public CyllinderHitbox(MinecraftServer server, Entity originEntity, double radius, double height, double down) {
		this(server, originEntity, radius, height, down, 0, 360);
	}

	@Override
	public List<LivingEntity> getLivingEntities() {
		List<LivingEntity> l = super.getLivingEntities();
		List<LivingEntity> l2 = new ArrayList<>();

		l.forEach(entity -> {
			Vec3d entityPos = new Vec3d(entity.getX(), entity.getY(), entity.getZ());
			Vec3d originPos = new Vec3d(originEntity.getX(), originEntity.getY(), originEntity.getZ());
			Vec3d vec = entityPos.subtract(originPos);
			double distance = Math.sqrt(vec.x * vec.x + vec.z * vec.z);

			// 거리와 높이 조건 확인
			if (distance <= radius &&
					entity.getY() >= originEntity.getY() - down &&
					entity.getY() <= originEntity.getY() + height) {

				double entityAngle = Math.toDegrees(Math.atan2(-vec.x, vec.z));
				// 음수 각도를 양수로 변환
				entityAngle = entityAngle < 0 ? entityAngle + 360 : entityAngle;

				// yaw를 기준으로 한 상대 각도 계산
				double relativeAngle = (entityAngle - this.yaw + 360) % 360;

				// 엔티티가 각도 범위 내에 있는지 확인
				double halfAngle = this.angle / 2;
				if (relativeAngle <= halfAngle || relativeAngle >= (360 - halfAngle)) {
					l2.add(entity);
				}
			}
		});

		return l2;
	}
}
