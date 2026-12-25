package de.joh.tnl.init;

import com.mojang.serialization.Codec;
import de.joh.tnl.TomesAndLibs;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registers the data components this mod stores on item stacks.
 * @author Joh0210
 */
public final class DataComponentInit {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, TomesAndLibs.MOD_ID);

    /**
     * Selected option of a {@link de.joh.tnl.api.item.ScrollableItem}.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> ITERATOR =
            DATA_COMPONENTS.registerComponentType("iterator", builder -> builder
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    private DataComponentInit() {
    }
}
