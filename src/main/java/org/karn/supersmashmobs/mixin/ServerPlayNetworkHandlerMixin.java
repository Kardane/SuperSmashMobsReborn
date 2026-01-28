package org.karn.supersmashmobs.mixin;

import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.PlayerInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerNetworkHandler.class)
public class ServerPlay {
    @Shadow
    public abstract ServerPlayerEntity getPlayer();
    @Unique
    private PlayerInput lastPlayerInput = PlayerInput.DEFAULT;

    @Inject(method = "onPlayerInput", at = @At("TAIL"))
    private void destiny2mc$rememberKeyAndDoJump(PlayerInputC2SPacket packet, CallbackInfo ci) {
        if(!this.getPlayer().isOnGround() && !this.lastPlayerInput.jump() && packet.input().jump()) {
            ServerPlayerEntityDuck p = (ServerPlayerEntityDuck) getPlayer();
            duck.destiny2$doDestiny2Jump();
        }

        this.lastPlayerInput = packet.input();
    }
}
