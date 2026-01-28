package org.karn.supersmashmobs.game;

import net.minecraft.entity.EntityPose;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import org.karn.supersmashmobs.SuperSmashMobsAPI;
import org.karn.supersmashmobs.mixin.accessor.PlayerInventoryAccessor;
import org.karn.supersmashmobs.registry.SSMAttributes;
import org.karn.supersmashmobs.registry.SSMStatusEffects;
import org.karn.supersmashmobs.util.SSMUtil;

import java.awt.*;

import static org.karn.supersmashmobs.game.MainGame.announceStyle;
import static org.karn.supersmashmobs.game.MainGame.warrningStyle;

public class PlayerTick {
	public static void main(ServerPlayerEntity player) {
		if (player.isSpectator() || player.isCreative())
			return;
		SuperSmashMobsAPI p = (SuperSmashMobsAPI) player;
		ServerWorld world = (ServerWorld) player.getEntityWorld();
		MinecraftServer server = world.getServer();

		if (server.getTicks() % 200 == 0) {
			player.heal((float) player.getAttributeValue(SSMAttributes.HEALTH_REGEN));
			player.getHungerManager().setFoodLevel(20);
		}

		if (server.getTicks() % 20 == 0) {
			SSMUtil.executeCommand(server,
					"styledchat set @a display_name <gray>[</gray>%supersmashmobs:kitname%<gray>]</gray> %player:name%");
			if (!MainGame.isPlaying)
				return;
			if (p.getAfkTimer() > 60) {
				p.setKnockbackValue(p.getKnockbackValue() + 1);
				if (server.getTicks() % 200 == 0) {
					player.sendMessage(
							Text.empty().append(Text.of("[!] ?„íˆ¬??ì°¸ì—¬?˜ì? ?Šì•„ ?¨ë„?°ë? ë°›ìŠµ?ˆë‹¤!")).setStyle(warrningStyle));
				}
			}
			if (p.getAfkTimer() > 120 && player.getHealth() > 1) {
				player.setHealth(player.getHealth() - player.getMaxHealth() * 0.01f);
				if (server.getTicks() % 200 == 0) {
					player.sendMessage(
							Text.empty().append(Text.of("[!] ?„íˆ¬??ì°¸ì—¬?˜ì? ?Šì•„ ?¨ë„?°ë? ë°›ìŠµ?ˆë‹¤!")).setStyle(warrningStyle));
				}
			}
			p.setAfkTimer(p.getAfkTimer() + 1);
		}

		if (player.isOnGround() && !p.canJump()) {
			p.setCanJump(true);
		}

		PlayerInventoryAccessor inventoryAccessor = (PlayerInventoryAccessor) player.getInventory();
		int selectedSlot = inventoryAccessor.getSelectedSlot();
		if (selectedSlot != 4) {
			switch (selectedSlot) {
				case 0:
					p.getKit().skillA.useSkill(player);
					break;
				case 1:
					p.getKit().skillB.useSkill(player);
					break;
				case 2:
					p.getKit().skillC.useSkill(player);
					break;
				case 3:
					p.getKit().skillD.useSkill(player);
					break;
			}
			player.networkHandler.sendPacket(new UpdateSelectedSlotS2CPacket(4));
			inventoryAccessor.setSelectedSlot(4);
		}
		if (player.isUsingItem() && p.getKit().hasHoldingAttack()) {
			p.getKit().basicHoldAttack.useSkill(player);
		}

		if (p.getSkillCooldown(0) > 0)
			p.setSkillCooldown(0, p.getSkillCooldown(0) - 1);
		if (p.getSkillCooldown(1) > 0)
			p.setSkillCooldown(1, p.getSkillCooldown(1) - 1);
		if (p.getSkillCooldown(2) > 0)
			p.setSkillCooldown(2, p.getSkillCooldown(2) - 1);
		if (p.getSkillCooldown(3) > 0)
			p.setSkillCooldown(3, p.getSkillCooldown(3) - 1);

		if (player.getY() < -50 || Math.abs(player.getX()) > 500 || Math.abs(player.getZ()) > 500) {
			player.teleport(0, 100, 0, false);
			p.setKnockbackValue(0);
			if (MainGame.isPlaying)
				MainGame.kill(server, player);
		}
	}
}
