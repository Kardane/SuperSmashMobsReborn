package org.karn.supersmashmobs.kit.Enderman;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.DisplayEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.ParticleS2CPacket;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.AffineTransformation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.karn.supersmashmobs.SuperSmashMobsAPI;
import org.karn.supersmashmobs.game.KnockbackType;
import org.karn.supersmashmobs.game.SSMScheduler;
import org.karn.supersmashmobs.hitbox.CubicHitbox;
import org.karn.supersmashmobs.hitbox.SphereHitbox;
import org.karn.supersmashmobs.kit.Skill;
import org.karn.supersmashmobs.registry.SSMStatusEffects;
import org.karn.supersmashmobs.util.SSMUtil;

import java.awt.*;

public class EndermanSkillA extends Skill {
	public static final String skillID = "endermanskill_a";
	public static final String skillName = "?”ë”ë§??¤í‚¬A";
	public static final int cooldown = 80;
	public static DisplayEntity.BlockDisplayEntity holdingBlock;
	public static BlockState blockState;

	public EndermanSkillA() {
		super(skillID, skillName, cooldown);
	}

	@Override
	public void useSkill(LivingEntity castor) {
		if (!SSMUtil.ableToUseSkill(castor))
			return;
		SuperSmashMobsAPI sp = (SuperSmashMobsAPI) castor;
		if (sp.getSkillCooldown(0) > 0)
			return;

		ServerWorld world = (ServerWorld) castor.getEntityWorld();
		MinecraftServer server = world.getServer();

		if (castor.hasStatusEffect(SSMStatusEffects.ENDERMAN_BLOCK_HOLDING)) {
			world.playSound(null, castor.getBlockPos(), SoundEvents.ENTITY_SNOWBALL_THROW, SoundCategory.MASTER, 0.75f,
					0.5f);
			castor.removeStatusEffect(SSMStatusEffects.ENDERMAN_BLOCK_HOLDING);
			holdingBlock.setBlockState(blockState);
			// castor.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
			SSMUtil.executeCommand(server, "disguise @s as minecraft:enderman",
					server.getCommandSource().withSilent().withEntity(castor));
			setSkillACooldown(castor);
			shootBlock(castor, holdingBlock, 0);
		} else {
			Vec3d eyePos = castor.getEyePos();
			Vec3d viewVector = castor.getRotationVector().multiply(5);
			Vec3d vec32 = eyePos.add(viewVector);
			BlockHitResult result = world.raycast(new RaycastContext(eyePos, vec32, RaycastContext.ShapeType.COLLIDER,
					RaycastContext.FluidHandling.NONE, castor));

			if (result.getType() == HitResult.Type.BLOCK) {
				world.playSound(null, castor.getBlockPos(), SoundEvents.BLOCK_WOOD_BREAK, SoundCategory.MASTER, 0.75f,
						1f);
				var z = new DisplayEntity.BlockDisplayEntity(EntityType.BLOCK_DISPLAY, world);
				z.setTeleportDuration(1);
				z.setTransformation(new AffineTransformation(
						new Vector3f(-0.5F, -0.5F, -0.5F),
						new Quaternionf(0, 0, 0, 1),
						new Vector3f(1f, 1f, 1f),
						new Quaternionf(0, 0, 0, 1)));
				blockState = world.getBlockState(result.getBlockPos());
				world.spawnEntity(z);
				holdingBlock = z;
				setHoldingBlock(castor);
				SSMUtil.teleport(holdingBlock, SSMUtil.getRelativePosition(castor, 2, 0, 0));
				// castor.setStackInHand(Hand.MAIN_HAND,castor.getWorld().getBlockState(result.getBlockPos()).getBlock().asItem().getDefaultStack());
				castor.addStatusEffect(
						new StatusEffectInstance(SSMStatusEffects.ENDERMAN_BLOCK_HOLDING, -1, 0, false, false, false));
				SSMScheduler.INSTANCE.submit(s -> {
					holdingTick(castor, holdingBlock);
				}, 1);
			}
		}
	}

	public void holdingTick(LivingEntity castor, DisplayEntity.BlockDisplayEntity holdingBlock) {
		if (castor.hasStatusEffect(SSMStatusEffects.ENDERMAN_BLOCK_HOLDING)) {
			if (holdingBlock == null) {
				castor.removeStatusEffect(SSMStatusEffects.ENDERMAN_BLOCK_HOLDING);
				return;
			}
			var zx = SSMUtil.getRelativePosition(castor.getEyePos(), castor.getYaw(), castor.getPitch(), 2, 0, 0);
			// ((ServerWorld) castor.getWorld()).spawnParticles(new DustParticleEffect(new
			// Color(255,100,255).getRGB(),0.5F),
			// zx.getX(), zx.getY(), zx.getZ(), 5, 0.2D, 0.2D, 0.2D, 0D);
			if (castor instanceof ServerPlayerEntity) {
				ServerPlayerEntity player = (ServerPlayerEntity) castor;
				player.networkHandler.sendPacket(new ParticleS2CPacket(
						new DustParticleEffect(new Color(200, 100, 200).getRGB(), 0.5F), true, true,
						zx.getX(), zx.getY(), zx.getZ(), 0.2F, 0.2F, 0.2F, 0, 10));
			}
			SSMUtil.teleport(holdingBlock, zx, castor.getYaw(), castor.getPitch());
			SSMScheduler.INSTANCE.submit(s -> {
				holdingTick(castor, holdingBlock);
			}, 1);
		} else {
			shootBlock(castor, holdingBlock, 0);
		}
	}

	public void shootBlock(LivingEntity castor, DisplayEntity.BlockDisplayEntity holdingBlock, int step) {
		if (!holdingBlock.isAlive())
			return;
		SuperSmashMobsAPI sp = (SuperSmashMobsAPI) castor;
		ServerWorld world = (ServerWorld) castor.getEntityWorld();
		MinecraftServer server = world.getServer();
		SSMUtil.teleport(holdingBlock,
				SSMUtil.getRelativePosition(holdingBlock, 0.5, 0, MathHelper.clamp(-0.02 * step, -1, -0.02)));
		var z = new CubicHitbox(server, holdingBlock, 1.5, 1.5).getLivingEntities();
		z.stream().filter(victim -> victim != castor).forEach(victim -> {
			SSMUtil.applyDamage(castor, victim, KnockbackType.POSITIONAL, sp.getKit().AttackDamage * 3F);
			world.playSound(null, holdingBlock.getBlockPos(), SoundEvents.ENTITY_WITHER_BREAK_BLOCK,
					SoundCategory.MASTER, 0.5f, 1.5f);
			((ServerWorld) holdingBlock.getEntityWorld()).spawnParticles(
					new BlockStateParticleEffect(ParticleTypes.BLOCK_CRUMBLE, holdingBlock.getBlockState()),
					holdingBlock.getX(), holdingBlock.getY() + 0.5, holdingBlock.getZ(),
					30, 0.5D, 0.2D, 0.5D, 0D);
			holdingBlock.kill((ServerWorld) holdingBlock.getEntityWorld());
			sp.setSkillCooldown(0, sp.getSkillCooldown(0) / 2);
		});
		ServerWorld blockWorld = (ServerWorld) holdingBlock.getEntityWorld();
		if (!blockWorld.getBlockState(holdingBlock.getBlockPos())
				.getCollisionShape(blockWorld, holdingBlock.getBlockPos()).isEmpty()) {
			holdingBlock.kill(blockWorld);
			world.playSound(null, holdingBlock.getBlockPos(), SoundEvents.ENTITY_WITHER_BREAK_BLOCK,
					SoundCategory.MASTER, 0.5f, 1.5f);
			blockWorld.spawnParticles(
					new BlockStateParticleEffect(ParticleTypes.BLOCK_CRUMBLE, holdingBlock.getBlockState()),
					holdingBlock.getX(), holdingBlock.getY() + 0.5, holdingBlock.getZ(),
					30, 0.5D, 0.2D, 0.5D, 0D);
		} else {
			world.spawnParticles(new DustParticleEffect(new Color(100, 100, 100).getRGB(), 1F),
					holdingBlock.getX(), holdingBlock.getY(), holdingBlock.getZ(), 1, 0D, 0D, 0D, 0D);
			SSMScheduler.INSTANCE.submit(s -> {
				shootBlock(castor, holdingBlock, step + 1);
			}, 1);
		}
	}

	public static void setHoldingBlock(LivingEntity castor) {
		MinecraftServer server = castor.getEntityWorld().getServer();
		SSMUtil.executeCommand(server,
				"disguise @s as minecraft:enderman {carriedBlockState:{Name:\""
						+ blockState.getRegistryEntry().getIdAsString() + "\"}}",
				server.getCommandSource().withSilent().withEntity(castor));
	}
}
