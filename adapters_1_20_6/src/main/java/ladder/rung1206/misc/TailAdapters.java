/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.misc;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;

/** Small 1.21 members on 1.20.6 (the X rows): a tame animal's teleport to its owner, an explosion's block triggering, a holder's key. */
public final class TailAdapters {
    private TailAdapters() {
    }

    /**
     * 1.21's {@code TamableAnimal.tryToTeleportToOwner()}: near its owner, on a walkable free place (1.20.6's
     * FollowOwnerGoal does the same from the goal; a flying animal may land on leaves)
     */
    public static void tryToTeleportToOwner(TamableAnimal animal) {
        LivingEntity owner = animal.getOwner();
        if (owner == null) {
            return;
        }
        BlockPos around = owner.blockPosition();
        for (int i = 0; i < 10; i++) {
            int x = animal.getRandom().nextIntBetweenInclusive(-3, 3);
            int z = animal.getRandom().nextIntBetweenInclusive(-3, 3);
            if (Math.abs(x) >= 2 || Math.abs(z) >= 2) {
                int y = animal.getRandom().nextIntBetweenInclusive(-1, 1);
                if (maybeTeleportTo(animal, around.getX() + x, around.getY() + y, around.getZ() + z)) {
                    return;
                }
            }
        }
    }

    private static boolean maybeTeleportTo(TamableAnimal animal, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        if (WalkNodeEvaluator.getPathTypeStatic(animal, pos) != PathType.WALKABLE) {
            return false;
        }
        if (!(animal instanceof FlyingAnimal) && animal.level().getBlockState(pos.below()).getBlock() instanceof LeavesBlock) {
            return false;
        }
        if (!animal.level().noCollision(animal, animal.getBoundingBox().move(pos.subtract(animal.blockPosition())))) {
            return false;
        }
        animal.moveTo(x + 0.5, y, z + 0.5, animal.getYRot(), animal.getXRot());
        animal.getNavigation().stop();
        return true;
    }

    /** 1.21's {@code Explosion.canTriggerBlocks()}: a block-triggering explosion on the server (a breeze's wind charge only with mob griefing) */
    public static boolean canTriggerBlocks(Explosion explosion) {
        Level level = explosion.level;
        if (explosion.getBlockInteraction() != Explosion.BlockInteraction.TRIGGER_BLOCK || level.isClientSide()) {
            return false;
        }
        Entity source = explosion.getDirectSourceEntity();
        return source == null || source.getType() != EntityType.BREEZE_WIND_CHARGE || level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
    }

    /** NeoForge 21's {@code Holder.Reference.getKey()}: its key, null while unbound */
    @Nullable
    public static <T> ResourceKey<T> getKey(Holder.Reference<T> holder) {
        return holder.unwrapKey().orElse(null);
    }

    /** 1.21's {@code GenerationChunkHolder.getChunkIfPresentUnchecked(status)}: 1.20.6's holder's done chunk of that status, else null */
    @Nullable
    public static net.minecraft.world.level.chunk.ChunkAccess getChunkIfPresentUnchecked(net.minecraft.server.level.ChunkHolder holder,
            net.minecraft.world.level.chunk.status.ChunkStatus status) {
        java.util.concurrent.CompletableFuture<net.minecraft.server.level.ChunkResult<net.minecraft.world.level.chunk.ChunkAccess>> future =
                holder.getFutureIfPresentUnchecked(status);
        return future == null ? null : future.getNow(net.minecraft.server.level.ChunkHolder.UNLOADED_CHUNK).orElse(null);
    }

    // ---------------------------------------------------------------- 1.21's registry data that must not stay empty

    /** the flag kept on 1.20.6's registry data (RegistryDataFlagMixin) */
    public interface RequiredNonEmpty {
        boolean ladder$requiredNonEmpty();
    }

    /** the flag 1.21's constructor was given, until 1.20.6's constructor returns */
    private static final ThreadLocal<Boolean> PENDING_REQUIRED = new ThreadLocal<>();

    /** the K row's codec of 1.21's {@code RegistryData(key, codec, requiredNonEmpty)}: the flag is handed over */
    public static com.mojang.serialization.Codec<?> requiredCodec(net.minecraft.resources.ResourceKey<?> key, com.mojang.serialization.Codec<?> codec,
            boolean requiredNonEmpty) {
        PENDING_REQUIRED.set(requiredNonEmpty);
        return codec;
    }

    /** the handed-over flag, once (false: 1.20.6's own constructor) */
    public static boolean takePendingRequiredNonEmpty() {
        Boolean flag = PENDING_REQUIRED.get();
        PENDING_REQUIRED.remove();
        return flag != null && flag;
    }

    /** 1.21's {@code RegistryData.requiredNonEmpty()}: the kept flag (RegistryDataFlagMixin; 1.21's loader check runs there too) */
    public static boolean requiredNonEmpty(net.minecraft.resources.RegistryDataLoader.RegistryData<?> data) {
        return ((RequiredNonEmpty) (Object) data).ladder$requiredNonEmpty();
    }

    /** 1.21's {@code stack.hurtEnemy(target, attacker)}: 1.20.6's (its stat and its post-hurt effects), and whether the item hurt */
    public static boolean hurtEnemy(net.minecraft.world.item.ItemStack stack, LivingEntity target, net.minecraft.world.entity.player.Player attacker) {
        net.minecraft.world.item.Item item = stack.getItem();
        net.minecraft.world.item.enchantment.ItemEnchantments enchantments = stack.getEnchantments();
        if (item.hurtEnemy(stack, target, attacker)) {
            attacker.awardStat(net.minecraft.stats.Stats.ITEM_USED.get(item));
            net.minecraft.world.item.enchantment.EnchantmentHelper.doPostItemStackHurtEffects(attacker, target, enchantments);
            return true;
        }
        return false;
    }

    /** 1.21's {@code entity.getExperienceReward(level, killer)}: 1.20.6's experience of the entity */
    public static int getExperienceReward(LivingEntity entity, net.minecraft.server.level.ServerLevel level, @Nullable Entity killer) {
        return entity.getExperienceReward();
    }

    /** 1.21's {@code TamableAnimal.canTeleportTo(pos)}: a walkable free place (a flying animal may stand on leaves) */
    public static boolean canTeleportTo(TamableAnimal animal, BlockPos pos) {
        if (WalkNodeEvaluator.getPathTypeStatic(animal, pos) != PathType.WALKABLE) {
            return false;
        }
        if (!(animal instanceof FlyingAnimal) && animal.level().getBlockState(pos.below()).getBlock() instanceof LeavesBlock) {
            return false;
        }
        return animal.level().noCollision(animal, animal.getBoundingBox().move(pos.subtract(animal.blockPosition())));
    }

    /** NeoForge 21's {@code level.getCapability(cap, pos)} of a capability without context */
    @Nullable
    public static <T> T getCapability(net.neoforged.neoforge.common.extensions.ILevelExtension level, net.neoforged.neoforge.capabilities.BlockCapability<T, Void> cap, BlockPos pos) {
        return level.getCapability(cap, pos, null);
    }

    /** NeoForge 21's {@code level.getCapability(cap, pos, state, blockEntity)} of a capability without context */
    @Nullable
    public static <T> T getCapability(net.neoforged.neoforge.common.extensions.ILevelExtension level, net.neoforged.neoforge.capabilities.BlockCapability<T, Void> cap, BlockPos pos,
            @Nullable net.minecraft.world.level.block.state.BlockState state, @Nullable net.minecraft.world.level.block.entity.BlockEntity blockEntity) {
        return level.getCapability(cap, pos, state, blockEntity, null);
    }

    /** 1.21's {@code raider.applyRaidBuffs(level, wave, captain)}: 1.20.6's of the wave and captain */
    public static void applyRaidBuffs(net.minecraft.world.entity.raid.Raider raider, net.minecraft.server.level.ServerLevel level, int wave, boolean captain) {
        raider.applyRaidBuffs(wave, captain);
    }

    /** 1.21's {@code AttributeMap.attributesToSync} and {@code attributesToUpdate}: kept apart on 1.20.6's map (AttributeMapSetsMixin) */
    public static java.util.Set<net.minecraft.world.entity.ai.attributes.AttributeInstance> attributesToSync(net.minecraft.world.entity.ai.attributes.AttributeMap map) {
        return ((AttributeSets) map).ladder$attributesToSync();
    }

    public static java.util.Set<net.minecraft.world.entity.ai.attributes.AttributeInstance> attributesToUpdate(net.minecraft.world.entity.ai.attributes.AttributeMap map) {
        return ((AttributeSets) map).ladder$attributesToUpdate();
    }

    /** 1.21's {@code modifiers.forEach(group, action)}: the entries of exactly that slot group */
    public static void forEach(net.minecraft.world.item.component.ItemAttributeModifiers modifiers, net.minecraft.world.entity.EquipmentSlotGroup group,
            java.util.function.BiConsumer<Holder<net.minecraft.world.entity.ai.attributes.Attribute>, net.minecraft.world.entity.ai.attributes.AttributeModifier> action) {
        for (net.minecraft.world.item.component.ItemAttributeModifiers.Entry entry : modifiers.modifiers()) {
            if (entry.slot().equals(group)) {
                action.accept(entry.attribute(), entry.modifier());
            }
        }
    }

    /** NeoForge 21's {@code event.getDefaultModifiers()}: the item's original modifiers of the event's slot */
    public static net.minecraft.world.item.component.ItemAttributeModifiers getDefaultModifiers(net.neoforged.neoforge.event.ItemAttributeModifierEvent event) {
        net.minecraft.world.item.component.ItemAttributeModifiers.Builder builder = net.minecraft.world.item.component.ItemAttributeModifiers.builder();
        net.minecraft.world.entity.EquipmentSlotGroup group = net.minecraft.world.entity.EquipmentSlotGroup.bySlot(event.getSlotType());
        event.getOriginalModifiers().forEach((attribute, modifier) -> builder.add(attribute, modifier, group));
        return builder.build();
    }

    /** NeoForge 21's {@code event.replaceModifier(attribute, modifier, group)}: one of the same id goes, this one comes (for the event's slot) */
    public static void replaceModifier(net.neoforged.neoforge.event.ItemAttributeModifierEvent event, Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute,
            net.minecraft.world.entity.ai.attributes.AttributeModifier modifier, net.minecraft.world.entity.EquipmentSlotGroup group) {
        if (!group.test(event.getSlotType())) {
            return;
        }
        for (net.minecraft.world.entity.ai.attributes.AttributeModifier old : java.util.List.copyOf(event.getModifiers().get(attribute))) {
            if (old.id().equals(modifier.id())) {
                event.removeModifier(attribute, old);
            }
        }
        event.addModifier(attribute, modifier);
    }

    /** NeoForge 21's {@code new Compostable(chance, canVillagerCompost)}: 1.20.6's chance (villagers compost by 1.20.6's own rule) */
    public static float compostChance(float chance, boolean canVillagerCompost) {
        return chance;
    }

    /** 1.21's {@code ShapedRecipePattern.symmetrical}: the pattern reads the same mirrored */
    public static boolean symmetrical(net.minecraft.world.item.crafting.ShapedRecipePattern pattern) {
        Boolean set = SYMMETRY_SET.get(pattern);
        if (set != null) {
            return set;
        }
        int width = pattern.width(), height = pattern.height();
        net.minecraft.core.NonNullList<net.minecraft.world.item.crafting.Ingredient> ingredients = pattern.ingredients();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width / 2; x++) {
                if (!ingredients.get(y * width + x).equals(ingredients.get(y * width + width - 1 - x))) {
                    return false;
                }
            }
        }
        return true;
    }

    /** the K row's UUID of 1.21's {@code new MobEffect.AttributeTemplate(id, amount, operation)} */
    public static java.util.UUID templateUuid(net.minecraft.resources.ResourceLocation id, double amount, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation operation) {
        return AttributeIds.uuid(id);
    }

    /** 1.21's {@code entry.matches(attribute, id)}: the same attribute and the id's modifier */
    public static boolean matches(net.minecraft.world.item.component.ItemAttributeModifiers.Entry entry, Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute,
            net.minecraft.resources.ResourceLocation id) {
        return entry.attribute().equals(attribute) && entry.modifier().id().equals(AttributeIds.uuid(id));
    }

    // ---------------------------------------------------------------- a block's experience drop (NeoForge 21's getExpDrop)

    /** the A plan's level of NeoForge 21's getExpDrop: 1.20.6 passes a reader (the level it is) */
    @Nullable
    public static net.minecraft.world.level.LevelAccessor accessorOf(net.minecraft.world.level.LevelReader level) {
        return level instanceof net.minecraft.world.level.LevelAccessor accessor ? accessor : null;
    }

    @Nullable
    public static net.minecraft.world.level.block.entity.BlockEntity blockEntityAt(net.minecraft.world.level.LevelReader level, BlockPos pos) {
        return level.getBlockEntity(pos);
    }

    /** the breaker 1.20.6 doesn't pass */
    @Nullable
    public static Entity noBreaker() {
        return null;
    }

    /** the tool of 1.20.6's fortune and silk touch levels (1.20.6 passes the levels: a stand-in stack that has them) */
    public static net.minecraft.world.item.ItemStack toolWith(int fortune, int silkTouch) {
        if (fortune <= 0 && silkTouch <= 0) {
            return net.minecraft.world.item.ItemStack.EMPTY;
        }
        net.minecraft.world.item.ItemStack tool = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STICK);
        if (fortune > 0) {
            tool.enchant(net.minecraft.world.item.enchantment.Enchantments.FORTUNE, fortune);
        }
        if (silkTouch > 0) {
            tool.enchant(net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH, silkTouch);
        }
        return tool;
    }

    /** the symmetry a mod set on a pattern (1.20.6's pattern hasn't the field): its reads give it back */
    private static final java.util.Map<net.minecraft.world.item.crafting.ShapedRecipePattern, Boolean> SYMMETRY_SET =
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

    /** a mod's write of the pattern's symmetry */
    public static void setSymmetrical(net.minecraft.world.item.crafting.ShapedRecipePattern pattern, boolean symmetrical) {
        SYMMETRY_SET.put(pattern, symmetrical);
    }

    /** a mod's swap of the attribute sets (lithium's faster sets): the map uses the new set from then on */
    @SuppressWarnings("unchecked")
    public static void setAttributesToSync(net.minecraft.world.entity.ai.attributes.AttributeMap map, java.util.Set<?> set) {
        ((AttributeSets) map).ladder$setAttributesToSync((java.util.Set<net.minecraft.world.entity.ai.attributes.AttributeInstance>) set);
    }

    @SuppressWarnings("unchecked")
    public static void setAttributesToUpdate(net.minecraft.world.entity.ai.attributes.AttributeMap map, java.util.Set<?> set) {
        ((AttributeSets) map).ladder$setAttributesToUpdate((java.util.Set<net.minecraft.world.entity.ai.attributes.AttributeInstance>) set);
    }

    /** NeoForge 21's {@code block.getExpDrop(state, level, pos, blockEntity, breaker, tool)}: 20.6's of the tool's fortune and silk touch */
    public static int getExpDrop(net.neoforged.neoforge.common.extensions.IBlockExtension block, net.minecraft.world.level.block.state.BlockState state,
            net.minecraft.world.level.LevelAccessor level, BlockPos pos, @Nullable net.minecraft.world.level.block.entity.BlockEntity blockEntity,
            @Nullable Entity breaker, net.minecraft.world.item.ItemStack tool) {
        int fortune = net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(net.minecraft.world.item.enchantment.Enchantments.FORTUNE, tool);
        int silk = net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH, tool);
        return block.getExpDrop(state, level, level.getRandom(), pos, fortune, silk);
    }

    /** 1.21's {@code player.startAutoSpinAttack(ticks, damage, stack)}: 1.20.6's spin of those ticks (its own damage) */
    public static void startAutoSpinAttack(net.minecraft.world.entity.player.Player player, int ticks, float damage, net.minecraft.world.item.ItemStack stack) {
        player.startAutoSpinAttack(ticks);
    }

    /** the K row's enchantment of 1.21's {@code new EnchantmentInstance(holder, level)} */
    public static net.minecraft.world.item.enchantment.Enchantment holderValue(Holder<net.minecraft.world.item.enchantment.Enchantment> holder, int level) {
        return holder.value();
    }

    /** NeoForge 21's {@code ItemAbilities.SHEARS_REMOVE_ARMOR} */
    public static net.neoforged.neoforge.common.ToolAction shearsRemoveArmor() {
        return net.neoforged.neoforge.common.ToolAction.get("shears_remove_armor");
    }

    /** 1.21's {@code mob.enchantSpawnedWeapon(level, random, difficulty)}: 1.20.6's of the difficulty's multiplier */
    public static void enchantSpawnedWeapon(net.minecraft.world.entity.Mob mob, net.minecraft.world.level.ServerLevelAccessor level, net.minecraft.util.RandomSource random,
            net.minecraft.world.DifficultyInstance difficulty) {
        ((ladder.rung1206.mixin.MobInvoker) mob).ladder$enchantSpawnedWeapon(random, difficulty.getSpecialMultiplier());
    }

    /** 1.21's {@code selector.contextFreePredicates}: 1.20.6's one predicate (made of the same filters) */
    public static java.util.List<java.util.function.Predicate<net.minecraft.world.entity.Entity>> contextFreePredicates(
            net.minecraft.commands.arguments.selector.EntitySelector selector) {
        return java.util.List.of(selector.predicate);
    }

    /** the K row's predicate of 1.21's {@code new EntitySelector(..., contextFreePredicates, ...)}: all of them */
    public static java.util.function.Predicate<net.minecraft.world.entity.Entity> selectorPredicate(int maxResults, boolean includesEntities, boolean worldLimited,
            java.util.List<java.util.function.Predicate<net.minecraft.world.entity.Entity>> predicates, net.minecraft.advancements.critereon.MinMaxBounds.Doubles range,
            java.util.function.Function<net.minecraft.world.phys.Vec3, net.minecraft.world.phys.Vec3> position, net.minecraft.world.phys.AABB aabb,
            java.util.function.BiConsumer<net.minecraft.world.phys.Vec3, java.util.List<? extends net.minecraft.world.entity.Entity>> order, boolean currentEntity,
            String playerName, java.util.UUID entityUUID, net.minecraft.world.entity.EntityType<?> type, boolean usesSelector) {
        java.util.List<java.util.function.Predicate<net.minecraft.world.entity.Entity>> all = java.util.List.copyOf(predicates);
        return entity -> {
            for (java.util.function.Predicate<net.minecraft.world.entity.Entity> p : all) {
                if (!p.test(entity)) {
                    return false;
                }
            }
            return true;
        };
    }

    /**
     * 1.21's {@code PaintingVariant.DIRECT_CODEC}: its width and height in blocks and its asset id (1.20.6's variant is its
     * size in pixels, its registry name the asset; a decoded variant is a value, not registered: 1.20.6 has no data
     * pack paintings).
     */
    public static com.mojang.serialization.Codec<net.minecraft.world.entity.decoration.PaintingVariant> paintingVariantDirectCodec() {
        return com.mojang.serialization.codecs.RecordCodecBuilder.create(i -> i.group(
                net.minecraft.util.ExtraCodecs.intRange(1, 16).fieldOf("width").forGetter(v -> v.getWidth() / 16),
                net.minecraft.util.ExtraCodecs.intRange(1, 16).fieldOf("height").forGetter(v -> v.getHeight() / 16),
                net.minecraft.resources.ResourceLocation.CODEC.fieldOf("asset_id").forGetter(v -> {
                    net.minecraft.resources.ResourceLocation key = net.minecraft.core.registries.BuiltInRegistries.PAINTING_VARIANT.getKey(v);
                    return key != null ? key : new net.minecraft.resources.ResourceLocation("minecraft", "kebab");
                })).apply(i, (width, height, asset) -> new net.minecraft.world.entity.decoration.PaintingVariant(width * 16, height * 16)));
    }



}
