package org.karn.supersmashmobs;

import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.world.GameMode;
import org.karn.supersmashmobs.command.GameCommand;
import org.karn.supersmashmobs.game.MainGame;
import org.karn.supersmashmobs.kit.None.NoneKit;
import org.karn.supersmashmobs.registry.*;
import org.karn.supersmashmobs.util.SSMPlaceholder;
import org.karn.supersmashmobs.util.SSMUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Timer;

public class SuperSmashMobs implements ModInitializer {
    public static final String MODID = "supersmashmobs";
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);
    public static final Timer SSMTimer = new Timer();
    public static boolean debug = false;

    @Override
    public void onInitialize() {
        //명령어
        CommandRegistrationCallback.EVENT.register((dispatcher, commandRegistryAccess, ignored1) -> {
            GameCommand.register(dispatcher);
        });

        SSMRegistryKeys.register();
        SSMRegistries.register();
        SSMAttributes.init();
        SSMStatusEffects.init();
        SSMPlaceholder.register();
        //SSMSounds.init();
        SSMKitRegistryUtil.registerKitSkills();

        PolymerResourcePackUtils.addModAssets(MODID);
        PolymerResourcePackUtils.markAsRequired();

        LOGGER.info("SuperSmashMobs Online!");

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            SuperSmashMobsAPI sp = (SuperSmashMobsAPI) handler.player;
            sp.setKit(new NoneKit());
            SSMUtil.executeCommand(server,"team add "+handler.player.getUuidAsString());
            SSMUtil.executeCommand(server,"team join "+handler.player.getUuidAsString());
            SSMUtil.executeCommand(server,"team modify "+handler.player.getUuidAsString()+" friendlyFire false");
            if (MainGame.isPlaying){
                MainGame.gamers.remove(handler.player);
                handler.player.changeGameMode(GameMode.SPECTATOR);
                sp.setLife(-1);
            } else {
                handler.player.changeGameMode(GameMode.ADVENTURE);
                sp.setLife(-1);
            }
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            SuperSmashMobsAPI sp = (SuperSmashMobsAPI) handler.player;
            SSMUtil.executeCommand(server,"team remove "+handler.player.getUuidAsString());
            if (MainGame.isPlaying){
                MainGame.gamers.remove(handler.player);
                handler.player.changeGameMode(GameMode.SPECTATOR);
                sp.setLife(-1);
            }
        });
    }
}
