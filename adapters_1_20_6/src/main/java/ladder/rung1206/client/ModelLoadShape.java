/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.client;

import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;

/**
 * The template of 1.21's {@code ModelBakery.getModel} (a replace-body shape patch: this code becomes 1.20.6's method's,
 * the bakery its object). 1.21 loads each queued JSON model right there, which fabric's model loading aims at (its
 * {@code @ModifyVariable} after {@code loadBlockModel} changes the model just loaded, the location it loads being the
 * method's second ResourceLocation local); 1.20.6 loads it in {@code loadModel}, which still loads a block state's
 * variants here. An item's model (1.20.6 queues its inventory location) is loaded here as 1.21 loads it, from its
 * {@code item/} location, and kept under both, as 1.20.6 keeps it. A model that fails to load is the missing one.
 */
public final class ModelLoadShape {
    private ModelLoadShape() {
    }

    public static UnbakedModel getModel(ModelBakery bakery, ResourceLocation location) {
        if (bakery.unbakedCache.containsKey(location)) {
            return bakery.unbakedCache.get(location);
        }
        if (bakery.loadingStack.contains(location)) {
            throw new IllegalStateException("Model " + location + " depends on itself");
        }
        bakery.loadingStack.add(location);
        while (!bakery.loadingStack.isEmpty()) {
            // (the location of the JSON model: the second ResourceLocation local, as 1.21's; the queued one after it)
            ResourceLocation id = bakery.loadingStack.iterator().next();
            ResourceLocation queued = id;
            try {
                if (bakery.unbakedCache.containsKey(queued)) {
                    continue;
                }
                boolean inventory = queued instanceof ModelResourceLocation && "inventory".equals(((ModelResourceLocation) queued).getVariant());
                if (queued instanceof ModelResourceLocation && !inventory) {
                    bakery.loadModel(queued);
                    continue;
                }
                if (inventory) {
                    id = queued.withPrefix("item/");
                }
                UnbakedModel unbakedmodel = bakery.loadBlockModel(id);
                bakery.cacheAndQueueDependencies(queued, unbakedmodel);
                if (inventory) {
                    bakery.unbakedCache.put(id, unbakedmodel);
                }
            } catch (ModelBakery.BlockStateDefinitionException e) {
                ModelBakery.LOGGER.warn(e.getMessage());
                bakery.unbakedCache.put(queued, bakery.unbakedCache.get(ModelBakery.MISSING_MODEL_LOCATION));
            } catch (Exception e) {
                ModelBakery.LOGGER.warn("Model {} (needed by {}) failed to load: {}", queued, location, e);
                bakery.unbakedCache.put(queued, bakery.unbakedCache.get(ModelBakery.MISSING_MODEL_LOCATION));
            } finally {
                bakery.loadingStack.remove(queued);
            }
        }
        return bakery.unbakedCache.getOrDefault(location, bakery.unbakedCache.get(ModelBakery.MISSING_MODEL_LOCATION));
    }
}
