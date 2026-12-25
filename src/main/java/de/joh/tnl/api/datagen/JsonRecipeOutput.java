package de.joh.tnl.api.datagen;

import com.google.gson.JsonObject;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.conditions.WithConditions;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/**
 * Recipe output that also accepts recipes as JSON. The vanilla output encodes a recipe with the codec of its
 * serializer, but the codecs of Mana and Artifice can only read recipes, and the serializers of mods that are not loaded
 * during the data run (MagiChem) do not exist at all.
 * <br> All other recipes are saved in the same way as by {@link net.minecraft.data.recipes.RecipeProvider}.
 * @author Joh0210
 */
final class JsonRecipeOutput implements RecipeOutput {
    private final CachedOutput cache;
    private final HolderLookup.Provider registries;
    private final PackOutput.PathProvider recipePaths;
    private final PackOutput.PathProvider advancementPaths;
    private final Set<ResourceLocation> ids = new HashSet<>();
    private final List<CompletableFuture<?>> saves = new ArrayList<>();

    JsonRecipeOutput(CachedOutput cache, HolderLookup.Provider registries, PackOutput.PathProvider recipePaths,
                     PackOutput.PathProvider advancementPaths) {
        this.cache = cache;
        this.registries = registries;
        this.recipePaths = recipePaths;
        this.advancementPaths = advancementPaths;
    }

    /**
     * @param recipe the complete recipe, including its {@code type}
     */
    void accept(ResourceLocation id, JsonObject recipe, List<ICondition> conditions) {
        checkUnique(id);
        ICondition.writeConditions(registries, recipe, conditions);
        saves.add(DataProvider.saveStable(cache, recipe, recipePaths.json(id)));
    }

    @Override
    public void accept(@NotNull ResourceLocation id, @NotNull Recipe<?> recipe, @Nullable AdvancementHolder advancement, ICondition @NotNull ... conditions) {
        checkUnique(id);
        saves.add(DataProvider.saveStable(cache, registries, Recipe.CONDITIONAL_CODEC,
                Optional.of(new WithConditions<>(recipe, conditions)), recipePaths.json(id)));
        if (advancement != null) {
            saves.add(DataProvider.saveStable(cache, registries, Advancement.CONDITIONAL_CODEC,
                    Optional.of(new WithConditions<>(advancement.value(), conditions)), advancementPaths.json(advancement.id())));
        }
    }

    private void checkUnique(ResourceLocation id) {
        if (!ids.add(id)) {
            throw new IllegalStateException("Duplicate recipe " + id);
        }
    }

    @Override
    @SuppressWarnings("removal") // Vanilla uses the same method
    public Advancement.@NotNull Builder advancement() {
        return Advancement.Builder.recipeAdvancement().parent(RecipeBuilder.ROOT_RECIPE_ADVANCEMENT);
    }

    /**
     * @return completes when every accepted recipe is saved
     */
    CompletableFuture<?> whenSaved() {
        return CompletableFuture.allOf(saves.toArray(CompletableFuture[]::new));
    }
}
