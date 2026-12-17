package com.sonicjumper.enhancedvisuals.api;

import net.minecraft.util.ResourceLocation;

/**
 * How a hit looks: the marks it leaves and what else happens on the screen. Anything left unset is up to the damage
 * rules, or doesn't happen. Strengths run from 0 to 1 and are scaled by the damage effect's intensity setting; durations
 * are in ticks, and every effect fades out over its duration. A damage rule that checks the hit's tags keeps its own
 * marks and color, but the screen effects still play. {@link EnhancedVisualsAPI#show} plays a style without a hit.
 */
public final class DamageStyle {
    public String mark;
    public Integer color;
    public float flash, warmth, drain, slip, shock, glow;
    public int flashTicks, warmthTicks, drainTicks, slipTicks, shockTicks, glowTicks, warmthColor, rimColor, shockColor, glowColor;
    public ResourceLocation overlay;
    public float overlayStrength;
    public int overlayTicks, overlayColor = 0xFFFFFF;

    /** Marks from this set (splatter, fire, crackle, spores...), or none for no marks. */
    public DamageStyle mark(String mark) { this.mark = mark; return this; }

    /** The marks' color, 0xRRGGBB. */
    public DamageStyle color(int rgb) { this.color = rgb & 0xFFFFFF; return this; }

    /** A white flash over the whole screen. */
    public DamageStyle flash(float strength, int ticks) { flash = strength; flashTicks = ticks; return this; }

    /** The picture brightens towards this color, as in a glare of colored light. */
    public DamageStyle warmth(int rgb, float strength, int ticks) {
        warmthColor = rgb & 0xFFFFFF; warmth = strength; warmthTicks = ticks; return this;
    }

    /** Color drains out of the picture; at full strength it is grey. Needs shaders. */
    public DamageStyle drain(float strength, int ticks) { drain = strength; drainTicks = ticks; return this; }

    /**
     * The picture's red and blue slip apart sideways, at full strength by half a percent of the screen's width, inside a
     * rim of this color. The slip needs shaders; the rim does not.
     */
    public DamageStyle slip(int rimRgb, float strength, int ticks) {
        rimColor = rimRgb & 0xFFFFFF; slip = strength; slipTicks = ticks; return this;
    }

    /**
     * An electric jolt in this color: the picture jumps, the world's outlines light up and arcs crackle in from the
     * edges, all strobing. Keep it short. Needs shaders.
     */
    public DamageStyle shock(int rgb, float strength, int ticks) {
        shockColor = rgb & 0xFFFFFF; shock = strength; shockTicks = ticks; return this;
    }

    /** A soft halo of this color's light around the screen's edges, which swells and fades again, as for a blessing. */
    public DamageStyle glow(int rgb, float strength, int ticks) {
        glowColor = rgb & 0xFFFFFF; glow = strength; glowTicks = ticks; return this;
    }

    /** A full-screen texture, stretched to the screen and tinted with this color, such as frost on a window. */
    public DamageStyle overlay(ResourceLocation texture, int rgb, float strength, int ticks) {
        overlay = texture; overlayColor = rgb & 0xFFFFFF; overlayStrength = strength; overlayTicks = ticks; return this;
    }
}
