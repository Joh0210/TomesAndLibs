package de.joh.tnl.api.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.Lazy;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.NotNull;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.event.CurioCanEquipEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The effects of many curios do not stack: an entity can only wear one curio of each family at a time.
 * <br> The families are defined per mod in its {@link CurioRegistry}: {@link CurioRegistry#family} groups curios that
 * cannot be worn together (usually the tiers of one item). If the registry was created with {@code uniqueByDefault},
 * every other curio of it forms a family on its own, unless it is marked with {@link CurioRegistry#stackable}.
 * Effect code of such a registry can therefore assume one curio per family and does not need to handle duplicates.
 * <br> The check runs when an item is put into a Curios slot. Cosmetic slots are ignored, as their items have no
 * effect. Curios that got into their slots in another way (e.g. by commands) stay where they are.
 * <br> The check and the tooltip line are provided by Tomes And Libs, so a mod only has to define its families.
 * @author Joh0210
 */
public final class CurioFamilies {
    /**
     * The family of every curio that cannot be worn twice, built on first use (after the items are registered).
     */
    private static final Lazy<Map<Item, List<Item>>> FAMILY_OF = Lazy.of(CurioFamilies::buildFamilies);

    private CurioFamilies() {
    }

    private static Map<Item, List<Item>> buildFamilies() {
        Map<Item, List<Item>> familyOf = new HashMap<>();
        for (CurioRegistry registry : CurioRegistry.getAll()) {
            for (List<DeferredHolder<Item, Item>> family : registry.getFamilies()) {
                List<Item> items = family.stream().map(DeferredHolder::get).toList();
                for (Item item : items) {
                    if (familyOf.put(item, items) != null) {
                        throw new IllegalStateException("Curio " + item + " is listed in more than one family");
                    }
                }
            }
        }

        for (CurioRegistry registry : CurioRegistry.getAll()) {
            if (!registry.isUniqueByDefault()) {
                continue;
            }
            for (DeferredHolder<Item, Item> curio : registry.getSlots().keySet()) {
                if (!registry.getStackable().contains(curio)) {
                    familyOf.putIfAbsent(curio.get(), List.of(curio.get()));
                }
            }
        }
        return familyOf;
    }

    /**
     * @return all items of the family of the stack, including its own item, or an empty list if it can be worn
     * several times
     */
    @NotNull
    public static List<Item> getFamily(ItemStack stack) {
        return FAMILY_OF.get().getOrDefault(stack.getItem(), List.of());
    }

    /**
     * Denies putting a curio into a slot while another slot holds a curio of its family. The slot the curio is put
     * into is skipped, so it can still replace a curio of its family there.
     */
    public static void eventHandleEquip(CurioCanEquipEvent event) {
        SlotContext target = event.getSlotContext();
        List<Item> family = getFamily(event.getStack());
        if (family.isEmpty() || target.cosmetic()) {
            return;
        }

        boolean familyWorn = CuriosApi.getCuriosInventory(target.entity())
                .map(curios -> curios.findCurios(stack -> family.contains(stack.getItem())).stream()
                        .anyMatch(result -> !result.slotContext().identifier().equals(target.identifier())
                                || result.slotContext().index() != target.index()))
                .orElse(false);

        if (familyWorn) {
            event.setEquipResult(TriState.FALSE);
        }
    }

    /**
     * Adds the line that tells the player which curios cannot be worn together with the stack.
     */
    public static void appendTooltip(ItemStack stack, List<Component> tooltip) {
        List<Item> family = getFamily(stack);
        if (family.size() == 1) {
            tooltip.add(Component.translatable("tnl.unique_curio").withStyle(ChatFormatting.DARK_GRAY));
        } else if (family.size() > 1) {
            List<Component> others = family.stream()
                    .filter(item -> item != stack.getItem())
                    .map(Item::getDescription)
                    .toList();
            tooltip.add(Component.translatable("tnl.unique_curio.family", ComponentUtils.formatList(others, Component.literal(", ")))
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
