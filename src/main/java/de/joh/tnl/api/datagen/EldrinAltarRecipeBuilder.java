package de.joh.tnl.api.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mna.api.affinity.Affinity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Builder for the Eldrin Altar recipes of Mana and Artifice ({@code mna:eldrin-altar}). M&A also reads {@code colors},
 * but never uses them, so they are not supported.
 * @author Joh0210
 */
public class EldrinAltarRecipeBuilder extends ItemOutputRecipeBuilder<EldrinAltarRecipeBuilder> {
    private static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath("mna", "eldrin-altar");
    // There are no Eldrin conduits for the other affinities
    private static final Set<Affinity> CORE_AFFINITIES = EnumSet.copyOf(List.of(Affinity.CoreSix()));

    private final List<PowerRequirement> powerRequirements = new ArrayList<>();

    private EldrinAltarRecipeBuilder(ItemLike output, int tier) {
        super(TYPE, output, tier, 9, 0);
    }

    private record PowerRequirement(Affinity affinity, int amount) {
    }

    public static EldrinAltarRecipeBuilder eldrinAltar(ItemLike output, int tier) {
        return new EldrinAltarRecipeBuilder(output, tier);
    }

    /**
     * Each of the affinities requires the full {@code amount}.
     */
    public EldrinAltarRecipeBuilder power(int amount, Affinity... affinities) {
        for (Affinity affinity : affinities) {
            powerRequirements.add(new PowerRequirement(affinity, amount));
        }
        return this;
    }

    @Override
    protected void serializeAdditionalData(JsonObject json) {
        JsonArray requirements = new JsonArray();
        for (PowerRequirement requirement : powerRequirements) {
            JsonObject entry = new JsonObject();
            entry.addProperty("affinity", requirement.affinity().name());
            entry.addProperty("amount", requirement.amount());
            requirements.add(entry);
        }
        json.add("power_requirements", requirements);
    }

    @Override
    protected void validate(List<String> problems, ExistingFileHelper existingFileHelper) {
        super.validate(problems, existingFileHelper);

        if (powerRequirements.isEmpty()) {
            problems.add("power_requirements is empty");
        }
        Set<Affinity> listed = EnumSet.noneOf(Affinity.class);
        for (PowerRequirement requirement : powerRequirements) {
            Affinity affinity = requirement.affinity();
            if (!CORE_AFFINITIES.contains(affinity)) {
                problems.add("affinity " + affinity + " is not one of the core affinities " + CORE_AFFINITIES);
            }
            // M&A would only keep the last amount
            if (!listed.add(affinity)) {
                problems.add("affinity " + affinity + " is listed more than once");
            }
            if (requirement.amount() < 1) {
                problems.add("amount " + requirement.amount() + " of affinity " + affinity + " is not positive");
            }
        }
    }
}
