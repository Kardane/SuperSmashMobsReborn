package org.karn.supersmashmobs.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.argument.IdentifierArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import me.lucko.fabric.api.permissions.v0.Permissions;
import org.karn.supersmashmobs.SuperSmashMobs;
import org.karn.supersmashmobs.SuperSmashMobsAPI;
import org.karn.supersmashmobs.game.BGMManager;
import org.karn.supersmashmobs.game.MainGame;
import org.karn.supersmashmobs.kit.Kit;
import org.karn.supersmashmobs.kit.Skill;
import org.karn.supersmashmobs.registry.SSMRegistries;

public class GameCommand {
	public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
		dispatcher.register(CommandManager.literal("ssm")
				.requires(Permissions.require("ssm.admin", 2))
				.then(CommandManager.literal("life")
						.then(CommandManager.literal("add")
								.then(CommandManager.argument("num", IntegerArgumentType.integer())
										.executes(ctx -> {
											ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
											((SuperSmashMobsAPI) player).setLife(((SuperSmashMobsAPI) player).getLife()
													+ IntegerArgumentType.getInteger(ctx, "num"));
											return 1;
										})))
						.then(CommandManager.literal("set")
								.then(CommandManager.argument("num", IntegerArgumentType.integer())
										.executes(ctx -> {
											ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
											((SuperSmashMobsAPI) player)
													.setLife(IntegerArgumentType.getInteger(ctx, "num"));
											return 1;
										})))
						.then(CommandManager.literal("remove")
								.then(CommandManager.argument("num", IntegerArgumentType.integer())
										.executes(ctx -> {
											ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
											((SuperSmashMobsAPI) player).setLife(((SuperSmashMobsAPI) player).getLife()
													- IntegerArgumentType.getInteger(ctx, "num"));
											return 1;
										})))
						.then(CommandManager.literal("get")
								.executes(ctx -> {
									ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
									return ((SuperSmashMobsAPI) player).getLife();
								})))
				.then(CommandManager.literal("knockback")
						.then(CommandManager.literal("add")
								.then(CommandManager.argument("num", IntegerArgumentType.integer())
										.executes(ctx -> {
											ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
											((SuperSmashMobsAPI) player)
													.setKnockbackValue(((SuperSmashMobsAPI) player).getKnockbackValue()
															+ IntegerArgumentType.getInteger(ctx, "num"));
											return 1;
										})))
						.then(CommandManager.literal("set")
								.then(CommandManager.argument("num", IntegerArgumentType.integer())
										.executes(ctx -> {
											ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
											((SuperSmashMobsAPI) player)
													.setKnockbackValue(IntegerArgumentType.getInteger(ctx, "num"));
											return 1;
										})))
						.then(CommandManager.literal("remove")
								.then(CommandManager.argument("num", IntegerArgumentType.integer())
										.executes(ctx -> {
											ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
											((SuperSmashMobsAPI) player)
													.setKnockbackValue(((SuperSmashMobsAPI) player).getKnockbackValue()
															- IntegerArgumentType.getInteger(ctx, "num"));
											return 1;
										})))
						.then(CommandManager.literal("get")
								.executes(ctx -> {
									ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
									return (int) ((SuperSmashMobsAPI) player).getKnockbackValue();
								})))
				.then(CommandManager.literal("bots")
						.then(CommandManager.argument("count", IntegerArgumentType.integer(1))
								.executes(ctx -> {
									for (int i = 0; i < IntegerArgumentType.getInteger(ctx, "count"); i++) {
										ctx.getSource().getServer().getCommandManager().execute(
												ctx.getSource().getServer().getCommandManager().getDispatcher().parse(
														"player bot-" + i + " spawn", ctx.getSource().withSilent()),
												"player bot-" + i + " spawn");
									}
									return 1;
								})))
				.then(CommandManager.literal("kit")
						.then(CommandManager.argument("kit", IdentifierArgumentType.identifier())
								.suggests((context, builder) -> CommandSource
										.suggestIdentifiers(SSMRegistries.KIT.getIds(), builder))
								.executes(ctx -> {
									Kit kit = SSMRegistries.KIT.get(IdentifierArgumentType.getIdentifier(ctx, "kit"));
									giveKit(ctx, kit);
									return 1;
								})))
				.then(CommandManager.literal("skill")
						.then(CommandManager.argument("skill", IdentifierArgumentType.identifier())
								.suggests((context, builder) -> CommandSource
										.suggestIdentifiers(SSMRegistries.SKILL.getIds(), builder))
								.executes(ctx -> {
									ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
									Skill skill = SSMRegistries.SKILL
											.get(IdentifierArgumentType.getIdentifier(ctx, "skill"));
									skill.useSkill(player);
									return 1;
								})))
				.then(CommandManager.literal("smashgauge")
						.then(CommandManager.argument("set", IntegerArgumentType.integer(0))
								.executes(ctx -> {
									ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
									((SuperSmashMobsAPI) player)
											.setSmashGauge(IntegerArgumentType.getInteger(ctx, "set"));
									return 1;
								})))
				.then(CommandManager.literal("bgmstart")
						.executes(ctx -> {
							BGMManager.playBGM(ctx.getSource().getServer(), BGMManager.shuffleMap());
							return 1;
						}))
				.then(CommandManager.literal("bgmstop")
						.executes(ctx -> {
							BGMManager.stopBGM(ctx.getSource().getServer());
							return 1;
						}))
				.then(CommandManager.literal("debug")
						.executes(ctx -> {
							MainGame.gamers.forEach((player, life) -> {
								ctx.getSource().sendMessage(Text.empty().append(player.getName())
										.append(" : ")
										.append(Text.of(String.valueOf(life))));
							});
							MainGame.isPlaying = true;
							SuperSmashMobs.debug = true;
							ctx.getSource().sendMessage(Text.of("Debug mode: " + SuperSmashMobs.debug));
							ctx.getSource().sendMessage(Text.of(String.valueOf(MainGame.gamers)));
							return 1;
						}))
				.then(CommandManager.literal("start")
						.executes(ctx -> {
							MainGame.prepare(ctx.getSource().getServer());
							return 1;
						}))
				.then(CommandManager.literal("stop")
						.executes(ctx -> {
							MainGame.stop(ctx.getSource().getServer());
							return 1;
						})));
	}

	private static void giveKit(CommandContext<ServerCommandSource> source, Kit kit) throws CommandSyntaxException {
		ServerPlayerEntity player = source.getSource().getPlayerOrThrow();
		player.getInventory().clear();
		source.getSource().getServer().getCommandManager().execute(
				source.getSource().getServer().getCommandManager().getDispatcher()
						.parse("job set supersmashmobs:" + kit.jobID, source.getSource().withSilent()),
				"job set supersmashmobs:" + kit.jobID);
		((SuperSmashMobsAPI) player).setKit(kit);
		player.sendMessage(Text.translatable(kit.getTranslationKey()).append(" 킷 설정됨."), false);
		System.out.println("Kit set to " + kit.getTranslationKey());
	}
}
