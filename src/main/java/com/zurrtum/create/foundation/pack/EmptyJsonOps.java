package com.zurrtum.create.foundation.pack;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.HolderSet.Named;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.Optional;

public class EmptyJsonOps implements HolderGetter<Item> {
    private static final EmptyJsonOps HOLDER_GETTER = new EmptyJsonOps();
    private static final HolderGetter.Provider HOLDER_PROVIDER = new HolderGetter.Provider() {
        @Override
        @SuppressWarnings("unchecked")
        public <E> Optional<? extends HolderGetter<E>> lookup(
            ResourceKey<? extends Registry<? extends E>> registryKey
        ) {
            return Optional.of((HolderGetter<E>) HOLDER_GETTER);
        }
    };
    public static final RegistryOps<JsonElement> INSTANCE = RegistryOps.create(JsonOps.INSTANCE, HOLDER_PROVIDER);

    private EmptyJsonOps() {
    }

    @SuppressWarnings("deprecation")
    public static Ingredient ofTag(TagKey<Item> inputTag) {
        return Ingredient.of(HolderSet.emptyNamed(HOLDER_GETTER, inputTag));
    }

    @Override
    public Optional<Holder.Reference<Item>> get(ResourceKey<Item> id) {
        return Optional.empty();
    }

    @Override
    public Optional<Named<Item>> get(TagKey<Item> id) {
        return Optional.empty();
    }
}
