package org.karn.supersmashmobs.kit.Creeper;

import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Items;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import org.karn.supersmashmobs.SuperSmashMobsAPI;
import org.karn.supersmashmobs.game.KnockbackType;
import org.karn.supersmashmobs.game.SSMScheduler;
import org.karn.supersmashmobs.hitbox.SphereHitbox;
import org.karn.supersmashmobs.kit.Skill;
import org.karn.supersmashmobs.registry.SSMStatusEffects;
import org.karn.supersmashmobs.util.SSMUtil;

import java.awt.*;

public class CreeperSkillA extends Skill {
	public static final String skillID = "creeperskill_a";
	public static final String skillName = "?¬ë¦¬???¤í‚¬A";
	public static final int cooldown = 60;

	public CreeperSkillA() {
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
		var z = new ItemEntity(world, castor.getX(), castor.getEyeY(), castor.getZ(),
				Items.GUNPOWDER.getDefaultStack());
		world.spawnEntity(z);
		z.setVelocity(castor.getRotationVector());
		z.setPickupDelayInfinite();
		z.setCustomName(Text.of(castor.getUuidAsString()));
		world.playSound(null, castor.getBlockPos(), SoundEvents.ENTITY_CREEPER_HURT, SoundCategory.MASTER, 0.75f,
				0.75f);
		world.playSound(null, castor.getBlockPos(), SoundEvents.ENTITY_SNOWBALL_THROW, SoundCategory.MASTER, 0.75f, 1f);
		checkVictim(castor, z);

		setSkillACooldown(castor);
	}

	public static void checkVictim(LivingEntity castor, ItemEntity entity) {
		if (!entity.isAlive())
			return;
		SuperSmashMobsAPI sp = (SuperSmashMobsAPI) castor;
		MinecraftServer server = castor.getEntityWorld().getServer();
		var z = new SphereHitbox(server, entity, 1).getLivingEntities().stream().filter(victim -> victim != castor);
		if (z.findAny().isPresent()) {
			explode(castor, entity);
		}
		if (entity.isOnGround()) {
			explode(castor, entity);
		} else {
			((ServerWorld) castor.getEntityWorld()).spawnParticles(
					new DustParticleEffect(new Color(100, 200, 50).getRGB(), 0.75F),
					entity.getX(), entity.getY(), entity.getZ(), 3, 0D, 0D, 0D, 0D);
			SSMScheduler.INSTANCE.submit(s -> {
				checkVictim(castor, entity);
			}, 1);
		}
	}

	public static void explode(LivingEntity castor, ItemEntity entity) {
		SuperSmashMobsAPI sp = (SuperSmashMobsAPI) castor;
		ServerWorld world = (ServerWorld) castor.getEntityWorld();
		MinecraftServer server = world.getServer();
		if (castor.hasStatusEffect(SSMStatusEffects.CREEPER_CHARGE)) {
			world.spawnParticles(new DustParticleEffect(new Color(100, 200, 100).getRGB(), 0.5F),
					entity.getX(), entity.getY(), entity.getZ(), 70, 1D, 1D, 1D, 0D);
			world.spawnParticles(new DustParticleEffect(new Color(160, 160, 255).getRGB(), 0.5F),
					entity.getX(), entity.getY(), entity.getZ(), 70, 1D, 1D, 1D, 0D);
			world.spawnParticles(ParticleTypes.EXPLOSION,
					entity.getX(), entity.getY(), entity.getZ(), 1, 0D, 0D, 0D, 0D);
			world.playSound(null, castor.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE.value(),
					SoundCategory.MASTER, 0.75f, 1f);
			var y = new SphereHitbox(server, entity, 3).getLivingEntities();
			y.stream().filter(victim -> victim != castor).forEach(victim -> {
				SSMUtil.applyDamage(castor, victim, KnockbackType.POSITIONAL, sp.getKit().AttackDamage * 1.25F);
				entity.kill((ServerWorld) entity.getEntityWorld());
			});
			castor.removeStatusEffect(SSMStatusEffects.CREEPER_CHARGE);
		} else {
			world.spawnParticles(new DustParticleEffect(new Color(100, 100, 100).getRGB(), 0.5F),
					entity.getX(), entity.getY(), entity.getZ(), 30, 0.5D, 0.5D, 0.5D, 0D);
			world.spawnParticles(new DustParticleEffect(new Color(100, 200, 100).getRGB(), 0.5F),
					entity.getX(), entity.getY(), entity.getZ(), 30, 0.5D, 0.5D, 0.5D, 0D);
			world.spawnParticles(ParticleTypes.EXPLOSION,
					entity.getX(), entity.getY(), entity.getZ(), 1, 0D, 0D, 0D, 0D);
			world.playSound(null, castor.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE.value(),
					SoundCategory.MASTER, 0.75f, 2f);
			var y = new SphereHitbox(server, entity, 2.5).getLivingEntities();
			y.stream().filter(victim -> victim != castor).forEach(victim -> {
				SSMUtil.applyDamage(castor, victim, KnockbackType.POSITIONAL, sp.getKit().AttackDamage);
				entity.kill((ServerWorld) entity.getEntityWorld());
			});
		}
		entity.kill((ServerWorld) entity.getEntityWorld());
	}
}
