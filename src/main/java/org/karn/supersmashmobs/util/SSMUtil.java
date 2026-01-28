package org.karn.supersmashmobs.util;

import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.MathHelper;

public class Misc {
    public static boolean isVoidDamage(DamageSource source){
        return source.isOf(DamageTypes.GENERIC_KILL) || source.isOf(DamageTypes.GENERIC) || source.isOf(DamageTypes.OUT_OF_WORLD)|| source.isOf(DamageTypes.FALL);
    }

    public static void playSoundToAll(MinecraftServer server, SoundEvent sound, SoundCategory category, float volume, float pitch){
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            player.getWorld().playSound(player.getX(), player.getY(), player.getZ(), sound, category, volume, pitch, false);
        }
    }
}
