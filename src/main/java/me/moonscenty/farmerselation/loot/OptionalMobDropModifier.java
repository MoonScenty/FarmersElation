package me.moonscenty.farmerselation.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import me.moonscenty.farmerselation.config.CommonConfig;
import me.moonscenty.farmerselation.registry.ModLootModifiers;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

/**
 * 선택적 몹 드롭 (설계 문서 6.4): 바닐라 몹 루트 테이블은 그대로 두고, 이 모드의 추가 루트 테이블을 굴려 더한다.
 * 설정 {@code enableOptionalMobDrops}를 끄면 아무것도 더하지 않는다. NeoForge의 add_table 수정자와 같고 설정 검사만 붙었다.
 */
public class OptionalMobDropModifier extends LootModifier {
    public static final MapCodec<OptionalMobDropModifier> CODEC = RecordCodecBuilder.mapCodec(instance -> codecStart(instance)
            .and(ResourceKey.codec(Registries.LOOT_TABLE).fieldOf("table").forGetter(OptionalMobDropModifier::table))
            .apply(instance, OptionalMobDropModifier::new));

    private final ResourceKey<LootTable> table;

    public OptionalMobDropModifier(LootItemCondition[] conditions, ResourceKey<LootTable> table) {
        super(conditions);
        this.table = table;
    }

    public ResourceKey<LootTable> table() {
        return table;
    }

    @SuppressWarnings("deprecation")
    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        if (!CommonConfig.optionalMobDrops()) {
            return generatedLoot;
        }
        // 추가 테이블에는 다시 수정자를 돌리지 않는다 (add_table과 같다: 두 번 바뀌지 않게).
        context.getResolver().get(Registries.LOOT_TABLE, table).ifPresent(extra ->
                extra.value().getRandomItemsRaw(context, LootTable.createStackSplitter(context.getLevel(), generatedLoot::add)));
        return generatedLoot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return ModLootModifiers.OPTIONAL_MOB_DROP.get();
    }
}
