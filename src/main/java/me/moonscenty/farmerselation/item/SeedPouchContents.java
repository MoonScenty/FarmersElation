package me.moonscenty.farmerselation.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;

/** 종자 주머니에 든 씨앗: 종류와 개수 ({@link SeedPouchItem}). 비었으면 이 값이 없다. */
public record SeedPouchContents(Item seed, int count) {
    public static final Codec<SeedPouchContents> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("seed").forGetter(SeedPouchContents::seed),
            Codec.intRange(1, SeedPouchItem.CAPACITY).fieldOf("count").forGetter(SeedPouchContents::count)
    ).apply(instance, SeedPouchContents::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, SeedPouchContents> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.registry(Registries.ITEM), SeedPouchContents::seed,
            ByteBufCodecs.VAR_INT, SeedPouchContents::count,
            SeedPouchContents::new);
}
