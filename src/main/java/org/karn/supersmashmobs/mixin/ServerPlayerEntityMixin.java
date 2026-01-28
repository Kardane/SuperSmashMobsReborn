package org.karn.supersmashmobs.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.world.GameMode;
import org.karn.supersmashmobs.SuperSmashMobs;
import org.karn.supersmashmobs.SuperSmashMobsAPI;
import org.karn.supersmashmobs.game.*;
import org.karn.supersmashmobs.kit.Kit;
import org.karn.supersmashmobs.kit.None.NoneKit;
import org.karn.supersmashmobs.mixin.accessor.PlayerInventoryAccessor;
import org.karn.supersmashmobs.registry.SSMAttributes;
import org.karn.supersmashmobs.util.SSMMessage;
import org.karn.supersmashmobs.util.SSMUtil;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.entity.EntityType;
import net.minecraft.registry.Registries;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import xyz.nucleoid.disguiselib.DisguiseUtils;

import static org.karn.supersmashmobs.game.MainGame.announceStyle;

@Mixin(ServerPlayerEntity.class)
public class ServerPlayerEntityMixin implements SuperSmashMobsAPI {
	@Shadow
	@Final
	public MinecraftServer server;
	ServerPlayerEntity player = (ServerPlayerEntity) (Object) this;

	private Kit kit = new NoneKit();
	private int attackCooldown = 0;
	private double knockbackValue = 0;
	private int currentSmashGauge = 0;
	private int life = -1;
	private boolean canJump = true;
	private int[] skillCooldowns = new int[4];
	private int afkTimer = 0;

	private static final double SMASH_GAUGE_RETENTION = 0.9;
	private static final int RESPAWN_HEALTH = 999;
	private static final int RESPAWN_HEAL_AMOUNT = 999999;

	@Override
	public int getAfkTimer() {
		return this.afkTimer;
	}

	@Override
	public void setAfkTimer(int timer) {
		this.afkTimer = timer;
	}

	@Override
	public int getSkillCooldown(int slot) {
		if (slot >= 0 && slot < 4) {
			return this.skillCooldowns[slot];
		}
		return 0;
	}

	@Override
	public void setSkillCooldown(int slot, int cooldown) {
		if (slot >= 0 && slot < 4) {
			this.skillCooldowns[slot] = cooldown;
		}
	}

	@Override
	public int getAttackCooldown() {
		return this.attackCooldown;
	}

	@Override
	public void setAttackCooldown(int cooldown) {
		this.attackCooldown = cooldown;
	}

	@Override
	public int getSmashGauge() {
		return this.currentSmashGauge;
	}

	@Override
	public void setSmashGauge(int gauge) {
		this.currentSmashGauge = gauge;
	}

	@Override
	public int getLife() {
		return this.life;
	}

	@Override
	public void setLife(int life) {
		this.life = life;
	}

	@Override
	public double getKnockbackValue() {
		return this.knockbackValue;
	}

	@Override
	public void setKnockbackValue(double value) {
		this.knockbackValue = value;
	}

	@Override
	public boolean canJump() {
		return this.canJump;
	}

	@Override
	public void setCanJump(boolean canJump) {
		this.canJump = canJump;
	}

	@Override
	public Kit getKit() {
		return this.kit;
	}

	@Override
	public boolean hasKit() {
		return this.kit != null;
	}

	@Override
	public void setKit(Kit kit) {
		this.kit = kit;
		player.getAttributeInstance(EntityAttributes.MAX_HEALTH).setBaseValue(kit.Health);
		player.setHealth(kit.Health);
		player.getAttributeInstance(SSMAttributes.HEALTH_REGEN).setBaseValue(kit.HealthRegen);
		player.getAttributeInstance(SSMAttributes.WEIGHT).setBaseValue(kit.KnockbackMultiplier);
		player.getAttributeInstance(SSMAttributes.ATTACK_SPEED).setBaseValue(kit.AttackSpeed);
		player.getAttributeInstance(SSMAttributes.ATTACK_DMG).setBaseValue(kit.AttackDamage);
		player.getAttributeInstance(EntityAttributes.ATTACK_DAMAGE).setBaseValue(kit.AttackDamage);
		player.getAttributeInstance(EntityAttributes.MOVEMENT_SPEED).setBaseValue(kit.Speed);
		// player.getAttributeInstance(EntityAttributes.SCALE).setBaseValue(kit.Scale);
		player.getAttributeInstance(EntityAttributes.SAFE_FALL_DISTANCE).setBaseValue(999);
		player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, -1, 99, false, false));
		DisguiseUtils.disguise(player, kit.disguiseType);
	}

	@Inject(method = "tick", at = @At("TAIL"))
	public void SSM$mainTick(CallbackInfo ci) {
		// if(player.getJob() == null) return;
		PlayerTick.main(player);
		if (attackCooldown > 0)
			attackCooldown--;
		// player.sendMessage(Text.of("Knockback Value: " + (int)
		// Math.floor(knockbackValue)), true);
	}

	@Inject(method = "damage", at = @At("TAIL"), cancellable = true)
	private void SSM$addHurtValue(ServerWorld world, DamageSource source, float amount,
			CallbackInfoReturnable<Boolean> cir) {
		if (!this.hasKit())
			return;

		if (player.isCreative() || player.isSpectator())
			return;
		if (source.isOf(DamageTypes.GENERIC_KILL))
			return;
		if (source.isOf(DamageTypes.FIREWORKS) || source.isOf(DamageTypes.FALL)
				|| player.isTeammate(source.getAttacker()) || player.isTeammate(source.getSource())) {
			cir.setReturnValue(false);
		} else {
			if (!player.getEntityWorld().isClient() && player.hurtTime == 10) {
				float finalAmount = (float) (amount * 100 / player.getAttributeValue(SSMAttributes.PROTECTION));
				if (!source.isOf(DamageTypes.GENERIC)) {
					KnockbackType x;
					if (source.getAttacker() != null) {
						x = KnockbackType.ATTACKER_FORWARD;
					} else {
						x = KnockbackType.NONE;
					}
					SSMKnockback knockback = new SSMKnockback(source, player, finalAmount, x, (int) finalAmount);
					knockback.applyKnockback();
				}
				kit.playHurtSound(player);
				this.afkTimer = 0;
				if (source.getAttacker() instanceof ServerPlayerEntity) {
					ServerPlayerEntity attacker = (ServerPlayerEntity) source.getAttacker();
					SuperSmashMobsAPI p = (SuperSmashMobsAPI) attacker;
					p.setAfkTimer(0);
				}

				if (SuperSmashMobs.debug)
					SSMMessage.sendAll(server, Text.empty().append(player.getName())
							.append(" - HP: ")
							.append(player.getHealth() + " | DMG: ")
							.append(finalAmount + " | Knockback: ")
							.append(String.valueOf((int) getKnockbackValue())));

				if (player.getHealth() - finalAmount <= 0) {
					if (!player.isSpectator() && MainGame.isPlaying) {
						player.setHealth(RESPAWN_HEALTH);
						player.heal(RESPAWN_HEAL_AMOUNT);

						setKnockbackValue(0);
						setSmashGauge((int) (getSmashGauge() * SMASH_GAUGE_RETENTION));
						player.changeGameMode(GameMode.SPECTATOR);
						((ServerWorld) player.getEntityWorld()).spawnParticles(ParticleTypes.EXPLOSION, player.getX(),
								player.getY() + player.getHeight() / 2, player.getZ(), 1, 0, 0, 0, 0);

						player.setPos(0, 80, 0);

						SSMUtil.playSoundToAll(server, SoundEvent.of(Identifier.of("supersmashmobs", "death2")),
								SoundCategory.MASTER, 0.75f, 1.0f);
						SSMUtil.playSoundToAll(server, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.MASTER,
								0.75f,
								1.0f);

						setLife(getLife() - 1);
						if (life > 0) {
							SSMMessage.sendAll(server, Text.empty()
									.append(Text.of("[!] ")).setStyle(announceStyle)
									.append(player.getName()).setStyle(announceStyle)
									.append(Text.of("이(가) 사망했습니다! 남은 목숨: " + life + "개")).setStyle(announceStyle));
							SSMMessage.sendPersonal(player,
									Text.empty().append(Text.of("[!] 5초후 다시 부활합니다.")).setStyle(announceStyle));
							SSMScheduler.INSTANCE.submit(s -> {
								player.changeGameMode(GameMode.ADVENTURE);
								MainGame.spawnPlayer(server, player);
								player.addStatusEffect(
										new StatusEffectInstance(StatusEffects.INVISIBILITY, 60, 0, false, false));
							}, 100);
						} else {
							player.kill((ServerWorld) player.getEntityWorld());
							player.changeGameMode(GameMode.ADVENTURE);
						}
					}
				} else {
					player.setHealth(player.getHealth() - amount);
				}
			}
		}
	}

	@Inject(method = "attack", at = @At("HEAD"), cancellable = true)
	private void SSM$tryAttack(Entity target, CallbackInfo ci) {
		if (!this.hasKit())
			return;
		if (!player.getEntityWorld().isClient() && !player.isSpectator()) {
			if (attackCooldown <= 0) {
				target.damage((ServerWorld) player.getEntityWorld(), player.getDamageSources().playerAttack(player),
						(float) player.getAttributeValue(SSMAttributes.ATTACK_DMG));
				attackCooldown = kit.AttackSpeed;
			}
			ci.cancel();
		}
	}

	@Inject(method = "dropSelectedItem", at = @At("HEAD"), cancellable = true)
	private void SSM$dropItem(boolean entireStack, CallbackInfo ci) {
		ci.cancel();
		PlayerInventoryAccessor accessor = (PlayerInventoryAccessor) player.getInventory();
		int selected = accessor.getSelectedSlot();
		player.getInventory().setStack(selected, player.getMainHandStack().copy());
	}
}
