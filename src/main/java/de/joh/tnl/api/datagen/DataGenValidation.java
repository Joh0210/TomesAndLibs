package de.joh.tnl.api.datagen;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Checks that fail the data run instead of silently generating incomplete data.
 * @author Joh0210
 */
public final class DataGenValidation {
    private DataGenValidation() {
    }

    /**
     * Fails if an entry of the mod is registered, but not listed. Data generators that iterate the listed registers
     * would otherwise skip it, e.g. because a new {@code DeferredRegister} was not added to the list.
     * @param registersMethod where the registers are listed, named in the error message
     */
    public static void validateRegisters(String modId, String registersMethod, Set<ResourceLocation> registered,
                                         Stream<? extends DeferredHolder<?, ?>> listed) {
        Set<ResourceLocation> listedIds = listed.map(DeferredHolder::getId).collect(Collectors.toSet());
        List<ResourceLocation> missing = registered.stream()
                .filter(id -> id.getNamespace().equals(modId) && !listedIds.contains(id))
                .sorted()
                .toList();

        if (!missing.isEmpty()) {
            throw new IllegalStateException(modId + ": registered, but not in a register of " + registersMethod + ": " + missing);
        }
    }
}
