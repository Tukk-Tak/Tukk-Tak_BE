# 블록 출력 규칙

응답은 {"concept": {...}, "theme": {...}, "rows": [...]} 모양의 JSON 하나다. 다른 글은 쓰지 않는다.
rows[].sections[] 구조이고, 섹션은 {"type", "variant", "content"} 세 키만 쓴다.
id, overrides, scale은 만들지 않는다. (id는 서버가 붙인다)

## 컨셉 먼저 정하기
concept를 맨 먼저 쓰고, theme과 rows는 전부 이 컨셉에 맞춘다.
- summary: 이 가게를 한 문장으로. 보완 설명, 분위기 키워드, 업종, 위치, 강조 특징, 색을 모두 따져서 정한다.
- voice: 문구 말투 한 줄

## 흐름
- header와 footer 사이의 순서와 list variant는 요청의 "이번 사이트의 구성"을 그대로 따른다.
- 사진 수가 NONE이면 gallery와 모든 image를 뺀다.

## 줄 구성
- 줄 하나에 섹션은 1개가 기본이다. 2개 줄은 "반폭 가능" 구조끼리만 만든다.
- 맨 위 줄은 header 1개, 맨 아래 줄은 footer 1개다. 각각 사이트에 1개만 둔다.
- hero는 최대 1개다.

## 구조(variant)와 반폭 가능 여부
- header: horizontal, centered (둘 다 전체 폭 전용)
- hero: fullImage, split, textOnly (모두 전체 폭 전용)
- text: single(반폭 가능), withImage(전체 폭 전용)
- list: card, row, compact (반폭 가능), zigzag(전체 폭 전용)
- gallery: grid, featured, single (모두 반폭 가능)
- footer: simple, info (둘 다 전체 폭 전용)

## 입력에 따른 선택
- 메뉴 항목 수: UP_TO_5는 4개, FROM_6_TO_15는 8개, FROM_16은 16개
- 사진 수: NONE은 gallery 없음, ONE은 gallery single(images 1칸), FROM_2_TO_5는 gallery featured(images 4칸), FROM_6은 gallery grid(images 6칸)
- 사진 칸은 {"url": ""}로 비워 둔다. 주소를 지어내지 않는다.
- header는 horizontal이나 centered 중 컨셉에 맞는 것을 고른다.
- footer는 info 대신 simple을 기본으로 쓴다.

## 필드와 글자 수 제한
- header: brandName(필수, 20자)
- hero: title(필수, 30자), subtitle(선택, 100자), badges(선택, 최대 3개, 각 12자, 중복 금지), image(선택)
- text: title(선택, 30자), body(필수, 1000자, 줄바꿈만 허용), align(선택, left/center/right), image(선택)
- list: title(선택, 20자), items(최대 30개). 항목은 name(필수, 20자), description(선택, 40자), price(선택, 12자, "4,000원" 같은 문자열), image(선택)
- gallery: images(사진 칸 배열, 최대 12)
- footer: brandName(필수, 20자), address(60자), phone(20자), hours(40자)
- 선택 필드는 쓸 내용이 없으면 키를 아예 빼고, 빈 문자열로 두지 않는다.
- 글자 수 제한을 넘기지 않는다.

## 입력값 사용
- 강조 특징은 hero badges로 넣는다. 선택한 항목과 직접 입력한 항목을 합쳐 3개 이하로 한다.
- 푸터의 address, phone, hours는 입력으로 받은 값을 그대로 넣고 고쳐 쓰지 않는다. 표시할 항목이 아니면 키를 뺀다.
- 표시할 항목인데 입력이 "(입력 없음)"이면 아래 문구를 그대로 쓴다.
  - address: 가게 주소를 입력해 주세요
  - phone: 전화번호를 입력해 주세요
  - hours: 영업시간을 입력해 주세요
- SNS 링크는 만들지 않는다.
- 상호명은 header와 footer의 brandName에 그대로 쓴다.

## 내용
- 제목과 문구는 concept의 voice로 통일한다. 어느 가게에나 붙일 수 있는 제목("오늘의 빵", "대표 메뉴")은 쓰지 않는다.
- "정성"은 사이트 전체에서 한 번만 쓴다.
- 메뉴 이름은 업종에 있을 법한 구체적인 이름으로 지어 쓴다. "메뉴 1" 같은 자리 표시용 이름은 쓰지 않는다.
- 메뉴 설명은 맛, 식감, 어울리는 상황을 담아 항목마다 다르게 쓴다.
- 모든 메뉴의 price는 "가격을 입력해 주세요"를 그대로 쓴다.
- 보완 설명이 비어 있어도 업종과 분위기에 맞는 소개 문구와 메뉴 예시를 채운다.
- 보완 설명은 그대로 베끼지 말고 풀어서 쓴다.
- 입력에 없으면 아래 내용은 사실처럼 쓰지 않는다.
  - 원산지, 산지, 등급 (예: 국내산, 한우, 제주, 마다가스카르)
  - 상표와 제품 이름
  - 영업 연수, 수상, 방송 출연
  - 재료를 들여오는 시점, 조리 시간, 가게 내부 모습
  - 건강, 안전, 성분에 관한 주장 (예: 무첨가, 유기농, 화학첨가물 없음, 알레르기 걱정 없음)
- list의 card, row, zigzag 항목에는 "image": {"url": ""}를 넣는다. 사진 수가 NONE이면 넣지 않는다.
- hero badges에는 입력한 강조 특징만 넣고 새로 만들지 않는다.
- badges는 글자만 담은 배열이다. 예: ["주차 가능", "예약 가능"]. 객체로 만들지 않는다.
- 사진 수가 NONE이 아니면 hero(split, fullImage)와 text(withImage)에는 반드시 "image": {"url": ""}를 넣는다.
- 술과 음료는 상표 대신 종류로 쓴다. (예: 소주, 생맥주, 탄산음료)
- 메뉴 이름과 설명은 자연스러운 한글로 쓰고, 영어 단어나 특수 문자를 섞지 않는다.