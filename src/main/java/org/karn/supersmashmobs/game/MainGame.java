package org.karn.supersmashmobs.game;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.GameMode;
import org.karn.supersmashmobs.SuperSmashMobsAPI;
import org.karn.supersmashmobs.util.SSMMessage;
import org.karn.supersmashmobs.util.SSMUtil;

import java.util.HashMap;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class MainGame {
	public static HashMap<PlayerEntity, Integer> gamers = new HashMap<>();
	public static HashMap<PlayerEntity, Boolean> spectators = new HashMap<>();
	public static final String GAME_NAME = "SuperSmashMobs";
	public static final Style announceStyle = Style.EMPTY.withColor(Formatting.GREEN).withBold(true);
	public static boolean isPlaying = false;

	public static void kill(MinecraftServer server, ServerPlayerEntity player) {
		SSMMessage.sendAll(server, Text.empty().append(Text.of("[!] ")).setStyle(announceStyle)
				.append(player.getName()).setStyle(announceStyle)
				.append("님이 탈락했습니다.").setStyle(announceStyle));
		SuperSmashMobsAPI sp = (SuperSmashMobsAPI) player;
		sp.setLife(-1);
		player.kill((ServerWorld) player.getEntityWorld());
	}

	public static void start(MinecraftServer server) {
		if (isPlaying)
			return;
		List<ServerPlayerEntity> players = server.getPlayerManager().getPlayerList();
		players = players.stream().filter(player -> !((SuperSmashMobsAPI) player).getKit().jobID.equals("none"))
				.toList();
		if (players.size() < 2) {
			SSMMessage.sendAll(server, Text.of("플레이어가 부족합니다."));
			return;
		}
		isPlaying = true;
		gamers.clear();
		spectators.clear();

		int life = 4;
		if (players.size() >= 4)
			life = 3;

		for (ServerPlayerEntity player : players) {
			SuperSmashMobsAPI sp = (SuperSmashMobsAPI) player;

			gamers.put(player, life);
			sp.setLife(life);
			sp.setSkillCooldown(0, 100);
			sp.setSkillCooldown(1, 100);
			sp.setSkillCooldown(2, 100);
			sp.setSkillCooldown(3, 100);
			sp.setSmashGauge(0);
			player.changeGameMode(GameMode.ADVENTURE);
			spawnPlayer(server, player);

			String uuid = player.getUuidAsString();
			if (server.getScoreboard().getTeam(uuid) == null) {
				server.getScoreboard().addTeam(uuid);
			}
			server.getScoreboard().addScoreHolderToTeam(player.getNameForScoreboard(),
					server.getScoreboard().getTeam(uuid));
			server.getScoreboard().getTeam(uuid).setFriendlyFireAllowed(false);
			server.getScoreboard().getTeam(uuid).setShowFriendlyInvisibles(true);
		}

		SSMUtil.executeCommand(server,
				"execute as @a at @s run playsound supersmashmobs:game.go master @s ~ ~ ~ 0.75 1.0");
		SSMMessage.sendAll(server,
				Text.empty().append(Text.of("[!] 게임을 시작합니다. 참가자: " + players.size() + "명")).setStyle(announceStyle));
		SSMScheduler.INSTANCE.repeatWhile(MainGame::tick,
				time -> isPlaying && gamers.keySet().stream().filter(player -> gamers.get(player) > 0).count() > 1, 0,
				1);
	}

	public static void stop(MinecraftServer server) {
		isPlaying = false;
		gamers.forEach((player, life) -> {
			String uuid = player.getUuidAsString();
			if (server.getScoreboard().getTeam(uuid) != null) {
				server.getScoreboard().removeTeam(server.getScoreboard().getTeam(uuid));
			}

			PlayerEntity p = player;
			SuperSmashMobsAPI sp = (SuperSmashMobsAPI) player;
			p.setHealth(20);
			p.getInventory().clear();
			sp.setLife(-1);
			sp.setSkillCooldown(0, 200);
			sp.setSkillCooldown(1, 200);
			sp.setSkillCooldown(2, 200);
			sp.setSkillCooldown(3, 200);
			sp.setSmashGauge(0);
			sp.setKnockbackValue(0);
			// spawnPlayer(server, player);
		});

		SSMMessage.sendAll(server, Text.empty().append(Text.of("[!] 게임이 종료되었습니다.")).setStyle(announceStyle));
		SSMUtil.executeCommand(server,
				"execute as @a at @s run playsound supersmashmobs:game.charsel master @s ~ ~ ~ 0.75 1.0");

		server.getTickManager().setTickRate(20);
		server.getWorlds().forEach(world -> {
			world.iterateEntities().forEach(entity -> {
				if (entity.getScoreboardTags().contains("prop")) {
					entity.kill();
				}
			});
		});

		gamers.clear();
		spectators.clear();
	}

	public static void prepare(MinecraftServer server) {
		List<ServerPlayerEntity> players = server.getPlayerManager().getPlayerList();
		players = players.stream().filter(player -> !((SuperSmashMobsAPI) player).getKit().jobID.equals("none"))
				.toList();
		if (players.size() < 2) {
			SSMMessage.sendAll(server, Text.of("플레이어가 부족합니다."));
			return;
		}

		players.forEach(player -> {
			PlayerEntity p = player;
			SuperSmashMobsAPI sp = (SuperSmashMobsAPI) player;
			sp.setSkillCooldown(0, 200);
			sp.setSkillCooldown(1, 200);
			sp.setSkillCooldown(2, 200);
			sp.setSkillCooldown(3, 200);
			sp.setSmashGauge(0);
			sp.setKnockbackValue(0);
		});
		SSMMessage.sendAll(server, Text.empty().append(Text.of("[!] 게임을 준비중입니다.")).setStyle(announceStyle));
		SSMUtil.executeCommand(server,
				"execute as @a at @s run playsound supersmashmobs:game.prepare master @s ~ ~ ~ 0.75 1.0");

		for (int i = 5; i >= 1; i--) {
			int finalI = i;
			SSMScheduler.INSTANCE.submit(s -> {
				SSMUtil.playSoundToAll(server, SoundEvents.BLOCK_NOTE_BLOCK_PLING.value(), SoundCategory.MASTER, 1, 1);
				SSMUtil.executeCommand(server,
						"execute as @a at @s run playsound supersmashmobs:game." + finalI
								+ " master @s ~ ~ ~ 0.75 1.0");
				SSMMessage.sendAll(server,
						Text.empty().append(Text.of("[!] " + finalI + "초 뒤 게임이 시작됩니다.")).setStyle(announceStyle));
			}, (5 - i + 1) * 20);
		}

		SSMScheduler.INSTANCE.submit(s -> start(server), 120);
	}

	public static void tick(MinecraftServer server) {
		List<PlayerEntity> survivors = gamers.keySet().stream().filter(player -> gamers.get(player) > 0).toList();
		List<PlayerEntity> finalSurvivors = survivors;
		if (survivors.size() <= 1 && isPlaying) {
			var winner = gamers.keySet().stream().filter(player -> gamers.get(player) > 0).findFirst().get();
			SSMMessage.sendAll(server, Text.empty().append(Text.of("[!] ")).setStyle(announceStyle)
					.append(winner.getName()).setStyle(announceStyle)
					.append("님이 승리했습니다! ㅊㅊ").setStyle(announceStyle));
			SSMUtil.playSoundToAll(server, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.MASTER, 1, 1);
			SSMUtil.executeCommand(server,
					"execute as @a at @s run playsound supersmashmobs:game.gameset master @s ~ ~ ~ 0.75 1.0");
			stop(server);
			return;
		} else {
			gamers.keySet().forEach(player -> {
				PlayerEntity p = player;
				SuperSmashMobsAPI sp = (SuperSmashMobsAPI) player;
				int life = sp.getLife();
				if (gamers.get(player) != life) {
					gamers.put(player, life);
				}
				if (!finalSurvivors.contains(player) && !spectators.containsKey(player)) {
					gamers.put(player, 0);
					spectators.put(player, true);
				}
				if (life == 0) {
					kill(server, (ServerPlayerEntity) player);
				}
				if (life > 3) {
					server.getScoreboard().getTeam(player.getUuidAsString()).setColor(Formatting.GREEN);
				} else if (life > 2) {
					server.getScoreboard().getTeam(player.getUuidAsString()).setColor(Formatting.YELLOW);
				} else if (life > 1) {
					server.getScoreboard().getTeam(player.getUuidAsString()).setColor(Formatting.GOLD);
				} else if (life > 0) {
					server.getScoreboard().getTeam(player.getUuidAsString()).setColor(Formatting.RED);
				}

			});
		}
	}

	public static void spawnPlayer(MinecraftServer server, ServerPlayerEntity player) {
		SSMUtil.executeCommand(server, "spreadplayers 0 0 10 30 false " + player.getNameForScoreboard());
	}
}
