package com.zurrtum.create.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.zurrtum.create.foundation.item.CustomBlockPlaceContext;
import com.zurrtum.create.foundation.item.ItemPlacementSoundContext;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockItem.class)
public class BlockItemMixin {
    @WrapOperation(method = "useOn(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;", at = @At(value = "NEW", target = "(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/item/context/BlockPlaceContext;"))
    private BlockPlaceContext replaceContext(UseOnContext context, Operation<BlockPlaceContext> original) {
        if (context instanceof CustomBlockPlaceContext placementContext) {
            return placementContext;
        }
        return original.call(context);
    }

    @WrapOperation(method = "place(Lnet/minecraft/world/item/context/BlockPlaceContext;)Lnet/minecraft/world/InteractionResult;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSounds(Lnet/minecraft/world/level/LevelReader;)Lnet/minecraft/world/level/block/sounds/BlockSoundSet;"))
    private BlockSoundSet checkSound(
        BlockState instance,
        LevelReader level,
        Operation<BlockSoundSet> original,
        @Local(argsOnly = true) BlockPlaceContext placeContext,
        @Share("group") LocalRef<ItemPlacementSoundContext> group
    ) {
        if (placeContext instanceof ItemPlacementSoundContext context) {
            group.set(context);
            return BlockSoundSet.EMPTY;
        }
        return original.call(instance, level);
    }

    @WrapOperation(method = "place(Lnet/minecraft/world/item/context/BlockPlaceContext;)Lnet/minecraft/world/InteractionResult;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/BlockItem;getPlaceSound(Lnet/minecraft/world/level/block/sounds/BlockSoundSet;)Lnet/minecraft/core/Holder;"))
    private Holder<SoundEvent> getGroup(
        BlockItem instance,
        BlockSoundSet soundSet,
        Operation<Holder<SoundEvent>> original,
        @Share("group") LocalRef<ItemPlacementSoundContext> group
    ) {
        ItemPlacementSoundContext context = group.get();
        if (context != null) {
            SoundEvent sound = context.getSound();
            if (sound != null) {
                return BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound);
            }
        }
        return original.call(instance, soundSet);
    }

    @WrapOperation(method = "place(Lnet/minecraft/world/item/context/BlockPlaceContext;)Lnet/minecraft/world/InteractionResult;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/sounds/BlockSoundSet;volume()F"))
    private float getVolume(
        BlockSoundSet instance,
        Operation<Float> original,
        @Share("group") LocalRef<ItemPlacementSoundContext> group
    ) {
        if (group.get() != null && instance == BlockSoundSet.EMPTY) {
            return group.get().getVolume();
        }
        return original.call(instance);
    }

    @WrapOperation(method = "place(Lnet/minecraft/world/item/context/BlockPlaceContext;)Lnet/minecraft/world/InteractionResult;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/sounds/BlockSoundSet;pitch()F"))
    private float getPitch(
        BlockSoundSet instance,
        Operation<Float> original,
        @Share("group") LocalRef<ItemPlacementSoundContext> group
    ) {
        if (group.get() != null && instance == BlockSoundSet.EMPTY) {
            return group.get().getPitch();
        }
        return original.call(instance);
    }
}
