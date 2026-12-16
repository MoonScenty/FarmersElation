package me.moonscenty.farmerselation.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;

/**
 * 포도 바구니에 담긴 포도: 품종(포도 아이템)과 개수. 바구니를 부수면 아이템에 이 값이 붙어
 * 담긴 채로 들고 다니고, 다시 놓으면 그대로 돌아온다
 * ({@link me.moonscenty.farmerselation.registry.ModDataComponents#GRAPE_BASKET_CONTENTS}).
 */
public record GrapeBasketContents(Item grape, int count) {
    public static final Codec<GrapeBasketContents> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("grape").forGetter(GrapeBasketContents::grape),
            Codec.intRange(1, 4096).fieldOf("count").forGetter(GrapeBasketContents::count)
    ).apply(instance, GrapeBasketContents::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, GrapeBasketContents> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.registry(Registries.ITEM), GrapeBasketContents::grape,
            ByteBufCodecs.VAR_INT, GrapeBasketContents::count,
            GrapeBasketContents::new);
}
