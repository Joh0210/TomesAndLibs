package de.joh.tnl.capabilities;

import de.joh.tnl.TomesAndLibs;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jetbrains.annotations.NotNull;

/**
 * Registers the data attachment that stores the {@link CurioBoost} of a player on the server:
 * {@code player.getData(CurioBoostProvider.CURIO_BOOST)}. It is saved with the player and kept on death.
 * @author Joh0210
 */
public final class CurioBoostProvider {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, TomesAndLibs.MOD_ID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<CurioBoost>> CURIO_BOOST =
            ATTACHMENT_TYPES.register("curio_boost", () -> AttachmentType.builder(() -> new CurioBoost())
                    .serialize(new Serializer())
                    .copyOnDeath()
                    .build());

    private CurioBoostProvider() {
    }

    private static class Serializer implements IAttachmentSerializer<CompoundTag, CurioBoost> {
        @Override
        public @NotNull CurioBoost read(@NotNull IAttachmentHolder holder, @NotNull CompoundTag tag, HolderLookup.@NotNull Provider provider) {
            CurioBoost curioBoost = new CurioBoost();
            curioBoost.loadNBT(tag);
            return curioBoost;
        }

        @Override
        public CompoundTag write(@NotNull CurioBoost curioBoost, HolderLookup.@NotNull Provider provider) {
            CompoundTag nbt = new CompoundTag();
            curioBoost.saveNBT(nbt);
            return nbt;
        }
    }
}
