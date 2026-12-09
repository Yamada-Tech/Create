package com.zurrtum.create.client.foundation.blockEntity.behaviour.audio;

import com.zurrtum.create.AllSoundEvents;
import com.zurrtum.create.content.kinetics.saw.SawBlockEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;

public class SawAudioBehaviour extends KineticAudioBehaviour<SawBlockEntity> {
    public SawAudioBehaviour(SawBlockEntity be) {
        super(be);
    }

    @Override
    public void tickAudio() {
        super.tickAudio();
        if (blockEntity.getSpeed() == 0) {
            return;
        }

        if (!blockEntity.playEvent.isEmpty()) {
            // 26.4: BlockState.getSoundType() was removed; treat planks/logs as wood via the item.
            boolean isWood = blockEntity.playEvent.is(net.minecraft.tags.ItemTags.PLANKS)
                || blockEntity.playEvent.is(net.minecraft.tags.ItemTags.LOGS_THAT_BURN);
            blockEntity.spawnEventParticles(blockEntity.playEvent);
            blockEntity.playEvent = ItemStack.EMPTY;
            if (!isWood) {
                AllSoundEvents.SAW_ACTIVATE_STONE.playAt(getLevel(), getPos(), 3, 1, true);
            } else {
                AllSoundEvents.SAW_ACTIVATE_WOOD.playAt(getLevel(), getPos(), 3, 1, true);
            }
        }
    }
}
