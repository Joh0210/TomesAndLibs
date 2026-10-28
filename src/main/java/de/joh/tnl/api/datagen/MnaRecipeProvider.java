package de.joh.tnl.api.datagen;

import com.mna.api.affinity.Affinity;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.function.Consumer;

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

    protected MnaRecipeProvider(PackOutput output, String modId, ExistingFileHelper existingFileHelper) {
        super(output);
        this.modId = modId;
        this.existingFileHelper = existingFileHelper;
    }

    protected ExistingFileHelper existingFileHelper() {
        return existingFileHelper;
    }

    protected ResourceLocation modLoc(String path) {
        return new ResourceLocation(modId, path);
    }

    // MagiChem is not loaded during the data run
    protected static ResourceLocation magichemItem(String path) {
        return new ResourceLocation(MagiChemRecipeBuilder.MAGICHEM, path);
    }

    protected void save(Consumer<FinishedRecipe> writer, String name, ManaweavingRecipeBuilder recipe) {
        recipe.save(writer, modLoc("manaweaving/" + name), existingFileHelper);
    }

    protected void save(Consumer<FinishedRecipe> writer, String name, EldrinAltarRecipeBuilder recipe) {
        recipe.save(writer, modLoc("eldrin_altar/" + name), existingFileHelper);
    }

    protected void save(Consumer<FinishedRecipe> writer, SpellPartRecipeBuilder recipe) {
        recipe.save(writer, existingFileHelper);
    }

    protected void saveIntegration(Consumer<FinishedRecipe> writer, String integrationModId, String name, ManaweavingRecipeBuilder recipe) {
        recipe.whenModLoaded(integrationModId).save(writer, modLoc(integrationModId + "/" + name), existingFileHelper);
    }

    protected void save(Consumer<FinishedRecipe> writer, MagiChemDistillationRecipeBuilder recipe) {
        saveMagiChem(writer, "distillation", recipe);
    }

    protected void save(Consumer<FinishedRecipe> writer, MagiChemSublimationRecipeBuilder recipe) {
        saveMagiChem(writer, "sublimation", recipe);
    }

    private void saveMagiChem(Consumer<FinishedRecipe> writer, String kind, MagiChemRecipeBuilder<?> recipe) {
        String itemId = ForgeRegistries.ITEMS.getKey(recipe.getObject()).getPath();
        recipe.save(writer, modLoc(MagiChemRecipeBuilder.MAGICHEM + "/" + kind + "/" + itemId), existingFileHelper);
    }
}
