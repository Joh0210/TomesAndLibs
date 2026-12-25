package de.joh.tnl.api.datagen;

import com.google.gson.JsonObject;
import de.joh.tnl.TomesAndLibs;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Base of the recipe builders for recipe types of other mods. The recipes are written directly as JSON instead of with
 * the codec of their serializer: the codecs of Mana and Artifice can only read recipes, and the serializers of mods that
 * are not loaded during the data run (MagiChem) are not registered.
 * @param <T> type of the concrete builder
 * @author Joh0210
 */
public abstract class ModRecipeBuilder<T extends ModRecipeBuilder<T>> {
    public static final int MIN_TIER = 1;
    public static final int MAX_TIER = 5;

    private final ResourceLocation type;
    private final List<ICondition> conditions = new ArrayList<>();

    protected ModRecipeBuilder(ResourceLocation type) {
        this.type = type;
    }

    @SuppressWarnings("unchecked")
    protected T self() {
        return (T) this;
    }

    protected ResourceLocation type() {
        return type;
    }

    public T whenModLoaded(String modId) {
        conditions.add(new ModLoadedCondition(modId));
        return self();
    }

    protected abstract void validate(List<String> problems, ExistingFileHelper existingFileHelper);

    /**
     * Writes every field except {@code type}.
     */
    protected abstract void serialize(JsonObject json);

    /**
     * @param writer output of an {@link MnaRecipeProvider}, no other output accepts recipes as JSON
     */
    public void save(RecipeOutput writer, ResourceLocation id, ExistingFileHelper existingFileHelper) {
        if (!(writer instanceof JsonRecipeOutput jsonOutput)) {
            throw new IllegalArgumentException(TomesAndLibs.MOD_ID + ": recipe " + id + " can only be saved to the output of an MnaRecipeProvider");
        }

        List<String> problems = new ArrayList<>();
        validate(problems, existingFileHelper);
        if (!problems.isEmpty()) {
            throw new IllegalStateException(TomesAndLibs.MOD_ID + ": invalid recipe " + id + ":\n" + String.join("\n", problems));
        }

        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", type.toString());
        serialize(recipe);
        jsonOutput.accept(id, recipe, conditions);
    }

    protected static void checkRange(List<String> problems, String field, int value, int min, int max) {
        if (value < min || value > max) {
            problems.add(field + " " + value + " is outside of " + min + "-" + max);
        }
    }

    protected static void checkSize(List<String> problems, String field, List<?> list, int max) {
        if (list.isEmpty()) {
            problems.add(field + " is empty");
        } else if (list.size() > max) {
            problems.add(field + " has " + list.size() + " entries, the maximum is " + max);
        }
    }

    protected static void checkItemOutput(List<String> problems, String field, Item output, int quantity) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(output);
        if (!isRegisteredItem(id)) {
            problems.add(field + " " + id + " is not registered");
        }
        checkRange(problems, "quantity", quantity, 1, output.getDefaultInstance().getMaxStackSize());
    }

    protected static boolean isRegisteredItem(@Nullable ResourceLocation id) {
        // Unregistered items have the default key minecraft:air
        return id != null && BuiltInRegistries.ITEM.containsKey(id) && BuiltInRegistries.ITEM.get(id) != Items.AIR;
    }
}
