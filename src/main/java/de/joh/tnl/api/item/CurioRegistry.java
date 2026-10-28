package de.joh.tnl.api.item;

import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Registers curios together with their {@link CurioSlot}. The data generators
 * ({@link de.joh.tnl.api.datagen.MnaItemTagsProvider}) add every curio to the item tag of its slot, and they fail for
 * every ICurioItem that is registered without a slot.
 * <p>
 * Must be created before the curios are registered, i.e. declared above them:
 * <pre>{@code
 * public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
 * public static final CurioRegistry CURIOS = new CurioRegistry(ITEMS);
 *
 * public static final RegistryObject<Item> SOME_RING = CURIOS.register("some_ring", CurioSlot.RING, SomeRingItem::new);
 * }</pre>
 * @author Joh0210
 */
public class CurioRegistry {
    private final DeferredRegister<Item> items;
    private final Map<RegistryObject<Item>, CurioSlot> slots = new LinkedHashMap<>();

    /**
     * @param items register the curios are registered in
     */
    public CurioRegistry(DeferredRegister<Item> items) {
        this.items = items;
    }

    /**
     * Registers an item that can be equipped in the given Curios slot.
     */
    public RegistryObject<Item> register(String name, CurioSlot slot, Supplier<? extends Item> item) {
        RegistryObject<Item> curio = items.register(name, item);
        slots.put(curio, slot);
        return curio;
    }

    /**
     * @return the Curios slot of every item that was registered with {@link #register}, in registration order
     */
    public Map<RegistryObject<Item>, CurioSlot> getSlots() {
        return Collections.unmodifiableMap(slots);
    }
}
