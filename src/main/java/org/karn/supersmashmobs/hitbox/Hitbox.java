package org.karn.supersmashmobs.hitbox;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.Box;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public abstract class Hitbox {
    public MinecraftServer server;
    public Entity originlEntity;
    public Box box;

    public Hitbox(MinecraftServer server, @Nullable Entity originlEntity, Box box) {
        this.server = server;
        this.originlEntity = originlEntity;
        this.box = box;
    }

    public List<LivingEntity> getLivingEntities() {
        return server.getWorld(originlEntity.getEntityWorld().getRegistryKey()).getEntitiesByClass(LivingEntity.class, box, entity -> entity != originlEntity);
    }

    public List<PlayerEntity> getPlayers() {
        return server.getWorld(originlEntity.getEntityWorld().getRegistryKey()).getEntitiesByClass(PlayerEntity.class, box, entity -> entity != originlEntity);
    }
}
