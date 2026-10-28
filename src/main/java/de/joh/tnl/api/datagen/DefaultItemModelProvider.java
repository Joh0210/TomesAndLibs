package de.joh.tnl.api.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.Objects;
import java.util.stream.Stream;

/**
 * Base of the item model providers that give items without a special model one by their type: block items use the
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
     * Generates the {@link #defaultItem default model} of every item that has no model yet, so it must be called after
     * the special models.
     */
    protected void defaultModels(Stream<RegistryObject<Item>> items) {
        items.filter(item -> !generatedModels.containsKey(item.getId().withPrefix(ITEM_FOLDER + "/")))
                .forEach(item -> defaultItem(item.get()));
    }

    /**
     * Override to give further item types their own default model.
     */
    protected void defaultItem(Item item) {
        ResourceLocation id = Objects.requireNonNull(ForgeRegistries.ITEMS.getKey(item));

        if (item instanceof BlockItem blockItem) {
            ResourceLocation blockId = Objects.requireNonNull(ForgeRegistries.BLOCKS.getKey(blockItem.getBlock()));
            withExistingParent(id.getPath(), blockId.withPrefix(BLOCK_FOLDER + "/"));
        } else {
            basicItem(id);
        }
    }

    /**
     * A flat model held like a tool, with the texture {@code item/<item_id>}.
     */
    protected void handheldItem(RegistryObject<Item> item) {
        ResourceLocation id = item.getId();
        getBuilder(id.getPath())
                .parent(HANDHELD)
                .texture("layer0", id.withPrefix(ITEM_FOLDER + "/"));
    }
}
