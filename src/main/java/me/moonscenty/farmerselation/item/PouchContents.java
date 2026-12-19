package me.moonscenty.farmerselation.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;

/** 주머니에 든 것: 종류와 개수 ({@link PouchItem}). 비었으면 이 값이 없다. */
public record PouchContents(Item item, int count) {
    public static final StreamCodec<RegistryFriendlyByteBuf, PouchContents> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.registry(Registries.ITEM), PouchContents::item,
            ByteBufCodecs.VAR_INT, PouchContents::count,
            PouchContents::new);

    /** @param field 저장할 때 종류를 적는 이름 (종자 주머니는 seed, 비료 주머니는 fertilizer) */
    public static Codec<PouchContents> codec(String field) {
        return RecordCodecBuilder.create(instance -> instance.group(
                BuiltInRegistries.ITEM.byNameCodec().fieldOf(field).forGetter(PouchContents::item),
                Codec.intRange(1, PouchItem.CAPACITY).fieldOf("count").forGetter(PouchContents::count)
        ).apply(instance, PouchContents::new));
    }
}
