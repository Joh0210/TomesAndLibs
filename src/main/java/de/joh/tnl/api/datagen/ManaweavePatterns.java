package de.joh.tnl.api.datagen;

import net.minecraft.resources.ResourceLocation;

/**
 * The manaweaving patterns of Mana and Artifice ({@code mna:manaweave_patterns/<name>}), for
 * {@link ItemAndPatternRecipeBuilder#patterns}.
 * @author Joh0210
 */
public final class ManaweavePatterns {
    public static final ResourceLocation BACKSLASH = pattern("backslash");
    public static final ResourceLocation BOLT = pattern("bolt");
    public static final ResourceLocation CIRCLE = pattern("circle");
    public static final ResourceLocation DIAMOND = pattern("diamond");
    public static final ResourceLocation HOURGLASS = pattern("hourglass");
    public static final ResourceLocation INFINITY = pattern("infinity");
    public static final ResourceLocation INVERTED_SPLIT_TRIANGLE = pattern("inverted_split_triangle");
    public static final ResourceLocation INVERTED_TRIANGLE = pattern("inverted_triangle");
    public static final ResourceLocation KNOT = pattern("knot");
    public static final ResourceLocation KNOT2 = pattern("knot2");
    public static final ResourceLocation KNOT3 = pattern("knot3");
    public static final ResourceLocation KNOT4 = pattern("knot4");
    public static final ResourceLocation SLASH = pattern("slash");
    public static final ResourceLocation SPLIT_TRIANGLE = pattern("split_triangle");
    public static final ResourceLocation SQUARE = pattern("square");
    public static final ResourceLocation STAR = pattern("star");
    public static final ResourceLocation TRIANGLE = pattern("triangle");

    private ManaweavePatterns() {
    }

    /**
     * For patterns without a constant, e.g. those added by other mods or data packs.
     */
    public static ResourceLocation pattern(String name) {
        return new ResourceLocation("mna", "manaweave_patterns/" + name);
    }
}
