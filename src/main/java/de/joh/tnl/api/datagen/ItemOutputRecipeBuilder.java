package de.joh.tnl.api.datagen;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.List;

/**
 * Base of the Mana and Artifice recipe builders whose output is an item stack.
 * @param <T> type of the concrete builder
 * @author Joh0210
 */
public abstract class ItemOutputRecipeBuilder<T extends ItemOutputRecipeBuilder<T>> extends ItemAndPatternRecipeBuilder<T> {
    private final Item output;
    private int quantity = 1;

    protected ItemOutputRecipeBuilder(ResourceLocation type, ItemLike output, int tier, int maxItems, int maxPatterns) {
        super(type, tier, maxItems, maxPatterns);
        this.output = output.asItem();
    }

    public T quantity(int quantity) {
        this.quantity = quantity;
        return self();
    }

    @Override
    protected void serializeOutput(JsonObject json) {
        json.addProperty("output", BuiltInRegistries.ITEM.getKey(output).toString());
        json.addProperty("quantity", quantity);
    }

    @Override
    protected void validateOutput(List<String> problems) {
        checkItemOutput(problems, "output", output, quantity);
    }
}
