package de.joh.tnl.api.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.Objects;
import java.util.stream.Stream;

/**
 * Base of the item model providers that give every item without a special model a default one: block items use the
 * model of their block, all others a flat model with the texture {@code item/<item_id>}.
 * @author Joh0210
 */
public abstract class DefaultItemModelProvider extends ItemModelProvider {
    protected static final ModelFile GENERATED = new ModelFile.UncheckedModelFile("item/generated");
    protected static final ModelFile HANDHELD = new ModelFile.UncheckedModelFile("item/handheld");

    protected DefaultItemModelProvider(PackOutput output, String modId, ExistingFileHelper existingFileHelper) {
        super(output, modId, existingFileHelper);
    }

    /**
     * Must be called after the special models, it skips every item that already has a model.
     */
    protected void defaultModels(Stream<DeferredHolder<Item, Item>> items) {
        items.filter(item -> !generatedModels.containsKey(item.getId().withPrefix(ITEM_FOLDER + "/")))
                .forEach(item -> defaultItem(item.get()));
    }

    protected void defaultItem(Item item) {
        ResourceLocation id = Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(item));

        if (item instanceof BlockItem blockItem) {
            ResourceLocation blockId = Objects.requireNonNull(BuiltInRegistries.BLOCK.getKey(blockItem.getBlock()));
            withExistingParent(id.getPath(), blockId.withPrefix(BLOCK_FOLDER + "/"));
        } else {
            basicItem(id);
        }
    }

    protected void handheldItem(DeferredHolder<Item, Item> item) {
        ResourceLocation id = item.getId();
        getBuilder(id.getPath())
                .parent(HANDHELD)
                .texture("layer0", id.withPrefix(ITEM_FOLDER + "/"));
    }
}
