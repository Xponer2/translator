/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.enchantment;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * 1.21's enchantments are data (data/<namespace>/enchantment/<name>.json); 1.20.6's are a built-in registry of classes.
 * The mods' enchantments are made from their jars' data when the enchantments register: 1.20.6 enchantments with the
 * definition of the file (items, weight, levels, costs, slots), its exclusive set and the treasure and curse tags. Their
 * 1.21 effects are kept by enchantment (EFFECTS) for the effects engine.
 */
public final class DataEnchantments {
    private static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger("ladder");
    /** a data enchantment's 1.21 effects, as its file has them */
    public static final Map<Enchantment, JsonObject> EFFECTS = new ConcurrentHashMap<>();

    private DataEnchantments() {
    }

    public static void register(IEventBus modBus) {
        modBus.addListener(DataEnchantments::onRegister);
    }

    private static void onRegister(RegisterEvent event) {
        if (!event.getRegistryKey().equals(Registries.ENCHANTMENT)) {
            return;
        }
        for (var info : ModList.get().getModFiles()) {
            Path data = info.getFile().getSecureJar().getRootPath().resolve("data");
            if (!Files.isDirectory(data)) {
                continue;
            }
            try (Stream<Path> namespaces = Files.list(data)) {
                for (Path namespace : (Iterable<Path>) namespaces::iterator) {
                    Path folder = namespace.resolve("enchantment");
                    if (Files.isDirectory(folder)) {
                        registerFolder(event, namespace.getFileName().toString().replace("/", ""), folder);
                    }
                }
            } catch (IOException e) {
                LOGGER.warn("can't read the enchantments of {}", info.getFile().getFileName(), e);
            }
        }
    }

    private static void registerFolder(RegisterEvent event, String namespace, Path folder) throws IOException {
        try (Stream<Path> files = Files.walk(folder)) {
            for (Path file : (Iterable<Path>) files::iterator) {
                String name = folder.relativize(file).toString().replace('\\', '/');
                if (!name.endsWith(".json") || Files.isDirectory(file)) {
                    continue;
                }
                ResourceLocation id = new ResourceLocation(namespace, name.substring(0, name.length() - ".json".length()));
                if (BuiltInRegistries.ENCHANTMENT.containsKey(id)) {
                    // the game's own (a mod's file overriding a vanilla enchantment): 1.20.6 keeps its own
                    continue;
                }
                try (Reader reader = Files.newBufferedReader(file)) {
                    JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                    Data made = new Data(definition(json), set(json, "exclusive_set"));
                    JsonObject effects = json.has("effects") && json.get("effects").isJsonObject() ? json.getAsJsonObject("effects") : null;
                    if (effects != null) {
                        EFFECTS.put(made, effects);
                    }
                    Enchantment enchantment = modified(id, made);
                    if (enchantment != made) {
                        // (a listener rebuilt it: the file's one is never registered, its holder goes)
                        forget(made);
                        if (effects != null) {
                            // (its file's effects stay its own; what a listener added comes on top: EnchantEffects)
                            EFFECTS.put(enchantment, effects);
                        }
                    }
                    event.register(Registries.ENCHANTMENT, id, () -> enchantment);
                } catch (RuntimeException e) {
                    LOGGER.warn("an enchantment {} that can't be read: {}", id, e.toString());
                }
            }
        }
    }

    /**
     * fabric's EnchantmentEvents.MODIFY (forgified fabric API's item API, when it is loaded): 1.21 fires it for each
     * enchantment its data registry loads (fabric's mixin into the registry loader, a path 1.20.6's enchantments never
     * take); here for each enchantment of a mod's data, its listeners changing it through 1.21's builder
     */
    private static Enchantment modified(ResourceLocation id, Enchantment enchantment) {
        try {
            Class<?> util = Class.forName("net.fabricmc.fabric.impl.item.EnchantmentUtil", true, DataEnchantments.class.getClassLoader());
            Class<?> source = Class.forName("net.fabricmc.fabric.api.item.v1.EnchantmentSource", true, DataEnchantments.class.getClassLoader());
            Object mod = source.getField("MOD").get(null);
            java.lang.reflect.Method modify = util.getMethod("modify", net.minecraft.resources.ResourceKey.class, Enchantment.class, source);
            Object changed = modify.invoke(null, net.minecraft.resources.ResourceKey.create(Registries.ENCHANTMENT, id), enchantment, mod);
            return changed instanceof Enchantment e ? e : enchantment;
        } catch (ClassNotFoundException e) {
            return enchantment;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            LOGGER.warn("fabric's enchantment listeners couldn't change {}: {}", id, e.toString());
            return enchantment;
        }
    }

    /**
     * an enchantment made and not registered (1.20.6's enchantment takes a holder of the registry as it is made, and the
     * registry won't freeze with one left): its holder leaves the registry's list
     */
    private static void forget(Enchantment unused) {
        if (BuiltInRegistries.ENCHANTMENT instanceof net.minecraft.core.MappedRegistry<Enchantment> registry
                && registry.unregisteredIntrusiveHolders != null) {
            registry.unregisteredIntrusiveHolders.remove(unused);
        }
    }

    /** 1.21's {@code Enchantment.enchantment(definition)}: a builder of it */
    public static ladder.rung1206.provided.EnchantmentBuilder enchantment(Enchantment.EnchantmentDefinition definition) {
        return new ladder.rung1206.provided.EnchantmentBuilder(definition);
    }

    /**
     * 1.21's {@code new Enchantment(description, definition, exclusiveSet, effects)}: a 1.20.6 enchantment of the definition,
     * its exclusive set the holder set's (by tag or by entries), the effects kept for the effects engine (EnchantEffects)
     */
    public static Enchantment create(net.minecraft.network.chat.Component description, Enchantment.EnchantmentDefinition definition,
            net.minecraft.core.HolderSet<Enchantment> exclusiveSet, net.minecraft.core.component.DataComponentMap effects) {
        Data made = new Data(definition, set(exclusiveSet));
        if (!effects.isEmpty()) {
            EnchantEffects.add(made, effects);
        }
        return made;
    }

    /** an enchantment set of a holder set: its tag, or the keys of its entries */
    private static EnchantmentSet set(net.minecraft.core.HolderSet<Enchantment> holders) {
        if (holders == null) {
            return EnchantmentSet.NONE;
        }
        Optional<TagKey<Enchantment>> tag = holders.unwrapKey();
        if (tag.isPresent()) {
            return new EnchantmentSet(tag, Set.of());
        }
        Set<ResourceLocation> ids = new LinkedHashSet<>();
        holders.forEach(h -> h.unwrapKey().ifPresent(k -> ids.add(k.location())));
        return new EnchantmentSet(Optional.empty(), ids);
    }

    private static Enchantment.EnchantmentDefinition definition(JsonObject json) {
        TagKey<Item> supported = itemTag(json.get("supported_items"));
        Optional<TagKey<Item>> primary = json.has("primary_items") ? Optional.of(itemTag(json.get("primary_items"))) : Optional.empty();
        return new Enchantment.EnchantmentDefinition(supported, primary, json.get("weight").getAsInt(), json.get("max_level").getAsInt(),
                cost(json.getAsJsonObject("min_cost")), cost(json.getAsJsonObject("max_cost")), json.get("anvil_cost").getAsInt(),
                FeatureFlags.DEFAULT_FLAGS, slots(json.get("slots")));
    }

    /** an item set by tag ("#ns:path"); a list or an item has no tag in 1.20.6: an empty one of that name */
    private static TagKey<Item> itemTag(JsonElement value) {
        String text = value.isJsonPrimitive() ? value.getAsString() : "ladder:none";
        return TagKey.create(Registries.ITEM, new ResourceLocation(text.startsWith("#") ? text.substring(1) : "ladder:none"));
    }

    private static Enchantment.Cost cost(JsonObject cost) {
        return new Enchantment.Cost(cost.get("base").getAsInt(), cost.get("per_level_above_first").getAsInt());
    }

    /** 1.21's slot groups as 1.20.6's slots */
    private static EquipmentSlot[] slots(JsonElement value) {
        Set<EquipmentSlot> slots = new LinkedHashSet<>();
        List<JsonElement> groups = new ArrayList<>();
        if (value.isJsonArray()) {
            value.getAsJsonArray().forEach(groups::add);
        } else {
            groups.add(value);
        }
        for (JsonElement g : groups) {
            switch (g.getAsString()) {
                case "any" -> slots.addAll(List.of(EquipmentSlot.values()));
                case "mainhand" -> slots.add(EquipmentSlot.MAINHAND);
                case "offhand" -> slots.add(EquipmentSlot.OFFHAND);
                case "hand" -> slots.addAll(List.of(EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND));
                case "feet" -> slots.add(EquipmentSlot.FEET);
                case "legs" -> slots.add(EquipmentSlot.LEGS);
                case "chest" -> slots.add(EquipmentSlot.CHEST);
                case "head" -> slots.add(EquipmentSlot.HEAD);
                case "armor" -> slots.addAll(List.of(EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD));
                case "body" -> slots.add(EquipmentSlot.BODY);
                default -> {
                }
            }
        }
        return slots.toArray(EquipmentSlot[]::new);
    }

    /** an enchantment set: a tag ("#ns:path") or ids */
    private static EnchantmentSet set(JsonObject json, String key) {
        if (!json.has(key)) {
            return EnchantmentSet.NONE;
        }
        JsonElement value = json.get(key);
        if (value.isJsonPrimitive() && value.getAsString().startsWith("#")) {
            return new EnchantmentSet(Optional.of(TagKey.create(Registries.ENCHANTMENT, new ResourceLocation(value.getAsString().substring(1)))), Set.of());
        }
        Set<ResourceLocation> ids = new LinkedHashSet<>();
        if (value.isJsonArray()) {
            value.getAsJsonArray().forEach(e -> ids.add(new ResourceLocation(e.getAsString())));
        } else {
            ids.add(new ResourceLocation(value.getAsString()));
        }
        return new EnchantmentSet(Optional.empty(), ids);
    }

    record EnchantmentSet(Optional<TagKey<Enchantment>> tag, Set<ResourceLocation> ids) {
        static final EnchantmentSet NONE = new EnchantmentSet(Optional.empty(), Set.of());

        boolean contains(Enchantment enchantment) {
            ResourceLocation id = BuiltInRegistries.ENCHANTMENT.getKey(enchantment);
            return id != null && (this.ids.contains(id)
                    || this.tag.isPresent() && BuiltInRegistries.ENCHANTMENT.wrapAsHolder(enchantment).is(this.tag.get()));
        }
    }

    /** an enchantment of a mod's data: its definition, its exclusive set, treasure and curse by 1.21's tags */
    static final class Data extends Enchantment {
        private static final TagKey<Enchantment> TREASURE = TagKey.create(Registries.ENCHANTMENT, new ResourceLocation("treasure"));
        private static final TagKey<Enchantment> CURSE = TagKey.create(Registries.ENCHANTMENT, new ResourceLocation("curse"));
        private static final TagKey<Enchantment> NON_TREASURE = TagKey.create(Registries.ENCHANTMENT, new ResourceLocation("non_treasure"));
        private final EnchantmentSet exclusive;

        Data(EnchantmentDefinition definition, EnchantmentSet exclusive) {
            super(definition);
            this.exclusive = exclusive;
        }

        private boolean is(TagKey<Enchantment> tag) {
            return BuiltInRegistries.ENCHANTMENT.wrapAsHolder(this).is(tag);
        }

        @Override
        protected boolean checkCompatibility(Enchantment other) {
            return super.checkCompatibility(other) && !this.exclusive.contains(other);
        }

        @Override
        public boolean isTreasureOnly() {
            return this.is(TREASURE);
        }

        @Override
        public boolean isCurse() {
            return this.is(CURSE);
        }

        @Override
        public boolean isDiscoverable() {
            return this.is(NON_TREASURE) || !this.is(TREASURE);
        }
    }
}
