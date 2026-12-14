# Review triage — 592 flagged senses / 373 words

Generated from `review_flags.json`. Machine-readable version: **`review_flags_triage.csv`** (UTF-8 BOM, opens in Excel).

A flag means: the Vietnamese gloss attached to that sense could not honestly be illustrated in natural English,
so no example was written. `import_to_db.py` therefore marks the owning word `needs_review`.

## Counts by category

| Category | Senses | Words | Typical action |
|---|---|---|---|
| archaic/obsolete | 301 | 210 | Keep sense, mark as rare; or hide from the app |
| needs human judgement (other) | 135 | 107 | Read the reason, decide individually |
| duplicate / near-duplicate gloss | 62 | 60 | Drop the extra sense (merge into the one it duplicates) |
| cannot illustrate naturally | 43 | 42 | Reword gloss from the dictionary source, then regenerate examples |
| gloss is not a sense of the word | 23 | 23 | Drop the sense (bad dictionary entry) |
| rare / technical | 21 | 19 | Keep but tag as rare/technical |
| garbled or empty gloss | 6 | 6 | Fix gloss from `dictionary.db`, then regenerate |
| proper noun / name | 1 | 1 | Drop (not vocabulary) |
| **TOTAL** | **592** | **373** | |

## Product decision needed first

Before touching any of these, decide how the app treats `needs_review`:

1. **Hide them** (simplest) — app loads only `status='ready'` words. 373 words, 592 senses stay invisible.
2. **Show words, hide flagged senses** — the word appears with its good senses only. Needs per-sense filtering
   in the Android query, and `vocabulary.sqlite` must expose which senses have examples.
3. **Fix them** — 592 senses / 373 words of manual gloss review. Largest effort, best data.

Recommendation: pick **(2)** now (cheap: the data already supports it — flagged senses simply have 0 examples),
and treat (3) as a slow background cleanup.

## Per-category listing

### archaic/obsolete — 301 senses / 210 words

Words: `ID`, `accent`, `accessible`, `accomplish`, `adjust`, `adjustment`, `adverse`, `affection`, `allowance`, `amend`, `amendment`, `anticipate`, `apparel`, `assumption`, `authorize`, `bail`, `bass1`, `bat`, `bias`, `bid`, `bind`, `bounce`, `bow1`, `breach`, `buffer`, `burst`, `cabinet`, `candle`, `carriage`, `casual`, `cattle`, `cave`, `chamber`, `chase`, `cheer`, `chop`, `clip`, `cocktail`, `commander`, `commerce`, `companion`, `competence`, `compliance`, `compose`, `composition`, `compound`, `comprehensive`, `condemn`, `confine`, `confront`, `confrontation`, `confusion`, `contractor`, `contrary`, `convict`, `cope`, `copper`, `corporation`, `correspondent`, `counter`, `craft`, `crawl`, `crude`, `curious`, `deadline`, `default`, `defect`, `delegate`, `delicate`, `denounce`, `depart`, `dependence`, `depression`, `determination`, `dictator`, `dip`, `directory`, `disorder`, `disposal`, `disrupt`, `disruption`, `distract`, `distress`, `dive`, `dot`, `drift`, `drought`, `dump`, `eager`, `economist`, `effectiveness`, `embrace`, `encompass`, `ethnic`, `evolution`, `exceed`, `excellence`, `expedition`, `expertise`, `exposure`, `extension`, `fabulous`, `faction`, `fairness`, `fame`, `fare`, `fatal`, `feat`, `fleet`, `flesh`, `flourish`, `forecast`, `foreigner`, `gathering`, `gig`, `glance`, `glimpse`, `globe`, `glorious`, `grace`, `grasp`, `grave`, `grind`, `grip`, `gut`, `hazard`, `helmet`, `horn`, `hunger`, `ideology`, `implement`, `implication`, `incarceration`, `infamous`, `initiate`, `instant`, `instinct`, `institutional`, `insult`, `intact`, `intake`, `integrate`, `intimate`, `kit`, `lap`, `marine`, `mask`, `noon`, `notorious`, `occasional`, `occurrence`, `odds`, `offspring`, `operator`, `outbreak`, `passive`, `patent`, `patron`, `peculiar`, `peer`, `pill`, `preside`, `presidency`, `pride`, `probable`, `profound`, `prompt`, `propaganda`, `rape`, `rating`, `ray`, `rear`, `resign`, `retreat`, `riot`, `rotate`, `seize`, `serial`, `settlement`, `settler`, `sheer`, `simulate`, `simulation`, `skip`, `skull`, `slam`, `slogan`, `spectrum`, `spoil`, `squeeze`, `stimulus`, `swallow`, `sword`, `sympathetic`, `tackle`, `thorough`, `thumb`, `tide`, `timber`, `toll`, `trace`, `trailer`, `transformation`, `transit`, `variable`, `vicious`, `warming`, `weird`, `wipe`, `wit`

### needs human judgement (other) — 135 senses / 107 words

Full details below because each needs a decision.

- **alliance** `alliance|2` — *Quan hệ họ hàng; sự cùng chung một tính chất, sự cùng chung những đức tính.*
  - gloss mixes 'quan hệ họ hàng' (kinship) and 'shared qualities'; English 'alliance' has no family or character sense separate from alliance|0 and alliance|1, so no distinguishable sentence is possible
- **arbitrary** `arbitrary|2` — *Không bị bó buộc.*
  - 'không bị bó buộc' (unrestrained/unbound) is not a distinct modern English sense of 'arbitrary'; it is indistinguishable from arbitrary|0 'despotic' and arbitrary|1 'at one's own whim'
- **arbitrary** `arbitrary|5` — *Tuỳ ý.*
  - gloss 'tuỳ ý' is identical to arbitrary|1 'tuỳ ý, tự ý'; no separate sense or usage to illustrate
- **asset** `asset|0` — *tích sản*
  - gloss 'tích sản' (accumulated property) is the same concept as asset|3 'của cải, tài sản'; no distinct English usage to illustrate
- **assurance** `assurance|3` — *Sự trơ tráo, sự vô liêm sỉ.*
  - dated 'assurance' = impudence or effrontery; modern readers take it as confidence, so the sense cannot be shown unambiguously
- **blanket** `blanket|8` — *Phạt tung chăn (trừng phạt bằng cách cho vào chăn rồi tung lên tung xuống).*
  - historical punishment 'to blanket' someone (tossing them in a blanket); not used in modern English and would be read as 'to cover with a blanket'
- **boast** `boast|3` — *Khoe khoang, khoác lác.*
  - gloss 'khoe khoang, khoác lác' is the verb sense recorded under noun pos; there is no separate nominal sense to illustrate
- **boast** `boast|4` — *Tự kiêu, lấy làm kiêu hãnh (về cái gì).*
  - gloss 'tự kiêu, lấy làm kiêu hãnh' is the verb sense recorded under noun pos; no distinct nominal sense exists
- **bail** `bail|4` — *Vòng đỡ mui xe.*
  - dictionary-only gloss (car-hood support hoop): 'bail' is not used for hood frames in modern English, and any sentence would be indistinguishable from bow/hoop
- **barrel** `barrel|4` — *Khoang màng nhĩ (ở tai).*
  - gloss 'khoang màng nhĩ' is the tympanic cavity of the ear; English 'barrel' has no such anatomical sense
- **basement** `basement|0` — *Nền móng, móng (của một bức tường... ).*
  - gloss 'nền móng, móng' describes a foundation; English 'basement' means the lowest storey of a building, not the base of a wall
- **basket** `basket|1` — *Tay cầm của roi song; roi song; roi mây.*
  - gloss 'roi song, roi mây' is rattan/wicker material; English 'basket' never means the material itself
- **bat** `bat|1` — *Vận động viên bóng chày, vận động viên crikê ((cũng) bat sman).*
  - gloss 'vận động viên bóng chày/crikê' is 'batsman' or 'batter' in English; 'bat' is not used for the player
- **bat** `bat|10` — *Không chợp mắt được lúc nào.*
  - gloss 'không chợp mắt' (sleepless) does not match 'not bat an eyelid', which means showing no surprise
- **bat** `bat|13` — *Của battery (quân sự) khẩu đội (pháo).*
  - gloss is an abbreviation of 'battery' (an artillery unit); 'bat' is not an English word for it
- **bat** `bat|2` — *Cú đánh bất ngờ.*
  - gloss 'cú đánh bất ngờ' (a sudden blow) has no English sense under the noun 'bat'
- **bat** `bat|7` — *Bước đi, dáng đi.*
  - gloss 'bước đi, dáng đi' (way of walking) is not an English sense of 'bat'
- **boom** `boom|3` — *Xà dọc (cánh máy bay).*
  - gloss 'xà dọc (cánh máy bay)' = wing spar; in modern English aviation 'boom' is the tail boom of a helicopter, not a wing spar (the wing member is a 'spar'), so a matching sentence would be false
- **boom** `boom|7` — *Kêu vo vo, kêu vo ve (sâu bọ).*
  - gloss 'kêu vo vo, kêu vo ve (sâu bọ)' (insects buzzing) is not a modern English use of 'boom'; insects buzz or hum, and 'boom' is kept for deep loud sounds
- **buck** `buck|2` — *ghuộm đỏ (đàn ông).*
  - gloss 'ghuộm đỏ (đàn ông)' is unintelligible (apparent typo) and no English sense of 'buck' matches it, so no example can be written
- **buck** `buck|9` — *Chuyện ba hoa khoác lác.*
  - no modern English sense of 'buck' means boastful talk; the gloss appears to be a dictionary error, so no honest example exists
- **carbon** `carbon|3` — *Kim cương đen (để khoan đá).*
  - gloss 'kim cương đen' (carbonado) is never called plain 'carbon' in modern English; in drilling 'carbon' always means the element, so no distinguishing sentence exists
- **carriage** `carriage|4` — *Sườn xe (gồm khung và bánh.*
  - gloss 'sườn xe (khung và bánh)' has no modern English sense 'carriage'; the frame of a vehicle is the 'chassis' or 'undercarriage'
- **carve** `carve|3` — *Cắt (vải... ) thành (hình cái gì); trang trí (vải... ) bằng hình cắt khoét.*
  - gloss about cutting fabric into shapes / decorating fabric is not an English sense of 'carve'; fabric work is 'cut out' or 'appliqué'
- **casino** `casino|0` — *Câu lạc bộ, nhà chơi.*
  - gloss 'câu lạc bộ, nhà chơi' is the same concept as sense 1 'sòng bạc'; English 'casino' has no separate club/playhouse sense
- **caution** `caution|3` — *Người xấu như quỷ.*
  - gloss 'người xấu như quỷ' is not a meaning of English 'caution'; looks like a mistranslation
- **cave** `cave|3` — *Hố tro, máng tro, hộp tro (ở xe lửa...).*
  - English has no sense 'cave' = ashpit/ash box; the railway part is an 'ashpan'
- **cave** `cave|6` — *Tổ chức nhom người ly khai (vì một vấn đề bất đồng).*
  - no English verb 'cave' meaning to form a splinter group; the gloss describes an obscure political usage
- **cave** `cave|8` — *Chú ý! (thầy giáo đến kia...).*
  - 'Cave!' as a warning shout is Latin school slang, not usable in modern English
- **charm** `charm|2` — *Nhan sắc, sắc đẹp, duyên.*
  - gloss 'nhan sắc, sắc đẹp, duyên' cannot be separated from sense 3 'sức hấp dẫn'; 'charm' is not used to mean physical beauty in modern English
- **chop** `chop|0` — *Chap.*
  - gloss 'Chap.' is not a Vietnamese meaning; it is only the English cross-reference 'chap' (a crack or cleft, dated), so there is no teachable sense of 'chop' to illustrate
- **chop** `chop|1` — *Vật bổ ra, miếng chặt ra.*
  - 'a chop' for a generic chopped-off piece is not modern English (the noun means a cut of meat, covered by chop|4); speakers say 'a piece' or 'a chunk'
- **chop** `chop|13` — *Phay.*
  - the gloss 'phay' (milling) is not a meaning of the English noun 'chop'; no English usage matches it, so any sentence would be false
- **chop** `chop|5` — *Rơm băm nhỏ.*
  - the gloss 'rơm băm nhỏ' (chopped straw) is not a standard English sense of 'chop'; the farm term is 'chaff' or 'chopped straw', so any sentence would be misleading
- **chop** `chop|8` — *Nói đứt đoạn, nói nhát gừng.*
  - the gloss 'nói đứt đoạn, nói nhát gừng' (speak in broken, jerky phrases) has no modern English verb use of 'chop'; 'chop a sentence short' only means to end it abruptly
- **commerce** `commerce|1` — *Sự quan hệ, sự giao thiệp.*
  - dated literary 'commerce' = social dealings/intercourse; not natural in modern English (normal word is 'interaction')
- **confirmation** `confirmation|3` — *Sự làm cho nhiễm sâu thêm (một thói quen... ).*
  - psychology sense = reinforcement of a habit; 'confirmation' is not used with this meaning in modern English
- **considerable** `considerable|2` — *(thông tục) số lượng lớn, số lượng đáng kể.*
  - no noun sense of 'considerable' exists in modern English; the gloss describes 'a considerable amount', where the word stays an adjective
- **consultant** `consultant|0` — *Người hỏi ý kiến.*
  - English 'consultant' means an adviser, never the person who asks for advice (that is 'consulter'); the gloss is a dictionary error
- **controversial** `controversial|2` — *Ưa tranh cãi, thích tranh luận (người).*
  - 'controversial' describes something that causes debate, not a person who likes arguing (that is 'argumentative'); a sentence with this gloss would be wrong
- **correlation** `correlation|1` — *Thể tương liên.*
  - 'thể tương liên' is the same statistical concept as correlation|0 (sự tương quan); there is no distinct English usage to illustrate
- **crush** `crush|3` — *Đòn trí mạng; (quân sự) sự tiêu diệt.*
  - noun 'crush' has no 'decisive blow / military destruction' sense in English; only 'crushing defeat' works as an adjective phrase
- **cue** `cue|6` — *Tâm trạng.*
  - English 'cue' does not mean a mood; the gloss appears to be a dictionary error
- **cynical** `cynical|0` — *Người hoài nghi, người yếm thế.*
  - pos N is wrong for 'cynical' (a noun would be 'cynic'); no noun form of this spelling exists
- **cynical** `cynical|1` — *Người hay chỉ trích cay độc; người hay nhạo báng, người hay giễu cợt.*
  - pos N is wrong for 'cynical' (a noun would be 'cynic'); cannot make a natural noun sentence
- **dairy** `dairy|4` — *Bầy bò sữa (trong trại sản xuất sữa).*
  - 'dairy' is not used as a collective noun for a herd of cows in English; the standard form is 'dairy herd'
- **dare** `dare|0` — *Sự dám làm.*
  - noun 'dare' never means courage ('sự dám làm') in modern English; the only noun sense is 'a challenge', which is dare|1
- **defect** `defect|1` — *Sự hụt; độ hụt.*
  - 'defect' is not used for a shortfall or amount lacking ('sự hụt, độ hụt') in modern English; only the flaw sense is current
- **depression** `depression|6` — *Sự hạ (giọng).*
  - music sense ('depression' = a lowering of pitch) is not used in modern English; the normal word is 'lowering'
- **depression** `depression|7` — *(toán học) sự giảm, sự hạ thấp.*
  - gloss claims a mathematical sense of 'depression' meaning a decrease; no such term exists in English mathematics
- **devil** `devil|8` — *Lò than, lò nung.*
  - gloss 'lò than, lò nung' has no modern English sense of 'devil'; the word never means a furnace or kiln in current usage
- **dime** `dime|3` — *Một ngàn đô la.*
  - slang sense 'dime' = one thousand dollars; not used in modern standard English
- **discharge** `discharge|17` — *Huỷ bỏ (bản án).*
  - legal sense 'discharge' = to annul a conviction; modern courts 'quash' a conviction, so no idiomatic sentence is possible
- **dismissal** `dismissal|1` — *Sự cho đi.*
  - vague gloss 'sự cho đi' (a letting go) has no distinguishable modern English sense of 'dismissal'
- **disorder** `disorder|5` — *Làm khó ở, làm rối loạn (một chức năng của cơ thể).*
  - medical verb sense 'disorder' (to disturb a body function) is not used in modern English
- **disruption** `disruption|2` — *Sự đánh thủng.*
  - military sense 'disruption' = the breaching of a wall or line; modern English uses 'breach'
- **distinguish** `distinguish|2` — *Chia thành, xếp thành (loại... ).*
  - sense 'distinguish into groups' is not idiomatic in modern English; the usual verb is 'divide' or 'classify'
- **dump** `dump|0` — *Vật ngắn bè bè, người lùn bè bè.*
  - 'vật ngắn bè bè, người lùn bè bè' describes a dumpy person or thing; the noun 'dump' is not used this way in modern English, only the adjective 'dumpy'
- **dump** `dump|3` — *Bu-lông, bù-loong (đóng tàu).*
  - 'bu-lông, bù-loong (đóng tàu)' is an obscure shipbuilding term for a bolt; I cannot confirm its current form or usage, so any sentence would be invented
- **dump** `dump|4` — *Ky (chơi ky).*
  - the gloss 'ky (chơi ky)' does not identify a recognisable game, so no sentence can illustrate this sense
- **dump** `dump|5` — *Kẹo đum.*
  - the gloss 'kẹo đum' does not correspond to an identifiable modern sweet; 'dump' is not a current word for a candy in English
- **ease** `ease|7` — *Nắng nhẹ.*
  - the gloss 'nắng nhẹ' (light sunshine) does not match any sense of the verb 'ease', which means to lessen or relax; a sentence would mislead learners
- **echo** `echo|8` — *Nội động từ.*
  - the gloss 'nội động từ' is the grammar label for an intransitive verb, not a meaning of 'echo'; there is nothing to illustrate
- **editorial** `editorial|2` — *Chủ bút (báo... ).*
  - gloss 'chủ bút' (editor-in-chief) names a person/noun role, but the sense is stored as adjective; 'editorial' has no adjective meaning of that kind
- **elegant** `elegant|1` — *Cùi lách hạng nhất, chiến, cừ.*
  - dated informal sense 'elegant' = first-rate/excellent; not used with this meaning in modern English
- **elegant** `elegant|2` — *Người thanh lịch, người tao nhã.*
  - gloss describes a person ('người thanh lịch') as a noun, but 'elegant' has no noun use in English; only the adjective exists
- **emission** `emission|2` — *Sự xuất tinh.*
  - sensitive physiological/sexual sense ('sự xuất tinh'); not appropriate for learner examples
- **enforce** `enforce|1` — *Ép làm, thúc ép, ép buộc (một việc gì).*
  - dated sense 'enforce' = to compel or drive someone to do something; modern English uses 'force' for that meaning, and 'enforce' only for laws, rules and claims
- **engagement** `engagement|3` — *Công việc làm (của người thư ký, người giúp việc... ).*
  - dated sense 'engagement' = paid employment or the duties of a servant/secretary; modern English uses 'employment' or 'duties' instead
- **ethic** `ethic|2` — *Đúng quy cách (thuốc).*
  - gloss 'đúng quy cách (thuốc)' belongs to the pharmacy term 'ethical drug'; 'ethic' is never an adjective in English, so a sentence using this form would be ungrammatical
- **evoke** `evoke|1` — *Gọi ra toà trên.*
  - 'gọi ra toà trên' is a French-influenced legal calque; English says 'appeal to a higher court' and 'evoke' has no such sense in modern usage
- **extension** `extension|5` — *(từ lóng) sự làm dốc hết sức.*
  - obscure slang 'extension' = maximum effort; not used in modern English
- **fairness** `fairness|3` — *Màu vàng hoe (tóc).*
  - gloss describes the adjective 'fair' = blond (hair), not the noun 'fairness'
- **fairness** `fairness|4` — *Nước da trắng.*
  - gloss describes the adjective 'fair' = pale-skinned, not the noun 'fairness'
- **fake** `fake|1` — *Cuộn (dây cáp).*
  - obscure nautical verb 'fake' = to coil a rope; not used in modern English
- **fate** `fate|3` — *Nghiệp chướng.*
  - Buddhist 'nghiệp chướng' = karmic burden/retribution; English 'fate' carries no karma sense, so a sentence would misteach the word
- **fierce** `fierce|2` — *(từ lóng) hết sức khó chịu, hết sức ghê tởm, xấu hổ vô cùng.*
  - dated slang 'fierce' = extremely unpleasant/frightful ('something fierce'); not usable in a natural modern learner sentence
- **flesh** `flesh|10` — *Khai (đao... ); (nghĩa bóng) khai (bút... ).*
  - gloss describes the Vietnamese customs 'khai đao/khai bút' (first use of a knife or brush); English 'flesh' has no such sense
- **gay** `gay|2` — *Truỵ lạc, phóng đâng, đĩ thoâ, lẳng lơ (đàn bà).*
  - dated and offensive gloss describing a woman as 'immoral/loose' — cannot be written as acceptable learner English
- **gay** `gay|3` — *xem Lame.*
  - gloss 'xem Lame' is a dictionary cross-reference, not a meaning
- **hook** `hook|1` — *Bản lề cửa.*
  - 'hook' = door hinge is obsolescent; modern English says 'hinge', and any sentence would be read as hook|0
- **hook** `hook|2` — *Cái neo.*
  - nautical slang 'hook' = anchor; not learner-usable and cannot be told apart from hook|0
- **horn** `horn|11` — *Nhánh (sông).*
  - 'horn' = a branch of a river is a Dutch calque, not current English; English says 'branch' or 'arm'
- **horn** `horn|15` — *Cắt ngắn sừng, bẻ gãy sừng (súc vật... ).*
  - the verb for removing horns is 'dehorn'; 'horn' in this sense is not used in modern English
- **horn** `horn|2` — *Sừng (tượng trưng cho sự cắm sừng chồng).*
  - the 'cuckold's horns' image has no current English usage; any sentence would be read as the animal sense (horn|0)
- **implementation** `implementation|1` — *Sự bổ sung.*
  - gloss 'sự bổ sung' (supplement/addition) has no modern English sense of 'implementation'; the word only means putting a plan into effect
- **infant** `infant|4` — *Còn trứng nước.*
  - gloss 'còn trứng nước' (still in the shell) is a Vietnamese idiom with no corresponding English adjective use of 'infant'
- **inject** `inject|2` — *Của injection (trong đơn thuốc).*
  - gloss describes 'injection' (a noun) but the headword 'inject' is a verb; sense is an artefact of the source entry
- **inspiration** `inspiration|5` — *Linh cảm.*
  - gloss 'linh cảm' (hunch/premonition) is not a modern English sense of 'inspiration'; a hunch is 'intuition' or 'presentiment'
- **jet** `jet|3` — *Màu đen nhánh, màu đen như hạt huyền.*
  - gloss 'màu đen nhánh' overlaps jet|1 (jet black); as a noun of colour it has no separate natural usage
- **kit** `kit|0` — *Của kitten.*
  - gloss 'Của kitten' is a dictionary cross-reference to 'kitten', not a meaning of 'kit'
- **lap** `lap|14` — *Cái liềm, cái tớp.*
  - wrong gloss: 'lap' never means a sickle in English; no sentence can illustrate it
- **legendary** `legendary|0` — *Truyện cổ tích, (thuộc) truyền thuyết.*
  - wrong pos: 'legendary' is not a noun meaning a fairy tale; the intended adjective sense is missing from the gloss
- **involvement** `involvement|5` — *Sự cuộn vào, sự quấn lại.*
  - industrial gloss 'sự cuộn vào, sự quấn lại' (coiling/winding) has no English sense of 'involvement'; the noun only means participation or entanglement in an affair
- **march** `march|10` — *Giới tuyến.*
  - gloss 'giới tuyến' (boundary line) is a noun meaning entered as pos V; modern English 'march' as a verb only means to walk in step or to force someone to walk, so any sentence would teach a wrong mapping
- **medication** `medication|1` — *Sự tẩm thuốc, sự ngâm thuốc.*
  - gloss 'sự tẩm thuốc, sự ngâm thuốc' (soaking seed or grain in a chemical) has no English sense of the noun 'medication'; English uses 'treatment' or 'dressing'
- **nutrition** `nutrition|1` — *Đồ ăn bổ.*
  - 'nutrition' = nourishing food is never countable/attributive in modern English; a natural sentence would be indistinguishable from nutrition|0 (note: input pos 'A' is also wrong, it is N)
- **operational** `operational|4` — *(thuộc) toán tử.*
  - '(thuộc) toán tử' describes the noun 'operator', not the adjective 'operational'; no English sentence can use this sense
- **organic** `organic|1` — *Có cơ quan, có tổ chức.*
  - 'có cơ quan, có tổ chức' (having organs) is a dictionary gloss with no usable modern English sense; it overlaps organic|0 and organic|4
- **outbreak** `outbreak|4` — *(như) outcrop[aut'breik].*
  - geology '(như) outcrop' (rock outcrop) is a different headword; 'outbreak' has no such modern sense
- **pastor** `pastor|1` — *Người chăn súc vật, mục đồng.*
  - English 'pastor' never means a shepherd of animals; the gloss belongs to Latin 'pastor', not modern English usage
- **pastor** `pastor|2` — *Con sáo sậu.*
  - gloss 'con sao sau' refers to the bird genus Pastor (rosy starling); 'pastor' is not a common English noun for a bird
- **patience** `patience|1` — *Sự chịu đựng.*
  - gloss 'su chiu dung' (endurance) is the same concept as patience|0; no sentence can distinguish this sense from ordinary 'patience'
- **peak** `peak|6` — *Làm cho đạt tới đỉnh cao nhất.*
  - transitive 'peak' (to bring something to its highest point) is not idiomatic modern English; only the intransitive use (sense 8) is natural
- **peculiar** `peculiar|3` — *Giáo khu độc lập.*
  - 'peculiar' as a church district exempt from the bishop is an obscure historical term; no learner-natural sentence exists
- **perception** `perception|2` — *Sự thu (thuế... ).*
  - gloss 'su thu (thue)' (tax collection) is a mistranslation; the English noun is 'collection'/'levy', not 'perception'
- **physician** `physician|1` — *Người chữa.*
  - gloss 'nguoi chua' (healer) is the same concept as physician|0; no separate modern English sense exists
- **pill** `pill|5` — *Bỏ phiếu đen, bỏ phiếu chống lại (để khai trừ ai).*
  - the voting verb is 'blackball', not 'pill'; no English sense of 'pill' means to vote against a member
- **plea** `plea|3` — *Việc kiện, sự tố tụng.*
  - gloss 'viec kien, su to tung' (a lawsuit) is not the sense of 'plea'; a plea is a statement in court, not the action itself
- **probable** `probable|2` — *Sự chọn lựa hầu như chắc chắn.*
  - noun 'probable' = a likely runner or selection in betting; obscure racing jargon, cannot illustrate naturally for learners
- **progressive** `progressive|4` — *Tiến hành.*
  - adj sense glossed only as 'tiến hành' (carrying out); no distinct natural English usage separate from the 'moving forward' sense
- **projection** `projection|5` — *Sự đặt kế hoạch, sự đặt đề án.*
  - noun glossed only as 'sự đặt kế hoạch, đề án' (planning); indistinguishable from the forecast sense (projection|2), no distinct natural usage
- **punch** `punch|14` — *Vật béo lùn, vật to lùn.*
  - gloss 'vật béo lùn, vật to lùn' (a short stout thing) is not a modern English noun sense of 'punch'; the usual word is the adjective 'dumpy'
- **radical** `radical|2` — *Nguồn gốc căn bản; nguyên lý cơ bản.*
  - philosophical gloss 'nguồn gốc căn bản; nguyên lý cơ bản' has no distinct modern English use; overlaps radical|0 and radical|4 (word root), chemistry 'radical' would mean a different gloss
- **rat** `rat|7` — *Drat.*
  - gloss 'Drat.' is an interjection of annoyance, not a verb; 'rat' has no verb sense matching it (chunk pos says V)
- **reasoning** `reasoning|1` — *Sự tranh luận, sự cãi lý.*
  - gloss 'sự tranh luận, sự cãi lý' (quarrelling) is not a modern English sense of the noun 'reasoning'; indistinguishable from reasoning|0
- **recession** `recession|1` — *Sự rút đi.*
  - gloss 'sự rút đi' (a withdrawal/going back) is not a modern English sense of 'recession'; only the economic sense is current
- **recipient** `recipient|0` — *Receptive.*
  - gloss 'Receptive' is a different word, not an adjective sense of 'recipient'; no such modern usage exists
- **rifle** `rifle|0` — *Đường rânh xoắn (ở nòng súng).*
  - gloss = the spiral grooves in a gun barrel, but modern English names that 'rifling'; the noun 'rifle' never carries this sense today
- **rocket** `rocket|0` — *Cải lông.*
  - gloss 'cải lông' does not match any natural English sense of 'rocket' (it names a salad leaf, not an animal); likely mistranslation, cannot write a faithful sentence
- **seminar** `seminar|3` — *Nơi họp (của) nhóm nghiên cứu chuyên đề.*
  - 'seminar' alone never means the room in modern English; the phrase is 'seminar room'
- **sheer** `sheer|7` — *Sự cong vểnh lên (của con tàu ở phía mũi và đuôi).*
  - nautical noun 'sheer' = upward curve of a ship's deck line; specialist and not usable in a natural learner sentence
- **skeptical** `skeptical|1` — *Theo chủ nghĩa hoài nghi; có tư tưởng hoài nghi; nhằm ủng hộ tư tưởng hoài nghi; xuất phát từ tư tưởng hoài nghi.*
  - philosophical 'skeptical' (Pyrrhonian doctrine) cannot be shown naturally in a learner sentence distinct from the ordinary meaning
- **skip** `skip|1` — *Ông bầu.*
  - 'ông bầu' gloss for 'skip' is not a recognised modern English sense; no clear referent to illustrate
- **skip** `skip|8` — *Chuồn, lủi, đi mất.*
  - gloss 'chuồn, lủi' is a verb meaning but pos is N; no noun sense exists in modern English
- **sphere** `sphere|5` — *Tâng bốc lên tận mây xanh.*
  - gloss 'tâng bốc lên tận mây xanh' (to praise to the skies) is not a meaning of the verb 'sphere'
- **super** `super|1` — *Vuông, đơn vị đo diện tích (không phải đo bề dài hay đo thể tích); đồng nghĩa với superficial.*
  - gloss drops the real sense; 'super' is not used in modern English for a square unit of area (the 'superficial' note is a dictionary cross-reference, not a usage)
- **super** `super|7` — *Hàng hoá thượng hảo hạng.*
  - gloss 'hàng hoá thượng hảo hạng' invents a noun use of 'super' for premium goods that modern English does not have
- **sustainable** `sustainable|2` — *Có thể xác nhận được, có thể chứng minh được.*
  - gloss 'có thể xác nhận được, có thể chứng minh được' is not an attested modern sense of 'sustainable'; only the legal phrase 'sustainable objection' survives and would not teach this meaning
- **thereby** `thereby|1` — *Có dính dáng tới cái đó, có liên quan tới cái đó.*
  - gloss 'co dinh dang toi cai do, co lien quan toi cai do' is a dictionary sub-sense of 'by that'; no separate modern English usage distinct from sense 0
- **transparency** `transparency|4` — *Như transparence*
  - gloss 'như transparence' is a cross-reference to a variant spelling, not an English sense
- **twist** `twist|12` — *Sự thèm ăn, sự muốn ăn.*
  - gloss 'sự thèm ăn, sự muốn ăn' (appetite) is not an attested English sense of 'twist'
- **unite** `unite|3` — *Hoà hợp.*
  - gloss 'hoà hợp' (be in harmony with someone) cannot be isolated from unite|1 'đoàn kết/liên kết'; any natural sentence illustrating harmony also illustrates union, so this sense is not distinguishable
- **vice** `vice|7` — *Thay cho, thế cho.*
  - gloss 'thay cho, thế cho' as an English prepositional prefix (vice = in place of) has no standalone modern usage; only productive in fixed compounds (vice-president, vice-chancellor), which vice|4 already covers
- **weed** `weed|1` — *Thuốc lá.*
  - gloss 'Thuốc lá' (cigarettes) is dated slang for 'weed'; modern 'weed' means cannabis, so a tobacco sentence would teach the wrong meaning and a cannabis sentence is inappropriate content

### duplicate / near-duplicate gloss — 62 senses / 60 words

Words: `affection`, `allegation`, `allege`, `altogether`, `animation`, `backing`, `boast`, `bonus`, `bow1`, `breakdown`, `brick`, `certificate`, `circulation`, `clip`, `composer`, `conceive`, `conception`, `conviction`, `cope`, `corresponding`, `critique`, `dive`, `drift`, `erect`, `evolutionary`, `fiber`, `fiscal`, `fool`, `forge`, `glance`, `hazard`, `imagery`, `implement`, `inflation`, `instrumental`, `integral`, `integration`, `isolated`, `isolation`, `motive`, `notable`, `nowadays`, `odds`, `passive`, `peak`, `pride`, `resolution`, `rocket`, `simulation`, `speculate`, `spill`, `stab`, `super`, `superior`, `surge`, `swing`, `toll`, `vibrant`, `violate`, `violation`

### cannot illustrate naturally — 43 senses / 42 words

Words: `attribute`, `barrel`, `bay`, `bind`, `buck`, `cave`, `chase`, `choir`, `clip`, `closure`, `commence`, `consensus`, `considerable`, `crawl`, `crude`, `crush`, `cue`, `curious`, `deck`, `democracy`, `deploy`, `dilemma`, `dime`, `dot`, `embrace`, `erect`, `ethic`, `extension`, `fake`, `fond`, `genius`, `grip`, `hip`, `legendary`, `occupation`, `optimism`, `peak`, `pill`, `resolution`, `spine`, `surge`, `suspicion`

### gloss is not a sense of the word — 23 senses / 23 words

Words: `accountable`, `affection`, `allowance`, `altogether`, `boom`, `boost`, `crude`, `cue`, `explosive`, `fairness`, `monument`, `patent`, `pill`, `republic`, `seize`, `settler`, `speculation`, `spin`, `spoil`, `spy`, `stimulus`, `super`, `widow`

### rare / technical — 21 senses / 19 words

Words: `adaptation`, `bulk`, `chamber`, `chase`, `dip`, `dub`, `dumb`, `fleet`, `intake`, `lap`, `mate`, `reassure`, `rifle`, `skip`, `sphere`, `spill`, `stab`, `weave`, `weed`

### garbled or empty gloss — 6 senses / 6 words

Words: `execution`, `patent`, `vanish`, `variable`, `variation`, `vicious`

### proper noun / name — 1 senses / 1 words

Words: `drown`
