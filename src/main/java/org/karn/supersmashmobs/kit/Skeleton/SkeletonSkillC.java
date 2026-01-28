package org.karn.supersmashmobs.kit.Skeleton;

import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.explosion.ExplosionBehavior;
import org.karn.supersmashmobs.SuperSmashMobsAPI;
import org.karn.supersmashmobs.game.KnockbackType;
import org.karn.supersmashmobs.game.SSMKnockback;
import org.karn.supersmashmobs.hitbox.CubicHitbox;
import org.karn.supersmashmobs.hitbox.SphereHitbox;
import org.karn.supersmashmobs.kit.Skill;
import org.karn.supersmashmobs.registry.SSMAttributes;
import org.karn.supersmashmobs.util.SSMUtil;

public class SkeletonSkillC extends Skill {
	public static final String skillID = "skeletonskill_c";
	public static final String skillName = "?¤ì¼ˆ?ˆí†¤ ?¤í‚¬C";
	public static final int cooldown = 140;

	public SkeletonSkillC() {
		super(skillID, skillName, cooldown);
	}

	@Override
	public void useSkill(LivingEntity castor) {
		if (!SSMUtil.ableToUseSkill(castor))
			return;
		SuperSmashMobsAPI sp = (SuperSmashMobsAPI) castor;
		if (sp.getSkillCooldown(2) > 0)
			return;

		ServerWorld world = (ServerWorld) castor.getEntityWorld();
		for (int i = 0; i < 16; i++) {
			var z = new ItemEntity(world, castor.getX(), castor.getY(), castor.getZ(),
					Items.BONE.getDefaultStack());
			world.spawnEntity(z);
			z.setPos(castor.getX(), castor.getY() + 1, castor.getZ());
			z.setVelocity(new Vec3d(Math.random() - 0.5, Math.random(), Math.random() - 0.5));
			z.setPickupDelayInfinite();
			z.setCustomName(Text.of(String.valueOf(i)));
		}
		var z = new SphereHitbox(world.getServer(), castor, 5).getLivingEntities();
		z.forEach(e -> {
			SSMUtil.applyDamage(castor, e, KnockbackType.POSITIONAL, sp.getKit().AttackDamage * 5, 0, 0.5);
		});
		world.playSound(null, castor.getX(), castor.getY(), castor.getZ(), SoundEvents.ENTITY_GENERIC_EXPLODE,
				SoundCategory.MASTER, 0.5F, 2F);
		world.spawnParticles(ParticleTypes.EXPLOSION, castor.getX(), castor.getY() + 1, castor.getZ(), 1, 0, 0, 0, 0);

		setSkillCCooldown(castor);

	}
}
