package de.joh.tnl.api.datagen;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Checks for the data generators that fail the data run instead of silently generating incomplete data.
 * @author Joh0210
 */
public final class DataGenValidation {
    private DataGenValidation() {
    }

    /**
     * Fails if an entry of the mod is registered, but not listed. Data generators that iterate the listed registers
     * would otherwise skip it, e.g. because a new {@code DeferredRegister} was not added to the list.
     * @param modId namespace of the checked entries
     * @param registersMethod where the registers are listed, named in the error message
     * @param registered e.g. {@code ForgeRegistries.ITEMS.getKeys()}
     * @param listed the entries of the listed registers
     */
    public static void validateRegisters(String modId, String registersMethod, Set<ResourceLocation> registered,
                                         Stream<? extends RegistryObject<?>> listed) {
        Set<ResourceLocation> listedIds = listed.map(RegistryObject::getId).collect(Collectors.toSet());
        List<ResourceLocation> missing = registered.stream()
                .filter(id -> id.getNamespace().equals(modId) && !listedIds.contains(id))
                .sorted()
                .toList();

        if (!missing.isEmpty()) {
            throw new IllegalStateException(modId + ": registered, but not in a register of " + registersMethod + ": " + missing);
        }
    }
}
