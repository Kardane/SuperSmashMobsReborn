package org.karn.supersmashmobs.util;

import net.minecraft.network.packet.s2c.play.SubtitleS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SSMMessage {
    public static void sendGroup(List<ServerPlayerEntity> list, Text text, boolean overlay) {
        list.forEach(player -> player.sendMessage(text, false));
    }

    public static void sendGroup(List<ServerPlayerEntity> list, Text text) {
        sendGroup(list, text, false);
    }

    public static void sendAll(MinecraftServer sever, Text text) {
        sendGroup(sever.getPlayerManager().getPlayerList(), text, false);
    }

    public static void sendAll(MinecraftServer sever, Text text, boolean overlay) {
        sendGroup(sever.getPlayerManager().getPlayerList(), text, overlay);
    }

    public static void sendPersonal(ServerPlayerEntity player, Text text) {
        player.sendMessage(text, false);
    }

    public static void sendPersonal(ServerPlayerEntity player, Text text, boolean overlay) {
        player.sendMessage(text, overlay);
    }

    public static void sendGroupTitle(List<ServerPlayerEntity> list, @Nullable Text title, @Nullable Text subtitle) {
        if (title == null)
            title = Text.empty();
        if (subtitle == null)
            subtitle = Text.empty();

        @Nullable Text finalTitle = title;
        @Nullable Text finalSubtitle = subtitle;
        list.forEach(player -> {
            player.networkHandler.sendPacket(new TitleS2CPacket(finalTitle));
            player.networkHandler.sendPacket(new SubtitleS2CPacket(finalSubtitle));
        });
    }

    public static void sendAllTitle(MinecraftServer server, @Nullable Text title, @Nullable Text subtitle) {
        sendGroupTitle(server.getPlayerManager().getPlayerList(), title, subtitle);
    }

    public static void sendPersonalTitle(ServerPlayerEntity player, @Nullable Text title, @Nullable Text subtitle) {
        sendGroupTitle(List.of(player), title, subtitle);
    }

    public static void sendAllSubtitle(MinecraftServer server, @Nullable Text subtitle) {
        sendAllTitle(server, null, subtitle);
    }

    public static void sendGroupSubtitle(List<ServerPlayerEntity> list, @Nullable Text subtitle) {
        sendGroupTitle(list, null, subtitle);
    }

    public static void sendPersonalSubtitle(ServerPlayerEntity player, @Nullable Text subtitle) {
        sendPersonalTitle(player, null, subtitle);
    }
}
