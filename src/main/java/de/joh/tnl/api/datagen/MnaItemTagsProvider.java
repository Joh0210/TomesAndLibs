package de.joh.tnl.api.datagen;

import com.mna.api.items.IRelic;
import de.joh.tnl.api.item.CurioRegistry;
import de.joh.tnl.api.item.CurioSlot;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * Base of the item tags providers of mods with curios and relics: the Curios slot tags come from a
 * {@link CurioRegistry}, {@code mna:relics} contains every item of the mod that implements {@link IRelic}.
 * @author Joh0210
 */
public abstract class MnaItemTagsProvider extends ItemTagsProvider {
    public static final TagKey<Item> RELICS = ItemTags.create(new ResourceLocation("mna", "relics"));

    protected MnaItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
                                  CompletableFuture<TagsProvider.TagLookup<Block>> blockTags, String modId,
                                  @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, blockTags, modId, existingFileHelper);
    }

    /**
     * Adds every curio to the item tag of its slot.
     * @param curioSlots see {@link CurioRegistry#getSlots()}
     * @param modItems every item of the mod, checked for curios without a slot
     */
    protected void addCurioSlotTags(Map<RegistryObject<Item>, CurioSlot> curioSlots, Collection<Item> modItems) {
        validateCurioSlots(curioSlots, modItems);
        curioSlots.forEach((item, slot) -> tag(slot.getTag()).add(item.get()));
    }

    /**
     * Adds every item that implements {@link IRelic} to {@code mna:relics}.
     */
    protected void addRelicTag(Collection<Item> modItems) {
        tag(RELICS).add(modItems.stream().filter(item -> item instanceof IRelic).toArray(Item[]::new));
    }

    /**
     * A curio without a slot tag cannot be equipped. Curios that do not implement {@link ICurioItem} (effects handled by
     * events) cannot be recognized.
     */
    private void validateCurioSlots(Map<RegistryObject<Item>, CurioSlot> curioSlots, Collection<Item> modItems) {
        Set<Item> withSlot = curioSlots.keySet().stream().map(RegistryObject::get).collect(Collectors.toSet());
        List<String> problems = modItems.stream()
                .filter(item -> item instanceof ICurioItem && !withSlot.contains(item))
                .map(item -> ForgeRegistries.ITEMS.getKey(item) + " is an ICurioItem without a Curios slot, register it with CurioRegistry.register")
                .toList();

        if (!problems.isEmpty()) {
            throw new IllegalStateException(modId + ": curios without a slot:\n" + String.join("\n", problems));
        }
    }
}
