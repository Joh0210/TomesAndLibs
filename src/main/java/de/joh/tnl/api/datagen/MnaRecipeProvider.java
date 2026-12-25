package de.joh.tnl.api.datagen;

import com.mna.api.affinity.Affinity;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.concurrent.CompletableFuture;

/**
 * Base of the recipe providers for the recipes of Mana and Artifice and MagiChem. The {@code save} methods define the
 * recipe IDs, which must never change: the Codex references the recipes by ID.
 * @author Joh0210
 */
public abstract class MnaRecipeProvider extends RecipeProvider {
    // Not Affinity.CoreSix(): its order would reorder the generated files
    protected static final Affinity[] ALL_AFFINITIES = {Affinity.WATER, Affinity.FIRE, Affinity.EARTH, Affinity.WIND,
            Affinity.ARCANE, Affinity.ENDER};

    private final String modId;
    private final ExistingFileHelper existingFileHelper;

    protected MnaRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, String modId,
                                ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider);
        this.modId = modId;
        this.existingFileHelper = existingFileHelper;
    }

    /**
     * Same as in {@link RecipeProvider}, but the output also accepts the recipes of {@link ModRecipeBuilder}.
     */
    @Override
    protected @NotNull CompletableFuture<?> run(@NotNull CachedOutput output, HolderLookup.@NotNull Provider registries) {
        JsonRecipeOutput recipeOutput = new JsonRecipeOutput(output, registries, recipePathProvider, advancementPathProvider);
        buildRecipes(recipeOutput, registries);
        return recipeOutput.whenSaved();
    }

    protected ExistingFileHelper existingFileHelper() {
        return existingFileHelper;
    }

    protected ResourceLocation modLoc(String path) {
        return ResourceLocation.fromNamespaceAndPath(modId, path);
    }

    // MagiChem is not loaded during the data run
    protected static ResourceLocation magichemItem(String path) {
        return ResourceLocation.fromNamespaceAndPath(MagiChemRecipeBuilder.MAGICHEM, path);
    }

    protected void save(RecipeOutput writer, String name, ManaweavingRecipeBuilder recipe) {
        recipe.save(writer, modLoc("manaweaving/" + name), existingFileHelper);
    }

    protected void save(RecipeOutput writer, String name, EldrinAltarRecipeBuilder recipe) {
        recipe.save(writer, modLoc("eldrin_altar/" + name), existingFileHelper);
    }

    protected void save(RecipeOutput writer, SpellPartRecipeBuilder recipe) {
        recipe.save(writer, existingFileHelper);
    }

    protected void saveIntegration(RecipeOutput writer, String integrationModId, String name, ManaweavingRecipeBuilder recipe) {
        recipe.whenModLoaded(integrationModId).save(writer, modLoc(integrationModId + "/" + name), existingFileHelper);
    }

    protected void save(RecipeOutput writer, MagiChemDistillationRecipeBuilder recipe) {
        saveMagiChem(writer, "distillation", recipe);
    }

    protected void save(RecipeOutput writer, MagiChemSublimationRecipeBuilder recipe) {
        saveMagiChem(writer, "sublimation", recipe);
    }

    private void saveMagiChem(RecipeOutput writer, String kind, MagiChemRecipeBuilder<?> recipe) {
        String itemId = BuiltInRegistries.ITEM.getKey(recipe.getObject()).getPath();
        recipe.save(writer, modLoc(MagiChemRecipeBuilder.MAGICHEM + "/" + kind + "/" + itemId), existingFileHelper);
    }
}
