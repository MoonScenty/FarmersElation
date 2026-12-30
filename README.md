<p align="center"><img src="docs/title.png" alt="Farmer's Elation" width="816"></p>

# Farmer's Elation

> Beyond Delight, Beyond Dimensions.

[Farmer's Delight](https://www.curseforge.com/minecraft/mc-mods/farmers-delight) 확장 애드온입니다. 텃밭에서 시작해 과수원, 주방, 양조장을 거쳐 네더와 엔드 농장까지 키워 가실 수 있습니다. 한국어와 영어를 지원합니다.

A Farmer's Delight add-on for NeoForge 1.21.1: new crops, orchards, food processing, brewing, and Nether/End farming. English and Korean are included.

## 들어 있는 것

- **농사:** 오버월드 작물 52종과 사막 작물 4종, 과일나무와 견과류 나무 18종, 포도 12종, 네더와 엔드 농산물 각 20종
- **요리:** 먹고 마실 것 350여 종. 한국, 일본, 중국, 서양 요리와 빵, 디저트, 음료가 있습니다
- **가공 장비:** 화덕, 찜기, 튀김솥, 절구, 맷돌, 반죽대, 석쇠, 압착기, 건조대, 훈연실, 회전식 구이대, 발효 항아리, 제면기, 버터 제조기, 치즈 제조대 등
- **양조:** 맥주, 과일주, 막걸리, 청주, 와인. 와인은 숙성통 나무와 묵힌 날에 따라 효과가 달라집니다
- **농사 도구:** 낫, 스프링클러, 관개 수로, 비료 살포기, 온실 유리, 허수아비, 화분, 씨앗·비료 주머니
- **탐험:** 구조물 11종, 탐험 지도, 요리사와 와인 양조사 주민, 발전과제
- **요리책:** 모든 아이템의 얻는 곳, 만드는 법, 쓰임새를 담은 게임 안 안내서

장비에는 메뉴 화면이 없습니다. 재료를 들고 우클릭해 넣고 빈손으로 꺼내시면 되며, 담긴 것이 장비 위에 그대로 보입니다. 장비 대부분은 호퍼로 자동화하실 수 있습니다.

## 설치

| 항목 | 버전 |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.268 이상 |
| Farmer's Delight (필수) | 1.3.4 이상 |
| JEI (선택) | 19.0 이상, 레시피 보기 |
| Jade (선택) | 15.0 이상, 장비 상태와 성장 조건 보기 |

NeoForge를 설치하신 뒤 Farmer's Delight와 이 모드의 jar를 `mods` 폴더에 넣어 주세요. 멀티플레이에서는 서버와 모든 접속자에게 모드가 설치되어 있어야 합니다.

## 처음 시작하기

1. 바이옴을 돌며 야생 작물을 캐 씨앗을 얻으세요. 수확물을 제작대에 놓아도 씨앗이 됩니다.
2. 밭에 심어 거두고, 제작대에서 절구나 맷돌 같은 첫 장비를 만들어 보세요.
3. 책과 씨앗으로 요리책(MoonScenty's Cookbook)을 만들어 보세요. 작물과 나무가 어디서 나는지, 무엇으로 만들고 어디에 쓰는지 모두 실려 있습니다. 보관함이나 JEI에서 아이템을 가리키고 B 키를 꾹 누르면 그 쪽이 바로 펴집니다.
4. 네더와 엔드 작물은 고향 차원이나 온실 유리 아래에서만 자랍니다.

## 설정

| 파일 | 항목 |
|---|---|
| `config/farmerselation-common.toml` | 야생 작물 생성 여부와 빈도, 차원 경작지가 밟혀 되돌아가는지, 스트라이더·호글린 추가 드롭 |
| `<월드>/serverconfig/farmerselation-server.toml` | 차원 작물에 온실 유리가 필요한지 |

발효, 와인 숙성, 치즈 만들기, 건조 같은 가공 시간은 모두 레시피의 `processing_time`(화덕은 `cookingtime`)으로 정해져 있어, 데이터팩이나 KubeJS로 바꾸실 수 있습니다.

바뀐 점은 [CHANGELOG.md](CHANGELOG.md)에, 자세한 설계는 [Farmers_Elation_Design.md](Farmers_Elation_Design.md)에 있습니다.

## 개발

Java 21이 필요합니다. Mod ID는 `farmerselation`입니다.

```sh
./gradlew build        # 빌드 → build/libs/
./gradlew runClient    # 개발용 클라이언트 실행
./gradlew runServer    # 개발용 서버 실행
./gradlew runData      # 데이터 생성 → src/generated/resources/
./gradlew runGameTestServer                        # 게임 테스트
./gradlew runGameTestServer -PwithoutOptionalMods  # JEI·Jade 없이 게임 테스트
```

의존성이 꼬이면 `./gradlew --refresh-dependencies` 또는 `./gradlew clean`을 실행해 주세요.

## 코드 구조

```text
me.moonscenty.farmerselation
├── FarmersElation.java   모드 진입점, MOD_ID, id() 헬퍼
├── registry/             블록, 아이템, 레시피 종류, 주민 등 등록
├── block/, item/         블록과 블록 엔티티, 아이템
├── recipe/, loot/        가공 레시피, 전리품 조건과 수정
├── world/                야생 작물, 구조물, 주민 거래
├── advancement/          발전과제 조건
├── guide/                요리책의 항목, 얻는 곳, 제작법
├── compat/               JEI, Jade 연동
├── config/               공통·서버 설정
├── client/               장비 위 아이템 그리기, 화면 효과
├── datagen/              데이터 생성
└── gametest/             게임 테스트 (배포 jar에는 들어가지 않습니다)
```

## 라이선스

[MIT 라이선스](LICENSE)를 따릅니다.
