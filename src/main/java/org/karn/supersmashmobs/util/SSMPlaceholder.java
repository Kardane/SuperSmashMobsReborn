package org.karn.supersmashmobs.util;

import eu.pb4.placeholders.api.PlaceholderResult;
import eu.pb4.placeholders.api.Placeholders;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.karn.supersmashmobs.SuperSmashMobsAPI;
import org.karn.supersmashmobs.registry.SSMAttributes;

import java.awt.*;

import static org.karn.supersmashmobs.SuperSmashMobs.MODID;

public class SSMPlaceholder {
    public static void register() {
        Placeholders.register(Identifier.of(MODID, "type"), (ctx, arg) -> {
            if(!ctx.hasPlayer()) return PlaceholderResult.invalid("None");
            var sp = (SuperSmashMobsAPI) ctx.player();
            return PlaceholderResult.value(sp.getKit().disguiseType.getName());
        });

        Placeholders.register(Identifier.of(MODID, "stat_regen"), (ctx, arg) -> {
            if(!ctx.hasPlayer()) return PlaceholderResult.invalid("-");
            return PlaceholderResult.value(String.valueOf((int)ctx.player().getAttributeValue(SSMAttributes.HEALTH_REGEN)));
        });

        Placeholders.register(Identifier.of(MODID, "stat_weight"), (ctx, arg) -> {
            if(!ctx.hasPlayer()) return PlaceholderResult.invalid("-");
            return PlaceholderResult.value(String.valueOf((int)ctx.player().getAttributeValue(SSMAttributes.WEIGHT)));
        });

        Placeholders.register(Identifier.of(MODID, "stat_protection"), (ctx, arg) -> {
            if(!ctx.hasPlayer()) return PlaceholderResult.invalid("-");
            return PlaceholderResult.value(String.valueOf((int)ctx.player().getAttributeValue(SSMAttributes.PROTECTION)));
        });

        Placeholders.register(Identifier.of(MODID, "stat_attack_speed"), (ctx, arg) -> {
            if(!ctx.hasPlayer()) return PlaceholderResult.invalid("-");
            return PlaceholderResult.value(String.valueOf(Math.floor(ctx.player().getAttributeValue(SSMAttributes.ATTACK_SPEED) * 100)/100));
        });

        Placeholders.register(Identifier.of(MODID, "stat_attack_dmg"), (ctx, arg) -> {
            if(!ctx.hasPlayer()) return PlaceholderResult.invalid("-");
            return PlaceholderResult.value(String.valueOf(ctx.player().getAttributeValue(SSMAttributes.ATTACK_DMG)));
        });

        Placeholders.register(Identifier.of(MODID, "stat_speed"), (ctx, arg) -> {
            if(!ctx.hasPlayer()) return PlaceholderResult.invalid("-");
            return PlaceholderResult.value(String.valueOf(Math.floor(ctx.player().getAttributeValue(EntityAttributes.MOVEMENT_SPEED) * 100)/10));
        });

        Placeholders.register(Identifier.of(MODID, "life"), (ctx, arg) -> {
            if(!ctx.hasPlayer()) return PlaceholderResult.invalid("-");
            var sp = (SuperSmashMobsAPI) ctx.player();
            var z = sp.getLife();
            if (z > 3) return PlaceholderResult.value(Text.empty().append(String.valueOf(z)).setStyle(Style.EMPTY.withColor(Formatting.GREEN)));
            else if (z > 2) return PlaceholderResult.value(Text.empty().append(String.valueOf(z)).setStyle(Style.EMPTY.withColor(Formatting.YELLOW)));
            else if (z > 1) return PlaceholderResult.value(Text.empty().append(String.valueOf(z)).setStyle(Style.EMPTY.withColor(Formatting.GOLD)));
            else return PlaceholderResult.value(Text.empty().append(String.valueOf(z)).setStyle(Style.EMPTY.withColor(Formatting.RED)));
        });

        Placeholders.register(Identifier.of(MODID, "knockback"), (ctx, arg) -> {
            if(!ctx.hasPlayer()) return PlaceholderResult.invalid("-");
            var sp = (SuperSmashMobsAPI) ctx.player();
            var z = (int) Math.floor(sp.getKnockbackValue());
            if (z > 200) return PlaceholderResult.value(Text.empty().append(String.valueOf(z)).setStyle(Style.EMPTY.withColor(Formatting.RED)));
            else if (z > 150) return PlaceholderResult.value(Text.empty().append(String.valueOf(z)).setStyle(Style.EMPTY.withColor(new Color(255,150,150).getRGB())));
            else if (z > 100) return PlaceholderResult.value(Text.empty().append(String.valueOf(z)).setStyle(Style.EMPTY.withColor(new Color(255,200,200).getRGB())));
            else return PlaceholderResult.value(Text.empty().append(String.valueOf(z)).setStyle(Style.EMPTY.withColor(Formatting.WHITE)));
        });

        Placeholders.register(Identifier.of(MODID, "kit"), (ctx, arg) -> {
            if(!ctx.hasPlayer()) return PlaceholderResult.invalid("-");
            var sp = (SuperSmashMobsAPI) ctx.player();
            return PlaceholderResult.value(sp.getKit().jobID);
        });

        Placeholders.register(Identifier.of(MODID, "smash_gauge"), (ctx, arg) -> {
            if(!ctx.hasPlayer()) return PlaceholderResult.invalid("-");
            var sp = (SuperSmashMobsAPI) ctx.player();
            var z = (double)sp.getSmashGauge()/(double)sp.getKit().getMaxSmashGauge()*100;
            return PlaceholderResult.value(String.valueOf((int)z));
        });

        Placeholders.register(Identifier.of(MODID, "skill_a_cooldown"), (ctx, arg) -> {
            if(!ctx.hasPlayer()) return PlaceholderResult.invalid("-");
            var sp = (SuperSmashMobsAPI) ctx.player();
            var z = (double) sp.getSkillCooldown(0)/20;
            if (z==0) return PlaceholderResult.value("");
            if (z<1) return PlaceholderResult.value(String.valueOf(Math.ceil(z*10)/10));
            else return PlaceholderResult.value(String.valueOf((int)z));
        });

        Placeholders.register(Identifier.of(MODID, "skill_b_cooldown"), (ctx, arg) -> {
            if(!ctx.hasPlayer()) return PlaceholderResult.invalid("-");
            var sp = (SuperSmashMobsAPI) ctx.player();
            var z = (double) sp.getSkillCooldown(1)/20;
            if (z==0) return PlaceholderResult.value("");
            if (z<1) return PlaceholderResult.value(String.valueOf(Math.ceil(z*10)/10));
            else return PlaceholderResult.value(String.valueOf((int)z));
        });

        Placeholders.register(Identifier.of(MODID, "skill_c_cooldown"), (ctx, arg) -> {
            if(!ctx.hasPlayer()) return PlaceholderResult.invalid("-");
            var sp = (SuperSmashMobsAPI) ctx.player();
            var z = (double) sp.getSkillCooldown(2)/20;
            if (z==0) return PlaceholderResult.value("");
            if (z<1) return PlaceholderResult.value(String.valueOf(Math.ceil(z*10)/10));
            else return PlaceholderResult.value(String.valueOf((int)z));
        });

        Placeholders.register(Identifier.of(MODID, "skill_d_cooldown"), (ctx, arg) -> {
            if(!ctx.hasPlayer()) return PlaceholderResult.invalid("-");
            var sp = (SuperSmashMobsAPI) ctx.player();
            var z = (double) sp.getSkillCooldown(3)/20;
            if (z==0) return PlaceholderResult.value("");
            if (z<1) return PlaceholderResult.value(String.valueOf(Math.ceil(z*10)/10));
            else return PlaceholderResult.value(String.valueOf((int)z));
        });

        Placeholders.register(Identifier.of(MODID, "kitname"), (ctx, arg) -> {
            if(!ctx.hasPlayer()) return PlaceholderResult.invalid("무능??);
            var sp = (SuperSmashMobsAPI) ctx.player();
            return PlaceholderResult.value(sp.getKit().getDisplayName());
        });
    }
}
