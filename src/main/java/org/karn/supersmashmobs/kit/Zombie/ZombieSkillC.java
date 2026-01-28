package org.karn.supersmashmobs.kit.Zombie;

import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.Items;
import net.minecraft.particle.DustParticleEffect;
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

public class ZombieSkillC extends Skill {
	public static final String skillID = "zombieskill_c";
	public static final String skillName = "ì¢€ë¹??¤í‚¬C";
	public static final int cooldown = 220;

	public ZombieSkillC() {
		super(skillID, skillName, cooldown);
	}

	@Override
	public void useSkill(LivingEntity castor) {
		if (!SSMUtil.ableToUseSkill(castor))
			return;
		SuperSmashMobsAPI sp = (SuperSmashMobsAPI) castor;
		if (sp.getSkillCooldown(2) > 0)
			return;

		castor.addStatusEffect(new StatusEffectInstance(SSMStatusEffects.SOFT_CHANNELING, 40, 19, false, false, false));
		for (int i = 0; i < 20; i++) {
			int finalI = i;
			SSMScheduler.INSTANCE.submit(server -> {
				if (SSMUtil.ableToUseSkill(castor))
					shootFlesh(castor, finalI);
			}, i * 2 + 1);
		}

		setSkillCCooldown(castor);
	}

	public void shootFlesh(LivingEntity castor, int i) {
		ServerWorld world = (ServerWorld) castor.getEntityWorld();
		var z = new ItemEntity(world, castor.getX(), castor.getY() + 1, castor.getZ(),
				Items.ROTTEN_FLESH.getDefaultStack());
		world.spawnEntity(z);
		z.setPos(castor.getX(), castor.getY() + 1, castor.getZ());
		z.setVelocity(castor.getRotationVector().add((Math.random() - 0.5) * 0.5, 0.25, (Math.random() - 0.5) * 0.5));
		z.setPickupDelayInfinite();
		z.setCustomName(Text.of(i + castor.getUuidAsString()));
		world.playSound(null, castor.getBlockPos(), SoundEvents.ENTITY_PLAYER_BURP, SoundCategory.MASTER, 0.75f, 0.75f);
		checkVictim(castor, z);
	}

	public static void checkVictim(LivingEntity castor, ItemEntity entity) {
		if (!entity.isAlive())
			return;
		ServerWorld world = (ServerWorld) castor.getEntityWorld();
		SuperSmashMobsAPI sp = (SuperSmashMobsAPI) castor;
		var z = new SphereHitbox(world.getServer(), entity, 1).getLivingEntities();
		z.stream().filter(victim -> victim != castor).forEach(victim -> {
			SSMUtil.applyDamage(castor, victim, KnockbackType.POSITIONAL, sp.getKit().AttackDamage * 0.1F);
			entity.kill((ServerWorld) entity.getEntityWorld());
		});
		if (entity.isOnGround()) {
			entity.kill((ServerWorld) entity.getEntityWorld());
		} else {
			world.spawnParticles(new DustParticleEffect(new Color(100, 50, 0).getRGB(), 0.5F),
					entity.getX(), entity.getY(), entity.getZ(), 3, 0D, 0D, 0D, 0D);
			SSMScheduler.INSTANCE.submit(s -> {
				checkVictim(castor, entity);
			}, 1);
		}
	}
}
