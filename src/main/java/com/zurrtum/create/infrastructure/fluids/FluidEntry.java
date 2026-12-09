package com.zurrtum.create.infrastructure.fluids;

import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.jspecify.annotations.Nullable;

public class FluidEntry {
    public FlowableFluid flowing = new Flowing();
    public FlowableFluid still = new Still();
    public @Nullable BucketItem bucket;
    public @Nullable FluidBlock block;

    private class Flowing extends FlowableFluid {
        public FluidEntry getEntry() {
            return FluidEntry.this;
        }

        @Override
        public FluidState getSource() {
            return still.defaultFluidState();
        }

        @Override
        public ResourceKey<Item> getBucket() {
            return bucket != null ? bucket.builtInRegistryHolder().key() : Items.AIR.builtInRegistryHolder().key();
        }

        @Override
        public BlockState createLegacyBlock(FluidState state) {
            if (block != null) {
                return block.defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(state));
            }
            return Blocks.AIR.defaultBlockState();
        }

        @Override
        public int getAmount(FluidState state) {
            return state.getValue(LEVEL);
        }

        @Override
        public boolean isSource(FluidState state) {
            return false;
        }
    }

    private class Still extends FlowableFluid {
        public FluidEntry getEntry() {
            return FluidEntry.this;
        }

        @Override
        public FluidState getSource() {
            return defaultFluidState();
        }

        @Override
        public ResourceKey<Item> getBucket() {
            return bucket != null ? bucket.builtInRegistryHolder().key() : Items.AIR.builtInRegistryHolder().key();
        }

        @Override
        public BlockState createLegacyBlock(FluidState state) {
            if (block == null) {
                return Blocks.AIR.defaultBlockState();
            }
            return block.defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(state));
        }

        @Override
        public int getAmount(FluidState state) {
            return 8;
        }

        @Override
        public boolean isSource(FluidState state) {
            return true;
        }
    }
}
