package com.sonicjumper.enhancedvisuals.api;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import com.sonicjumper.enhancedvisuals.Base;
import com.sonicjumper.enhancedvisuals.client.ClientEffects;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;

/**
 * For mods whose damage deserves its own look. On the server, taggers name a hit more precisely than its damage type,
 * such as the spell that dealt it and its element; the tags go to the client with the hit, where damage rules can match
 * them and a styler can pick its marks and screen effects. Neither runs on a server without Enhanced Visuals.
 */
public final class EnhancedVisualsAPI {
    private static final List<DamageTagger> TAGGERS = new CopyOnWriteArrayList<>();
    private static final List<DamageStyler> STYLERS = new CopyOnWriteArrayList<>();

    /** Names hits on the server. Every tagger's tags are kept. */
    public static void registerDamageTagger(DamageTagger tagger) { TAGGERS.add(Objects.requireNonNull(tagger)); }

    /** Styles hits on the client. The first styler to answer decides. */
    public static void registerDamageStyler(DamageStyler styler) { STYLERS.add(Objects.requireNonNull(styler)); }

    /**
     * Plays a style's screen effects and marks now, on the client thread, as for something that befell the player
     * without hurting them: a heal, a blessing. Scaled by the damage effect's intensity, and skipped when that is off.
     */
    public static void show(DamageStyle style) {
        // Only the client calls this, so the server never loads the client's classes
        if (style != null) ClientEffects.INSTANCE.show(style);
    }

    /** The hit's tags; used by Enhanced Visuals. */
    public static Set<String> tags(EntityLivingBase target, DamageSource source) {
        Set<String> tags = new LinkedHashSet<>();
        for (DamageTagger tagger : TAGGERS) {
            try {
                Collection<String> found = tagger.tags(target, source);
                if (found != null) for (String tag : found) if (tag != null && !tag.isEmpty() && tag.indexOf(',') < 0) tags.add(tag);
            } catch (RuntimeException e) {
                Base.log.error("Damage tagger {} failed", tagger, e);
            }
        }
        return tags;
    }

    /** The first styler's style for this hit, or null; used by Enhanced Visuals. */
    public static DamageStyle style(String damageType, Set<String> tags, float amount) {
        for (DamageStyler styler : STYLERS) {
            try {
                DamageStyle style = styler.style(damageType, tags, amount);
                if (style != null) return style;
            } catch (RuntimeException e) {
                Base.log.error("Damage styler {} failed", styler, e);
            }
        }
        return null;
    }

    public interface DamageTagger {
        /** The hit's tags, such as a spell's id, or null or an empty list for none. Runs on the server thread. */
        Collection<String> tags(EntityLivingBase target, DamageSource source);
    }

    public interface DamageStyler {
        /**
         * How a hit looks, or null to leave it to the damage rules and later stylers. Runs on the client thread. The tags
         * are empty when no tagger named the hit; the amount is the damage taken.
         */
        DamageStyle style(String damageType, Set<String> tags, float amount);
    }

    private EnhancedVisualsAPI() {}
}
