package com.zurrtum.create.content.logistics.item.filter.attribute.attributes;

import com.mojang.serialization.MapCodec;
import com.zurrtum.create.AllItemAttributeTypes;
import com.zurrtum.create.AllItemTags;
import com.zurrtum.create.content.logistics.item.filter.attribute.ItemAttribute;
import com.zurrtum.create.content.logistics.item.filter.attribute.ItemAttributeType;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.FireworkRocketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.*;

public record ColorAttribute(DyeColor color) implements ItemAttribute {
    public static final MapCodec<ColorAttribute> CODEC = DyeColor.CODEC.xmap(ColorAttribute::new, ColorAttribute::color)
        .fieldOf("value");

    public static final StreamCodec<ByteBuf, ColorAttribute> PACKET_CODEC = DyeColor.STREAM_CODEC.map(
        ColorAttribute::new,
        ColorAttribute::color
    );

    private static Collection<DyeColor> findMatchingDyeColors(ItemStack stack) {
        DyeColor color = AllItemTags.getDyeColor(stack);
        if (color != null) {
            return Collections.singletonList(color);
        }

        Set<DyeColor> colors = new HashSet<>();
        if (stack.has(DataComponents.FIREWORKS)) {
            if (stack.getItem() instanceof FireworkRocketItem || stack.is(Items.FIREWORK_STAR)) {
                List<FireworkExplosion> explosions = stack.get(DataComponents.FIREWORKS).explosions();
                for (FireworkExplosion explosion : explosions) {
                    colors.addAll(getFireworkStarColors(explosion));
                }
            }
        }

        Arrays.stream(DyeColor.values())
            .filter(c -> BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().startsWith(c.getName() + "_"))
            .forEach(colors::add);

        return colors;
    }

    private static Collection<DyeColor> getFireworkStarColors(FireworkExplosion explosion) {
        Set<DyeColor> colors = new HashSet<>();
        Arrays.stream(explosion.colors().toIntArray()).mapToObj(ColorAttribute::byFireworkColor).forEach(colors::add);
        Arrays.stream(explosion.fadeColors().toIntArray()).mapToObj(ColorAttribute::byFireworkColor).forEach(colors::add);
        return colors;
    }

    @Nullable
    private static DyeColor byFireworkColor(int color) {
        return switch (color) {
            case 0xF9FFFE -> DyeColor.WHITE;
            case 0xF9801D -> DyeColor.ORANGE;
            case 0xC74EBD -> DyeColor.MAGENTA;
            case 0x3AB3DA -> DyeColor.LIGHT_BLUE;
            case 0xFED83D -> DyeColor.YELLOW;
            case 0x80C71F -> DyeColor.LIME;
            case 0xF38BAA -> DyeColor.PINK;
            case 0x474F52 -> DyeColor.GRAY;
            case 0x9D9D97 -> DyeColor.LIGHT_GRAY;
            case 0x169C9C -> DyeColor.CYAN;
            case 0x8932B8 -> DyeColor.PURPLE;
            case 0x3C44AA -> DyeColor.BLUE;
            case 0x835432 -> DyeColor.BROWN;
            case 0x5E7C16 -> DyeColor.GREEN;
            case 0xB02E26 -> DyeColor.RED;
            case 0x1D1D21 -> DyeColor.BLACK;
            default -> null;
        };
    }

    @Override
    public boolean appliesTo(ItemStack itemStack, Level level) {
        return findMatchingDyeColors(itemStack).stream().anyMatch(color::equals);
    }

    @Override
    public String getTranslationKey() {
        return "color";
    }

    @Override
    public Object[] getTranslationParameters() {
        return new Object[]{Component.translatable("color.minecraft." + color.getName())};
    }

    @Override
    public ItemAttributeType getType() {
        return AllItemAttributeTypes.HAS_COLOR;
    }

    public static class Type implements ItemAttributeType {
        @Override
        public ItemAttribute createAttribute() {
            return new ColorAttribute(DyeColor.PURPLE);
        }

        @Override
        public List<ItemAttribute> getAllAttributes(ItemStack stack, Level level) {
            List<ItemAttribute> list = new ArrayList<>();

            for (DyeColor color : findMatchingDyeColors(stack)) {
                list.add(new ColorAttribute(color));
            }

            return list;
        }

        @Override
        public MapCodec<? extends ItemAttribute> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, ? extends ItemAttribute> packetCodec() {
            return PACKET_CODEC;
        }
    }
}
