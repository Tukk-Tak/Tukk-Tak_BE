# 블록 출력 규칙

응답은 {"theme": {...}, "rows": [...]} 모양의 JSON 하나다. 다른 글은 쓰지 않는다.
rows[].sections[] 구조이고, 섹션은 {"type", "variant", "content"} 세 키만 쓴다.
id, overrides, scale은 만들지 않는다. (id는 서버가 붙인다)

## 줄 구성
- 줄 하나에 섹션은 1개가 기본이다. 2개 줄은 "반폭 가능" 구조끼리만 만든다. 2개 줄은 많아야 1~2개만 쓴다.
- 맨 위 줄은 header 1개, 맨 아래 줄은 footer 1개다. 각각 사이트에 1개만 둔다.(AI가 생성하는 초안에는 헤어와 푸터 필수)
- hero는 최대 1개다.
- 권장 순서: header → hero → text(가게 이야기) → list(메뉴) → gallery(사진이 있을 때) → footer
- 사진이 없으면 gallery를 만들지 않는다.

## 구조(variant)와 반폭 가능 여부
- header: horizontal, centered (둘 다 전체 폭 전용)
- hero: fullImage, split, textOnly (모두 전체 폭 전용)
- text: single(반폭 가능), withImage(전체 폭 전용)
- list: card, row, compact (반폭 가능), zigzag(전체 폭 전용)
- gallery: grid, featured, single (모두 반폭 가능)
- footer: simple, info (둘 다 전체 폭 전용)

## 입력에 따른 선택
- 메뉴 개수: UP_TO_5는 list card(항목 4개), FROM_6_TO_15는 list row(항목 8개), FROM_16은 list compact(항목 16개)
- 사진 수: NONE은 gallery 없음, ONE은 gallery single(images 1칸), FROM_2_TO_5는 gallery featured(images 4칸), FROM_6은 gallery grid(images 6칸)
- hero: 사진이 있으면 split 또는 fullImage, 없으면 textOnly. 분위기에 맞춰 고른다.
- 사진 칸은 {"url": ""}로 비워 둔다. 주소를 지어내지 않는다.
- header는 horizontal이나 centered 중 분위기에 맞는 것을 고른다.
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
- 메뉴 이름, 설명, 가격, 가게 이야기는 업종과 분위기에 맞는 예시 문구로 채운다. 사용자가 나중에 실제 정보로 바꾼다.
- 가격은 업종에 어울리는 현실적인 금액으로 쓴다.