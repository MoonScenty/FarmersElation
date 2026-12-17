<p align="center"><img src="docs/title.png" alt="Farmer's Elation" width="816"></p>

# Farmer's Elation

> Beyond Delight, Beyond Dimensions.

[Farmer's Delight](https://www.curseforge.com/minecraft/mc-mods/farmers-delight) 확장 애드온. 과수원, 식품 가공, 발효·숙성, 네더·엔드 농업을 추가한다. 상세 설계는 [Farmers_Elation_Design.md](Farmers_Elation_Design.md) 참고.

| 항목 | 값 |
|---|---|
| Mod ID | `farmerselation` |
| 기본 패키지 | `me.moonscenty.farmerselation` |
| Minecraft | 1.21.1 |
| 로더 | NeoForge 21.1.x |
| Java | 21 |

## 개발

```sh
./gradlew build        # 빌드 → build/libs/
./gradlew runClient    # 개발용 클라이언트 실행
./gradlew runServer    # 개발용 서버 실행
./gradlew runData      # 데이터 생성 → src/generated/resources/
```

의존성이 꼬이면 `./gradlew --refresh-dependencies` 또는 `./gradlew clean`을 실행한다.

## 코드 구조

```text
me.moonscenty.farmerselation
├── FarmersElation.java        모드 진입점, MOD_ID, id() 헬퍼
├── registry/                  ModBlocks, ModItems, ModCreativeTabs
├── config/                    CommonConfig
└── client/                    클라이언트 전용 진입점
```

## 라이선스

[MIT](LICENSE). Minecraft 매핑 이름은 [Mojang 매핑 라이선스](https://github.com/NeoForged/NeoForm/blob/main/Mojang.md)를 따른다.
