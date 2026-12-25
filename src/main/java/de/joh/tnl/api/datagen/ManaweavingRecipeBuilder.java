package de.joh.tnl.api.datagen;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;

/**
 * Builder for the manaweaving recipes of Mana and Artifice ({@code mna:manaweaving-recipe}).
 * @author Joh0210
 */
public class ManaweavingRecipeBuilder extends ItemOutputRecipeBuilder<ManaweavingRecipeBuilder> {
    private static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath("mna", "manaweaving-recipe");

    private ManaweavingRecipeBuilder(ItemLike output, int tier) {
        super(TYPE, output, tier, 9, 6);
    }

    public static ManaweavingRecipeBuilder manaweaving(ItemLike output, int tier) {
        return new ManaweavingRecipeBuilder(output, tier);
    }
}
