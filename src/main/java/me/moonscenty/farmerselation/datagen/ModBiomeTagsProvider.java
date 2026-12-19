package me.moonscenty.farmerselation.datagen;

import java.util.concurrent.CompletableFuture;

import me.moonscenty.farmerselation.FarmersElation;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.BiomeTagsProvider;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * 야생 작물이 나는 바이옴. 설계 문서 12.1절(평원: 보리·옥수수)을 따르고, 문서에 없는 작물은 원산지에 가깝게 정했다.
 * 공용 태그(c:)로 묶어서 다른 모드가 추가한 바이옴에도 생성된다. 데이터팩으로 태그를 고쳐 바이옴을 바꿀 수 있다.
 */
final class ModBiomeTagsProvider extends BiomeTagsProvider {
    ModBiomeTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup, ExistingFileHelper fileHelper) {
        super(output, lookup, FarmersElation.MOD_ID, fileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        // 포도 농장: 평원, 해바라기 평원, 초원, 사바나, 사바나 고원.
        tag(me.moonscenty.farmerselation.world.ModStructures.HAS_VINEYARD).add(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS,
                Biomes.MEADOW, Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU);
        // 버려진 네더 농장: 화산 토양 작물이 나는 네더 황무지와 현무암 삼각주.
        tag(me.moonscenty.farmerselation.world.ModStructures.HAS_ABANDONED_NETHER_FARM).add(Biomes.NETHER_WASTES, Biomes.BASALT_DELTAS);
        // 고대 온실: 엔드 바깥 섬의 고지와 중부 (가운데 섬과 작은 섬 무리는 뺀다).
        tag(me.moonscenty.farmerselation.world.ModStructures.HAS_ANCIENT_GREENHOUSE).add(Biomes.END_HIGHLANDS, Biomes.END_MIDLANDS);
        // 영혼 양조장: 영혼포도가 나는 영혼 모래 골짜기.
        tag(me.moonscenty.farmerselation.world.ModStructures.HAS_SOUL_BREWERY).add(Biomes.SOUL_SAND_VALLEY);
        // 과수원: 평원, 해바라기 평원, 초원. 숲에는 두지 않는다 (나중에 자라는 숲 나무가 과수원에 끼어든다).
        tag(me.moonscenty.farmerselation.world.ModStructures.HAS_ORCHARD).add(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.MEADOW);
        // 풍차 방앗간: 평원, 해바라기 평원, 사바나 (바람 부는 너른 들).
        tag(me.moonscenty.farmerselation.world.ModStructures.HAS_WINDMILL).add(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.SAVANNA);
        // 제과점: 평원, 해바라기 평원, 초원, 눈 덮인 평원 (굴뚝 연기 나는 겨울 빵집).
        tag(me.moonscenty.farmerselation.world.ModStructures.HAS_BAKERY)
                .add(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.MEADOW, Biomes.SNOWY_PLAINS);
        // 선술집: 평원, 해바라기 평원, 사바나, 눈 덮인 평원 (길 가던 사람이 쉬어 가는 너른 들).
        tag(me.moonscenty.farmerselation.world.ModStructures.HAS_TAVERN)
                .add(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.SAVANNA, Biomes.SNOWY_PLAINS);
        // 사암 건조장: 사막.
        tag(me.moonscenty.farmerselation.world.ModStructures.HAS_DRYING_YARD).add(Biomes.DESERT);
        // 오아시스 농장: 사막.
        tag(me.moonscenty.farmerselation.world.ModStructures.HAS_OASIS_FARM).add(Biomes.DESERT);
        // 와인 양조장: 평원, 해바라기 평원, 사바나.
        tag(me.moonscenty.farmerselation.world.ModStructures.HAS_WINERY).add(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS,
                Biomes.SAVANNA);
        tag(patch("garlic")).addTag(BiomeTags.IS_FOREST);
        tag(patch("chili_pepper")).addTag(Tags.Biomes.IS_SAVANNA).addTag(BiomeTags.IS_JUNGLE);
        tag(patch("corn")).addTag(Tags.Biomes.IS_PLAINS);
        tag(patch("barley")).addTag(Tags.Biomes.IS_PLAINS);
        tag(patch("soybean")).addTag(BiomeTags.IS_RIVER).addTag(Tags.Biomes.IS_SWAMP);
        tag(patch("strawberry")).addTag(Tags.Biomes.IS_FLORAL);
        // 김치 재료: 배추는 서늘한 타이가, 무는 평원, 대파는 숲, 생강은 따뜻하고 습한 정글.
        tag(patch("napa_cabbage")).addTag(BiomeTags.IS_TAIGA);
        tag(patch("radish")).addTag(Tags.Biomes.IS_PLAINS);
        tag(patch("green_onion")).addTag(BiomeTags.IS_FOREST);
        tag(patch("ginger")).addTag(BiomeTags.IS_JUNGLE);
        // 오이는 물을 좋아하는 덩굴이라 늪.
        tag(patch("cucumber")).addTag(Tags.Biomes.IS_SWAMP);
        // 홉은 서늘한 산자락과 숲 가장자리의 덩굴이라 자작나무 숲과 타이가.
        tag(patch("hops")).addTag(Tags.Biomes.IS_BIRCH_FOREST).addTag(BiomeTags.IS_TAIGA);
        // 찻잎은 비가 잦은 정글과 벚나무 숲 비탈, 커피는 덥고 볕이 드는 정글과 사바나.
        tag(patch("tea")).addTag(BiomeTags.IS_JUNGLE).add(Biomes.CHERRY_GROVE);
        tag(patch("coffee")).addTag(BiomeTags.IS_JUNGLE).addTag(Tags.Biomes.IS_SAVANNA);
        // 고구마는 평원과 바람 부는 언덕, 가지는 강가와 초원, 땅콩은 사바나, 참깨는 평원, 블루베리는 서늘한 타이가와 자작나무 숲.
        tag(patch("sweet_potato")).addTag(Tags.Biomes.IS_PLAINS).addTag(BiomeTags.IS_HILL);
        tag(patch("eggplant")).addTag(BiomeTags.IS_RIVER).add(Biomes.MEADOW);
        tag(patch("peanut")).addTag(Tags.Biomes.IS_SAVANNA);
        tag(patch("sesame")).addTag(Tags.Biomes.IS_PLAINS);
        tag(patch("blueberry")).addTag(BiomeTags.IS_TAIGA).addTag(Tags.Biomes.IS_BIRCH_FOREST);
        // 향신료: 후추는 정글 덩굴, 겨자는 초원과 해바라기 평원의 노란 꽃, 바질은 꽃 숲과 벚나무 숲, 민트는 강가, 고수는 늪.
        tag(patch("peppercorn")).addTag(BiomeTags.IS_JUNGLE);
        tag(patch("mustard_seed")).add(Biomes.MEADOW, Biomes.SUNFLOWER_PLAINS);
        tag(patch("basil")).add(Biomes.FLOWER_FOREST, Biomes.CHERRY_GROVE);
        tag(patch("mint")).addTag(BiomeTags.IS_RIVER);
        tag(patch("cilantro")).addTag(Tags.Biomes.IS_SWAMP);
        // 채소와 콩: 추위에 강한 시금치는 타이가와 눈 덮인 평원, 애호박은 자작나무 숲, 팥은 사바나, 완두콩은 숲과 초원.
        tag(patch("spinach")).addTag(BiomeTags.IS_TAIGA).add(Biomes.SNOWY_PLAINS);
        tag(patch("zucchini")).addTag(Tags.Biomes.IS_BIRCH_FOREST);
        tag(patch("red_bean")).addTag(Tags.Biomes.IS_SAVANNA);
        tag(patch("peas")).addTag(BiomeTags.IS_FOREST).add(Biomes.MEADOW);
        // 상추는 강가와 꽃 숲, 파프리카는 사바나와 해바라기 평원, 브로콜리는 바람 부는 언덕과 벚나무 숲, 귀리는 평원,
        // 파인애플은 정글, 라즈베리는 숲과 타이가.
        tag(patch("lettuce")).addTag(BiomeTags.IS_RIVER).add(Biomes.FLOWER_FOREST);
        tag(patch("bell_pepper")).addTag(Tags.Biomes.IS_SAVANNA).add(Biomes.SUNFLOWER_PLAINS);
        tag(patch("broccoli")).addTag(BiomeTags.IS_HILL).add(Biomes.CHERRY_GROVE);
        tag(patch("oats")).addTag(Tags.Biomes.IS_PLAINS);
        tag(patch("pineapple")).addTag(BiomeTags.IS_JUNGLE);
        tag(patch("raspberry")).addTag(BiomeTags.IS_FOREST).addTag(BiomeTags.IS_TAIGA);
        // 순무는 바람 부는 언덕과 눈 덮인 평원, 콜리플라워는 초원과 꽃 숲, 아스파라거스는 강가와 사바나, 셀러리는 늪,
        // 호밀은 타이가와 눈 덮인 평원, 블랙베리는 어두운 숲과 자작나무 숲.
        tag(patch("turnip")).addTag(BiomeTags.IS_HILL).add(Biomes.SNOWY_PLAINS);
        tag(patch("cauliflower")).add(Biomes.MEADOW, Biomes.FLOWER_FOREST);
        tag(patch("asparagus")).addTag(BiomeTags.IS_RIVER).addTag(Tags.Biomes.IS_SAVANNA);
        tag(patch("celery")).add(Biomes.SWAMP, Biomes.MANGROVE_SWAMP);
        tag(patch("rye")).addTag(BiomeTags.IS_TAIGA).add(Biomes.SNOWY_PLAINS);
        tag(patch("blackberry")).add(Biomes.DARK_FOREST).addTag(Tags.Biomes.IS_BIRCH_FOREST);
        // 허브: 로즈마리는 사바나와 바람 부는 언덕, 타임은 초원과 바람 부는 언덕, 파슬리는 평원과 강가,
        // 오레가노는 숲과 해바라기 평원, 사프란은 벚나무 숲과 초원, 라벤더는 평원과 꽃 숲.
        tag(patch("rosemary")).addTag(Tags.Biomes.IS_SAVANNA).addTag(BiomeTags.IS_HILL);
        tag(patch("thyme")).add(Biomes.MEADOW).addTag(BiomeTags.IS_HILL);
        tag(patch("parsley")).add(Biomes.PLAINS).addTag(BiomeTags.IS_RIVER);
        tag(patch("oregano")).add(Biomes.FOREST, Biomes.SUNFLOWER_PLAINS);
        tag(patch("saffron")).add(Biomes.CHERRY_GROVE, Biomes.MEADOW);
        tag(patch("lavender")).add(Biomes.PLAINS, Biomes.FLOWER_FOREST);
        // 연근은 늪과 맹그로브 늪의 얕은 물속, 크랜베리는 늪과 타이가.
        tag(patch("lotus_root")).add(Biomes.SWAMP, Biomes.MANGROVE_SWAMP);
        tag(patch("cranberry")).add(Biomes.SWAMP).addTag(BiomeTags.IS_TAIGA);
        // 키위는 벚나무 숲과 바람 부는 숲, 죽순은 대나무 정글, 해바라기씨는 평원, 머스크멜론은 사바나.
        tag(patch("kiwi")).add(Biomes.CHERRY_GROVE, Biomes.WINDSWEPT_FOREST);
        tag(patch("bamboo_shoot")).add(Biomes.BAMBOO_JUNGLE);
        tag(patch("sunflower_seeds")).add(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS);
        tag(patch("muskmelon")).addTag(BiomeTags.IS_SAVANNA);
        tag(patch("date")).addTag(Tags.Biomes.IS_DESERT);
        tag(patch("dragon_fruit")).addTag(Tags.Biomes.IS_DESERT);
        tag(patch("fig")).addTag(Tags.Biomes.IS_DESERT);
        tag(patch("aloe")).addTag(Tags.Biomes.IS_DESERT).addTag(Tags.Biomes.IS_BADLANDS);

        // 야생 포도 덤불 (설계 문서 5.1): 품종마다 다른 바이옴. 서리포도는 한랭, 황금포도는 희귀(정글, 드물게).
        tag(patch("red_grape")).addTag(Tags.Biomes.IS_PLAINS);
        tag(patch("white_grape")).addTag(Tags.Biomes.IS_BIRCH_FOREST);
        tag(patch("black_grape")).addTag(Tags.Biomes.IS_SPOOKY);
        tag(patch("pink_grape")).add(Biomes.CHERRY_GROVE);
        tag(patch("muscat_grape")).add(Biomes.MEADOW);
        tag(patch("golden_grape")).addTag(BiomeTags.IS_JUNGLE);
        tag(patch("frost_grape")).addTag(Tags.Biomes.IS_SNOWY);
        tag(patch("wild_grape")).addTag(BiomeTags.IS_TAIGA);
        tag(patch("crimson_grape")).add(Biomes.CRIMSON_FOREST);
        tag(patch("soul_grape")).add(Biomes.SOUL_SAND_VALLEY);
        tag(patch("flame_pepper")).add(Biomes.NETHER_WASTES);
        // 네더 작물 2차 묶음 (설계 문서 6.3): 재밀·황금뿌리는 네더 황무지, 마그마 토마토·잿빛 감자는 현무암 삼각주.
        tag(patch("ash_wheat")).add(Biomes.NETHER_WASTES);
        tag(patch("golden_root")).add(Biomes.NETHER_WASTES);
        tag(patch("magma_tomato")).add(Biomes.BASALT_DELTAS);
        // 네더 작물 3차 묶음: 불꽃옥수수·지옥대추·지옥호박은 네더 황무지, 잿빛 버섯·용암멜론은 현무암 삼각주.
        for (String wastes : java.util.List.of("blaze_corn", "infernal_date", "infernal_pumpkin")) {
            tag(patch(wastes)).add(Biomes.NETHER_WASTES);
        }
        for (String deltas : java.util.List.of("ash_mushroom", "lava_melon")) {
            tag(patch(deltas)).add(Biomes.BASALT_DELTAS);
        }
        tag(patch("ash_potato")).add(Biomes.BASALT_DELTAS);
        // 네더 숲 작물: 진홍빛 숲과 뒤틀린 숲.
        for (String crimson : java.util.List.of("crimson_apple", "blood_onion")) {
            tag(patch(crimson)).add(Biomes.CRIMSON_FOREST);
        }
        for (String soul : java.util.List.of("soul_carrot", "soul_berry", "ghost_mushroom")) {
            tag(patch(soul)).add(Biomes.SOUL_SAND_VALLEY);
        }
        for (String warped : java.util.List.of("warped_cucumber", "warped_cabbage", "blue_flame_pepper")) {
            tag(patch(warped)).add(Biomes.WARPED_FOREST);
        }
        // 엔드 바깥 섬: 공허포도는 중부·불모지, 별빛포도는 고지 (설계 문서 5.1).
        tag(patch("void_grape")).add(Biomes.END_MIDLANDS, Biomes.END_BARRENS);
        tag(patch("starlight_grape")).add(Biomes.END_HIGHLANDS);
        // 공허감자: 바깥 섬의 고지·중부 (설계 문서 7.3).
        tag(patch("void_potato")).add(Biomes.END_HIGHLANDS, Biomes.END_MIDLANDS);
        // 엔드 작물 1차: 코러스 토마토·별빛밀은 고지, 달빛당근·엔더고추는 중부, 공허쌀은 불모지 (가장자리의 낮은 섬).
        tag(patch("chorus_tomato")).add(Biomes.END_HIGHLANDS);
        tag(patch("starlight_wheat")).add(Biomes.END_HIGHLANDS);
        tag(patch("moonlight_carrot")).add(Biomes.END_MIDLANDS);
        tag(patch("ender_pepper")).add(Biomes.END_MIDLANDS);
        tag(patch("void_rice")).add(Biomes.END_BARRENS);
        // 엔드 작물 2차: 별빛딸기·은하버섯·별꽃허브는 고지, 달빛베리는 중부, 공허베리·공허버섯은 불모지.
        tag(patch("starlight_strawberry")).add(Biomes.END_HIGHLANDS);
        tag(patch("galaxy_mushroom")).add(Biomes.END_HIGHLANDS);
        tag(patch("starflower_herb")).add(Biomes.END_HIGHLANDS, Biomes.END_MIDLANDS);
        tag(patch("moonlight_berry")).add(Biomes.END_MIDLANDS);
        tag(patch("void_berry")).add(Biomes.END_BARRENS);
        tag(patch("void_mushroom")).add(Biomes.END_BARRENS);
        // 엔드 작물 3차: 중력호박·수정연근은 중부, 별빛멜론·드래곤베리는 고지.
        tag(patch("gravity_pumpkin")).add(Biomes.END_MIDLANDS);
        tag(patch("crystal_lotus_root")).add(Biomes.END_MIDLANDS);
        tag(patch("starlight_melon")).add(Biomes.END_HIGHLANDS);
        tag(patch("dragon_berry")).add(Biomes.END_HIGHLANDS);

        // 과일나무: 설계 문서 12.1 (숲: 사과, 사바나: 오렌지·올리브).
        tag(tree("apple")).addTag(BiomeTags.IS_FOREST);
        tag(tree("orange")).addTag(Tags.Biomes.IS_SAVANNA);
        tag(tree("olive")).addTag(Tags.Biomes.IS_SAVANNA);
        // 2차 묶음: 배는 숲, 체리·복숭아는 벚나무 숲, 레몬은 (설계 표에 없어) 오렌지와 같은 사바나.
        tag(tree("pear")).addTag(BiomeTags.IS_FOREST);
        tag(tree("cherry")).add(Biomes.CHERRY_GROVE);
        tag(tree("peach")).add(Biomes.CHERRY_GROVE);
        tag(tree("lemon")).addTag(Tags.Biomes.IS_SAVANNA);
        // 라임은 정글, 자두는 자작나무 숲, 감은 꽃 숲과 초원, 석류는 사바나 고원과 나무 우거진 악지대.
        tag(tree("lime")).addTag(BiomeTags.IS_JUNGLE);
        tag(tree("plum")).addTag(Tags.Biomes.IS_BIRCH_FOREST);
        tag(tree("persimmon")).add(Biomes.FLOWER_FOREST, Biomes.MEADOW);
        tag(tree("pomegranate")).add(Biomes.SAVANNA_PLATEAU, Biomes.WOODED_BADLANDS);
        // 망고는 듬성한 정글과 대나무 정글, 아몬드는 해바라기 평원과 벚나무 숲, 호두는 어두운 숲, 밤은 숲과 바람 부는 숲.
        tag(tree("mango")).add(Biomes.SPARSE_JUNGLE, Biomes.BAMBOO_JUNGLE);
        tag(tree("almond")).add(Biomes.SUNFLOWER_PLAINS, Biomes.CHERRY_GROVE);
        tag(tree("walnut")).add(Biomes.DARK_FOREST);
        tag(tree("chestnut")).add(Biomes.FOREST, Biomes.WINDSWEPT_FOREST);
        // 바나나는 정글과 대나무 정글, 코코넛은 해변.
        tag(tree("banana")).add(Biomes.JUNGLE, Biomes.BAMBOO_JUNGLE);
        tag(tree("coconut")).add(Biomes.BEACH);
        // 매실은 벚나무 숲과 초원.
        tag(tree("green_plum")).add(Biomes.CHERRY_GROVE, Biomes.MEADOW);
        // 계피나무는 정글과 듬성한 정글, 바닐라 덩굴은 정글이면 어디나.
        tag(ModWorldgenProvider.SPAWNS_CINNAMON).add(Biomes.JUNGLE, Biomes.SPARSE_JUNGLE);
        tag(ModWorldgenProvider.SPAWNS_VANILLA).addTag(BiomeTags.IS_JUNGLE);
        // 엔드 과일나무: 공허사과나무는 엔드 중부, 별빛사과나무는 엔드 고지.
        tag(tree("void_apple")).add(Biomes.END_MIDLANDS);
        tag(tree("starlight_apple")).add(Biomes.END_HIGHLANDS);
    }

    private static TagKey<Biome> tree(String name) {
        return FruitTreeSet.ALL.stream()
                .filter(t -> t.name().equals(name))
                .findFirst().orElseThrow()
                .biomeTag();
    }

    private static TagKey<Biome> patch(String name) {
        return ModWorldgenProvider.PATCHES.stream()
                .filter(p -> p.name().equals(name))
                .findFirst().orElseThrow()
                .biomeTag();
    }
}
