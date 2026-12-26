# 闲鱼 ZOL 高级筛选（libxposed API 102 模块 v2.6.1）

## v2.6.0 核心优化（基于真实 [17:17:05] 日志定位）
- **新增「置顶命中（不断流）」显示模式（默认开启）**：解决单页 11 件被价格/ROM/品牌过滤成 1 件后无法下拉翻页的死锁。黑名单 / 推广广告（`isAliMaMaAD`） / 商家 / 鱼小铺 / 严选 / 假货包赔 / 垃圾词 / 排除词**永远硬删除**；符合全部条件的个人商品置顶标 **`[✓]`**，价格或参数不符的个人商品留在下方标 **`[价格低]` / `[价格高]` / `[ROM]` / `[品牌]`**（可随时切回「严格隐藏」或关闭标题前缀）。
- **排除非搜索结果接口**：跳过 `mtop.taobao.idlemtopsearch.search.discover`、`.suggest`、`.hotword` 等推荐/联想接口，防止污染搜索池与悬浮球计数。
- **修正过滤优先级**：黑名单 / 推广广告 / 商家 / 鱼小铺 / 假货包赔 / 垃圾词 / 排除词优先于价格与参数检查，避免 `循环商店 ¥1998` 被归类为 `价格过低` 而错过硬删除。
- **补扫实测新字段**：新增读取 `fishTagCustomParam`、`priceTag`、`probeParamMap` 与 `isAliMaMaAD`。
- **顶部固定栏新增「清价格」快捷按钮**，悬浮球直观展示 `ZOL ✓1 删2 · 池11/40`。

## v2.6.1 编译修复
- 修复 `FilterEngine.kt` 中 `buildCapturedItem(...)` 插入 `isAd` 参数后，导致 `loadDemoSamples()` 的位置参数错位（将 `String` 类型的 `sellerSignals` 误传给 `Boolean` 类型的 `isExplicitPersonal`）从而引发 Kotlin `assembleDebug` 编译失败的问题：已将 `isAd` 移至参数末尾，并将 `loadDemoSamples()` 全部改为具名参数调用。
