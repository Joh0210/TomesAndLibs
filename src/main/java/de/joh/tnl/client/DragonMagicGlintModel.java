package de.joh.tnl.client;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.vertex.PoseStack;
import de.joh.tnl.api.item.IDragonMagicItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.model.BakedModelWrapper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Item model of an item of another mod with Dragon Magic (see {@link de.joh.tnl.api.item.DragonMagicRegistry}).
 * While the Dragon Magic is active, it adds a render pass for every render pass of the original model, which draws
 * the same quads with the enchantment glint. This is what {@link de.joh.tnl.api.item.BaseDragonMagicItem#isFoil}
 * does for own items, without changing the item.
 * <p>
 * Models that the original model resolves to (item overrides, display transforms) are wrapped as well.
 * @author Joh0210
 */
@OnlyIn(Dist.CLIENT)
public class DragonMagicGlintModel extends BakedModelWrapper<BakedModel> {
    private final IDragonMagicItem dragonMagic;
    private final ItemOverrides overrides;

    public DragonMagicGlintModel(BakedModel originalModel, IDragonMagicItem dragonMagic) {
        super(originalModel);
        this.dragonMagic = dragonMagic;
        ItemOverrides originalOverrides = originalModel.getOverrides();
        this.overrides = originalOverrides == ItemOverrides.EMPTY ? ItemOverrides.EMPTY : new GlintOverrides(originalOverrides);
    }

    private BakedModel wrap(BakedModel model) {
        return model == originalModel ? this : new DragonMagicGlintModel(model, dragonMagic);
    }

    @Override
    public @NotNull ItemOverrides getOverrides() {
        return overrides;
    }

    @Override
    public @NotNull BakedModel applyTransform(@NotNull ItemDisplayContext displayContext, @NotNull PoseStack poseStack, boolean applyLeftHandTransform) {
        return wrap(originalModel.applyTransform(displayContext, poseStack, applyLeftHandTransform));
    }

    @Override
    public @NotNull List<BakedModel> getRenderPasses(@NotNull ItemStack stack, boolean direct) {
        List<BakedModel> passes = originalModel.getRenderPasses(stack, direct);
        if (stack.hasFoil() || !dragonMagic.hasDragonMagicGlint(stack) || !(dragonMagic.isEnabled() && dragonMagic.hasDragonMagic())) {
            return passes;
        }

        List<BakedModel> passesWithGlint = new ArrayList<>(passes);
        for (BakedModel pass : passes) {
            passesWithGlint.add(new GlintPass(pass));
        }
        return passesWithGlint;
    }

    /**
     * Resolves the overrides of the original model and wraps the result.
     */
    private class GlintOverrides extends ItemOverrides {
        private final ItemOverrides originalOverrides;

        private GlintOverrides(ItemOverrides originalOverrides) {
            this.originalOverrides = originalOverrides;
        }

        @Nullable
        @Override
        public BakedModel resolve(@NotNull BakedModel model, @NotNull ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
            BakedModel resolved = originalOverrides.resolve(originalModel, stack, level, entity, seed);
            return resolved == null ? null : wrap(resolved);
        }

        @Override
        public @NotNull ImmutableList<BakedOverride> getOverrides() {
            return originalOverrides.getOverrides();
        }
    }

    /**
     * Draws the quads of a render pass with the enchantment glint, in the render types that
     * {@link net.minecraft.client.renderer.entity.ItemRenderer} uses for the glint of an item with foil.
     */
    private static class GlintPass extends BakedModelWrapper<BakedModel> {
        private GlintPass(BakedModel pass) {
            super(pass);
        }

        @Override
        public @NotNull List<RenderType> getRenderTypes(@NotNull ItemStack stack, boolean direct) {
            return originalModel.getRenderTypes(stack, direct).stream()
                    .map(renderType -> glintRenderType(renderType, direct))
                    .distinct()
                    .toList();
        }

        private static RenderType glintRenderType(RenderType renderType, boolean direct) {
            if (direct) {
                return RenderType.glintDirect();
            }
            return Minecraft.useShaderTransparency() && renderType == Sheets.translucentItemSheet() ? RenderType.glintTranslucent() : RenderType.glint();
        }
    }
}
