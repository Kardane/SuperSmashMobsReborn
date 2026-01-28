package org.karn.supersmashmobs.mixin;

import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import org.karn.supersmashmobs.SuperSmashMobsAPI;
import org.karn.supersmashmobs.game.DoubleJump;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayNetworkHandler.class)
public abstract class ServerPlayNetworkHandlerMixin {
	@Shadow
	public abstract ServerPlayerEntity getPlayer();

	@Unique
	private PlayerInput lastPlayerInput = PlayerInput.DEFAULT;
	public boolean isDropItem = false;

	@Inject(method = "onPlayerInput", at = @At("TAIL"))
	private void SSM$rememberKeyAndDoJump(PlayerInputC2SPacket packet, CallbackInfo ci) {
		if (!getPlayer().isOnGround() && !this.lastPlayerInput.jump() && packet.input().jump()) {
			SuperSmashMobsAPI p = (SuperSmashMobsAPI) getPlayer();
			if (p.canJump() && !getPlayer().isCreative() && !getPlayer().isSpectator())
				DoubleJump.doDoubleJump(getPlayer());
		}
		this.lastPlayerInput = packet.input();
	}

	@Inject(method = "onPlayerAction", at = @At("HEAD"), cancellable = true)
	private void karn$onPlayerAction(PlayerActionC2SPacket packet, CallbackInfo ci) {
		if (getPlayer().isCreative() || getPlayer().isSpectator())
			return;
		if (packet.getAction() == PlayerActionC2SPacket.Action.DROP_ITEM
				|| packet.getAction() == PlayerActionC2SPacket.Action.DROP_ALL_ITEMS) {
			isDropItem = true;
			// ci.cancel();
			// getPlayer().getInventory().markDirty();
		}
		if (packet.getAction() == PlayerActionC2SPacket.Action.SWAP_ITEM_WITH_OFFHAND)
			ci.cancel();
	}

	@Inject(method = "onHandSwing", at = @At("TAIL"), cancellable = true)
	private void karn$onHandSwing(HandSwingC2SPacket packet, CallbackInfo ci) {
		if (getPlayer().isCreative() || getPlayer().isSpectator())
			return;
		Vec3d eyePos = getPlayer().getEyePos();

		double blockreachDistance = getPlayer().getBlockInteractionRange();
		Vec3d viewVector = getPlayer().getRotationVector().multiply(blockreachDistance);
		Vec3d vec32 = eyePos.add(viewVector);
		BlockHitResult result = getPlayer().getEntityWorld().raycast(new RaycastContext(eyePos, vec32,
				RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, getPlayer()));

		if (result != null && result.getType() != HitResult.Type.MISS) {
			return;
		}

		double entityreachDistance = getPlayer().getEntityInteractionRange();
		viewVector = getPlayer().getRotationVector().multiply(entityreachDistance);
		Box aabb = getPlayer().getBoundingBox().expand(viewVector.x, viewVector.y, viewVector.z).expand(1);
		EntityHitResult result2 = ProjectileUtil.raycast(getPlayer(), eyePos, vec32, aabb,
				(entity) -> !entity.isSpectator(), entityreachDistance * entityreachDistance);

		if (result2 != null && result2.getType() != HitResult.Type.MISS) {
			return;
		}
		if (!isDropItem) {
			SuperSmashMobsAPI p = (SuperSmashMobsAPI) getPlayer();
			if (p.getKit().isRanged() && p.getAttackCooldown() <= 0) {
				p.getKit().basicRangedAttack.useSkill(getPlayer());
				p.setAttackCooldown(p.getKit().AttackSpeed);

			}
		}
		isDropItem = false;
	}
}
