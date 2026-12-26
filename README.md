# 闲鱼 ZOL 高级筛选（libxposed API 102 模块 v2.3.0）

## v2.3.0 重点修复：彻底强化「鱼小铺 / 闲鱼集市 / 商家」屏蔽
- **修复致命 Bug**：移除 `CIRCLE_NOISE_REGEX` 中误删 `闲鱼集市` 的规则。
- **深度扫描商家与鱼小铺结构化信号**：不再局限于 `content/text` 短文本，全面扫描 `userFishShopLabel`、`fishTags`、`titleTag`/`titleTags`/`prefixTag`/`labelList`/`bizTag`/`marketTag`、`clickParam.args`、`utArgs`、`detailParams`、`trackParams` 以及嵌套 JSON 字符串（如 `serviceUtParams` / `utParams`）和图标 URL，精准命中 `鱼小铺`、`闲鱼集市`、`集市`、`严选`、`超级玩家`、`yxp`、`fishshop`、`highLevelYxpSeller`、`jishi`、`L1~L10` 等标志，同时排除 `卖家信用极好` / `个人闲置` / `非商家` 等误判。
- **新增 2 个细分净化开关**：
  - `屏蔽市场价标`（精准拦截类似「市场价2644元」的疑似集市/商家卡片）
  - `仅看含个人闲置标(严格)`（白名单模式，仅保留明确带 `个人闲置`/`personal` 标记的商品）
- **修复翻页误清空池的问题**：改用 `searchId` 与显式 `pageNumber == 1` 判断新搜索，避免翻页时把上一页冲掉导致悬浮球显示 `2/10`。
- **一键抓包定位漏网之鱼**：`命中结果` 每张卡片新增 **「复制标签JSON」** 按钮，且诊断日志首条自动记录 `pro`、`sig`、`pers` 及精简字段结构。
