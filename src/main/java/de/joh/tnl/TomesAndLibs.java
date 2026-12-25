package de.joh.tnl;

import com.mojang.logging.LogUtils;
import de.joh.tnl.api.item.DragonMagicRegistry;
import de.joh.tnl.api.item.IDragonMagicItem;
import de.joh.tnl.capabilities.CurioBoostProvider;
import de.joh.tnl.init.DataComponentInit;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;

/**
 * Main class of this mod, and initialization of some elements.
 * @author Joh0210
 */
@Mod(TomesAndLibs.MOD_ID)
public class TomesAndLibs {
    public static final String MOD_ID = "tnl";
    public static TomesAndLibs instance;
    public static final Logger LOGGER = LogUtils.getLogger();

    public TomesAndLibs(IEventBus eventBus) {
        instance = this;

        CurioBoostProvider.ATTACHMENT_TYPES.register(eventBus);
        DataComponentInit.DATA_COMPONENTS.register(eventBus);

        eventBus.addListener(this::setup);
    }

    private void setup(final FMLCommonSetupEvent event){
        DragonMagicRegistry.getExternal().forEach((itemId, dragonMagic) -> {
            // Unknown items have the default value minecraft:air
            Item item = BuiltInRegistries.ITEM.get(itemId);
            if (item == Items.AIR) {
                LOGGER.warn("Dragon Magic " + dragonMagic.dragonMagicID() + " was registered for the unknown item " + itemId);
            } else if (item instanceof IDragonMagicItem) {
                LOGGER.warn("Dragon Magic " + dragonMagic.dragonMagicID() + " is ignored, because " + itemId + " has its own Dragon Magic");
            }
        });

        LOGGER.info(MOD_ID + ": init");
    }
}
