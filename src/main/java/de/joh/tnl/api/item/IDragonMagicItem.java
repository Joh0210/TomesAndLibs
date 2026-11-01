package de.joh.tnl.api.item;

import de.joh.tnl.capabilities.ClientCurioBoost;
import de.joh.tnl.capabilities.CurioBoostProvider;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public interface IDragonMagicItem {
    String dragonMagicID();

    default boolean hasDragonMagic(LivingEntity entity){
        if(entity instanceof Player player){
            if(player.level().isClientSide()){
                return hasDragonMagic() && isEnabled();
            }
            else {
                AtomicBoolean ret = new AtomicBoolean(false);
                player.getCapability(CurioBoostProvider.CURIO_BOOST).ifPresent(magic -> {
                    ret.set(magic.isEnabled() && !magic.isBlacklisted(dragonMagicID()));
                });
                return ret.get();
            }
        }

        return false;
    }

    default void onDMEquip(ItemStack itemStack, Player entity) {}

    default void onDMDiscard(ItemStack itemStack, Player entity) {}

    /**
     * Only for items of other mods ({@link DragonMagicRegistry}): false if the item gets no enchantment glint while its
     * Dragon Magic is active, e.g. because it already uses its own glint to show something else.
     */
    default boolean hasDragonMagicGlint(ItemStack itemStack) {
        return true;
    }

    @OnlyIn(Dist.CLIENT)
    default boolean hasDragonMagic(){
        return ClientCurioBoost.isEnabled();
    }

    @OnlyIn(Dist.CLIENT)
    default boolean isEnabled(){
        return !ClientCurioBoost.isBlacklisted(dragonMagicID());
    }


    @OnlyIn(Dist.CLIENT)
    default void tooltipAddition(@NotNull List<Component> tooltip){
        MutableComponent combined = Component.translatable("tnl.dragonmagic.prefix").withStyle(ChatFormatting.ITALIC).withStyle(ChatFormatting.GOLD);
        if(this.hasDragonMagic()){
            if(this.isEnabled()) {
                combined.append(Component.translatable(this.dragonMagicID()).withStyle(ChatFormatting.GRAY));
            }else{
                combined.append(Component.translatable(this.dragonMagicID()).withStyle(ChatFormatting.STRIKETHROUGH).withStyle(ChatFormatting.GRAY));
                combined.append(Component.translatable("tnl.dragonmagic.disabled").withStyle(ChatFormatting.DARK_RED));
            }
        } else {
            combined.append(Component.translatable(this.dragonMagicID()).withStyle(style -> style.withFont(new ResourceLocation("minecraft", "alt"))).withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(combined);
    }
}
