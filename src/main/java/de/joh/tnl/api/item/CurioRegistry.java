package de.joh.tnl.api.item;

import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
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
 * <p>
 * The registry also defines which curios of the mod cannot be worn together, see {@link CurioFamilies}.
 * @author Joh0210
 */
public class CurioRegistry {
    private static final List<CurioRegistry> INSTANCES = new CopyOnWriteArrayList<>();

    private final DeferredRegister<Item> items;
    private final boolean uniqueByDefault;
    private final Map<RegistryObject<Item>, CurioSlot> slots = new LinkedHashMap<>();
    private final List<List<RegistryObject<Item>>> families = new ArrayList<>();
    private final Set<RegistryObject<Item>> stackable = new LinkedHashSet<>();

    /**
     * Creates a registry whose curios can be worn several times, unless they are part of a {@link #family family}.
     * @param items register the curios are registered in
     */
    public CurioRegistry(DeferredRegister<Item> items) {
        this(items, false);
    }

    /**
     * @param items register the curios are registered in
     * @param uniqueByDefault if true, every curio of this registry that is neither part of a {@link #family family}
     *                        nor {@link #stackable stackable} forms a family on its own, so it cannot be worn twice
     */
    public CurioRegistry(DeferredRegister<Item> items, boolean uniqueByDefault) {
        this.items = items;
        this.uniqueByDefault = uniqueByDefault;
        INSTANCES.add(this);
    }

    /**
     * @return every registry that was created, in creation order
     */
    static List<CurioRegistry> getAll() {
        return Collections.unmodifiableList(INSTANCES);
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
     * Defines a group of curios that cannot be worn together, usually the tiers of one item. An item can only be part
     * of one family.
     * @see CurioFamilies
     */
    @SafeVarargs
    public final void family(RegistryObject<Item>... family) {
        if (family.length < 2) {
            throw new IllegalArgumentException("A curio family needs at least two items");
        }
        families.add(List.of(family));
    }

    /**
     * Marks curios that can be worn several times, although the registry makes its curios unique by default.
     * @see CurioFamilies
     */
    @SafeVarargs
    public final void stackable(RegistryObject<Item>... curios) {
        Collections.addAll(stackable, curios);
    }

    /**
     * @return the Curios slot of every item that was registered with {@link #register}, in registration order
     */
    public Map<RegistryObject<Item>, CurioSlot> getSlots() {
        return Collections.unmodifiableMap(slots);
    }

    boolean isUniqueByDefault() {
        return uniqueByDefault;
    }

    List<List<RegistryObject<Item>>> getFamilies() {
        return Collections.unmodifiableList(families);
    }

    Set<RegistryObject<Item>> getStackable() {
        return Collections.unmodifiableSet(stackable);
    }
}
