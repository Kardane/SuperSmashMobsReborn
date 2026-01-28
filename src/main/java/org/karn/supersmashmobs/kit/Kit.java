package org.karn.supersmashmobs.kit;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Util;
import org.jetbrains.annotations.Nullable;
import org.karn.supersmashmobs.registry.SSMRegistries;
import org.karn.supersmashmobs.util.SSMUtil;

public abstract class Kit {
	public EntityType disguiseType;
	public String jobID;
	public String displayName;

	public int Health;
	public int HealthRegen;
	public int KnockbackMultiplier;
	public int AttackSpeed;
	public Float AttackDamage;
	public Float Speed;
	public Float Scale;

	public Skill skillA;
	public Skill skillB;
	public Skill skillC;
	public Skill skillD;

	public @Nullable Skill basicRangedAttack;
	public @Nullable Skill basicHoldAttack;

	public int SmashGauge = 100;

	private @Nullable String translationKey;

	public Kit(EntityType disguiseType, String jobID,
			int health, int healthRegen, int knockbackMultiplier,
			int attackSpeed, Float attackDamage, Float speed,
			Skill skillA, Skill skillB, Skill skillC, Skill skillD, int SmashGauge) {
		this.disguiseType = disguiseType;
		this.jobID = jobID;
		this.Health = health;
		this.HealthRegen = healthRegen;
		this.KnockbackMultiplier = knockbackMultiplier;
		this.AttackSpeed = attackSpeed;
		this.AttackDamage = attackDamage;
		this.Speed = speed;
		this.skillA = skillA;
		this.skillB = skillB;
		this.skillC = skillC;
		this.skillD = skillD;
		this.Scale = 1f;
		this.SmashGauge = SmashGauge;
	}

	public Kit(EntityType disguiseType, String jobID,
			int health, int healthRegen, int knockbackMultiplier,
			int attackSpeed, Float attackDamage, Float Scale, Float speed,
			Skill skillA, Skill skillB, Skill skillC, Skill skillD, int SmashGauge) {
		this.disguiseType = disguiseType;
		this.jobID = jobID;
		this.Health = health;
		this.HealthRegen = healthRegen;
		this.KnockbackMultiplier = knockbackMultiplier;
		this.AttackSpeed = attackSpeed;
		this.AttackDamage = attackDamage;
		this.Speed = speed;
		this.skillA = skillA;
		this.skillB = skillB;
		this.skillC = skillC;
		this.skillD = skillD;
		this.Scale = Scale;
		this.SmashGauge = SmashGauge;
	}

	public Kit(EntityType disguiseType, String jobID,
			int health, int healthRegen, int knockbackMultiplier,
			int attackSpeed, Float attackDamage, Float speed,
			Skill skillA, Skill skillB, Skill skillC, Skill skillD, @Nullable Skill basicRangedAttack) {
		this.disguiseType = disguiseType;
		this.jobID = jobID;
		this.Health = health;
		this.HealthRegen = healthRegen;
		this.KnockbackMultiplier = knockbackMultiplier;
		this.AttackSpeed = attackSpeed;
		this.AttackDamage = attackDamage;
		this.Speed = speed;
		this.skillA = skillA;
		this.skillB = skillB;
		this.skillC = skillC;
		this.skillD = skillD;
		this.basicRangedAttack = basicRangedAttack;
	}

	public String getTranslationKey() {
		if (translationKey == null)
			translationKey = Util.createTranslationKey("kit", SSMRegistries.KIT.getId(this));
		return translationKey;
	}

	public boolean isRanged() {
		return false;
	}

	public boolean hasHoldingAttack() {
		return false;
	}

	public int getMaxSmashGauge() {
		return SmashGauge;
	}

	public String getDisguiseId() {
		return disguiseType.getTranslationKey().substring(17);
	}

	public void playHurtSound(LivingEntity entity) {
		var server = entity.getEntityWorld().getServer();
		SSMUtil.executeCommand(server,
				"execute as @s at @s run playsound entity." + getDisguiseId() + ".hurt master @a ~ ~ ~ 1 1",
				server.getCommandSource().withSilent().withEntity(entity));
	}

	public String getDisplayName() {
		return displayName;
	}
}
