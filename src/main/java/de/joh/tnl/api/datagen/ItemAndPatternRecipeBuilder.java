package de.joh.tnl.api.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Base of the builders for the Mana and Artifice recipes that consist of items and manaweaving patterns
 * ({@code com.mna.recipes.ItemAndPatternRecipe}). M&A resolves an entry of {@code items} as an item if one with that ID
 * exists and as an item tag otherwise, so tags are written without {@code #}.
 * @param <T> type of the concrete builder
 * @author Joh0210
 */
public abstract class ItemAndPatternRecipeBuilder<T extends ItemAndPatternRecipeBuilder<T>> extends ModRecipeBuilder<T> {
    private final int tier;
    private final int maxItems;
    private final int maxPatterns;
    @Nullable
    private ResourceLocation requiredFaction = null;
    private final List<Input> inputs = new ArrayList<>();
    private final List<ResourceLocation> patterns = new ArrayList<>();

    /**
     * @param maxItems limit of the crafting station, M&A silently ignores further entries
     * @param maxPatterns limit of the crafting station, 0 if it uses no patterns
     */
    protected ItemAndPatternRecipeBuilder(ResourceLocation type, int tier, int maxItems, int maxPatterns) {
        super(type);
        this.tier = tier;
        this.maxItems = maxItems;
        this.maxPatterns = maxPatterns;
    }

    private record Input(ResourceLocation id, boolean isTag) {
        @Override
        public String toString() {
            return (isTag ? "#" : "") + id;
        }
    }

    /**
     * @param factionId see {@code com.mna.api.faction.FactionIDs}
     */
    public T requiredFaction(ResourceLocation factionId) {
        this.requiredFaction = factionId;
        return self();
    }

    public T items(ItemLike... items) {
        for (ItemLike item : items) {
            inputs.add(new Input(BuiltInRegistries.ITEM.getKey(item.asItem()), false));
        }
        return self();
    }

    public T item(ItemLike item, int count) {
        return items(Collections.nCopies(count, item).toArray(ItemLike[]::new));
    }

    /**
     * For items of mods whose registry constants are not on the compile classpath.
     */
    public T item(ResourceLocation itemId) {
        inputs.add(new Input(itemId, false));
        return self();
    }

    public T tag(TagKey<Item> tag) {
        inputs.add(new Input(tag.location(), true));
        return self();
    }

    /**
     * Unlike the items, the patterns have to be drawn in this order.
     */
    public T patterns(ResourceLocation... patterns) {
        this.patterns.addAll(List.of(patterns));
        return self();
    }

    protected abstract void serializeOutput(JsonObject json);

    protected abstract void validateOutput(List<String> problems);

    protected void serializeAdditionalData(JsonObject json) {
    }

    @Override
    protected void serialize(JsonObject json) {
        json.addProperty("tier", tier);
        serializeOutput(json);
        if (requiredFaction != null) {
            json.addProperty("requiredFaction", requiredFaction.toString());
        }

        JsonArray items = new JsonArray();
        inputs.forEach(input -> items.add(input.id().toString()));
        json.add("items", items);

        if (maxPatterns > 0) {
            JsonArray patternArray = new JsonArray();
            patterns.forEach(pattern -> patternArray.add(pattern.toString()));
            json.add("patterns", patternArray);
        }

        serializeAdditionalData(json);
    }

    @Override
    protected void validate(List<String> problems, ExistingFileHelper existingFileHelper) {
        if (!BuiltInRegistries.RECIPE_SERIALIZER.containsKey(type())) {
            problems.add("recipe serializer " + type() + " is not registered");
        }
        checkRange(problems, "tier", tier, MIN_TIER, MAX_TIER);
        validateOutput(problems);

        checkSize(problems, "items", inputs, maxItems);
        for (Input input : inputs) {
            if (!input.isTag()) {
                if (!isRegisteredItem(input.id())) {
                    problems.add("item " + input + " is not registered");
                }
            } else if (BuiltInRegistries.ITEM.containsKey(input.id())) {
                problems.add("tag " + input + " has the ID of an item, M&A would only accept that item");
            } else if (!existingFileHelper.exists(input.id(), PackType.SERVER_DATA, ".json", Registries.tagsDirPath(Registries.ITEM))) {
                problems.add("tag " + input + " does not exist");
            }
        }

        if (maxPatterns == 0) {
            if (!patterns.isEmpty()) {
                problems.add("patterns has " + patterns.size() + " entries, but the crafting station does not use patterns");
            }
        } else {
            checkSize(problems, "patterns", patterns, maxPatterns);
        }
        for (ResourceLocation pattern : patterns) {
            // Manaweave patterns are recipes of M&A
            if (!existingFileHelper.exists(pattern, PackType.SERVER_DATA, ".json", Registries.elementsDirPath(Registries.RECIPE))) {
                problems.add("pattern " + pattern + " does not exist");
            }
        }
    }
}
