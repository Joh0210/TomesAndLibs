package de.joh.tnl.api.item;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Gives Dragon Magic to items of other mods (e.g. Mana and Artifice), whose classes cannot implement
 * @author Joh0210
 */
public final class DragonMagicRegistry {
    private static final Map<ResourceLocation, IDragonMagicItem> EXTERNAL = new ConcurrentHashMap<>();

    private DragonMagicRegistry() {
    }

    public static void register(@NotNull ResourceLocation itemId, @NotNull IDragonMagicItem dragonMagic) {
        IDragonMagicItem previous = EXTERNAL.putIfAbsent(itemId, dragonMagic);
        if (previous != null) {
            throw new IllegalStateException("Dragon Magic of " + itemId + " is already registered (" + previous.dragonMagicID() + ")");
        }
    }

    @Nullable
    public static IDragonMagicItem get(@NotNull Item item) {
        if (item instanceof IDragonMagicItem dragonMagicItem) {
            return dragonMagicItem;
        }

        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(item);
        return itemId == null ? null : EXTERNAL.get(itemId);
    }

    @Nullable
    public static IDragonMagicItem get(@NotNull ItemStack stack) {
        return get(stack.getItem());
    }

    public static Map<ResourceLocation, IDragonMagicItem> getExternal() {
        return Collections.unmodifiableMap(EXTERNAL);
    }
}
