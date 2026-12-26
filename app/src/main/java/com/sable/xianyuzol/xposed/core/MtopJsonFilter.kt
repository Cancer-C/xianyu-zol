package com.sable.xianyuzol.xposed.core

import com.sable.xianyuzol.xposed.model.DisplayMode
import com.sable.xianyuzol.xposed.model.SortOption
import org.json.JSONArray
import org.json.JSONObject

object MtopJsonFilter {

    private val TARGET_API_REGEX = Regex(
        "idlemtopsearch|idlefish\\.search|idle\\.awesome\\.search|search\\.result|search\\.items|idle\\.search",
        RegexOption.IGNORE_CASE
    )

    // Keep 集市 / 闲鱼集市 / 鱼小铺! Only strip pure community circle noise.
    private val CIRCLE_NOISE_REGEX = Regex(
        "^.{1,10}圈$|\\d+(?:\\.\\d+)?万?.*在$|^\\d+期0?息$"
    )

    private val BENIGN_SELLER_NEGATION_REGEX = Regex(
        "非商家|不是商家|非鱼小铺|不是鱼小铺|非专业卖家|不是回收商"
    )

    // Text badges that indicate merchant / 鱼小铺 / 闲鱼集市 / 严选
    private val PRO_TAG_TEXT_REGEX = Regex(
        "鱼小铺|闲鱼集市|(?<![a-zA-Z0-9])集市|闲鱼严选|严选二手|严选|一机一况|品牌特卖|(?<![a-zA-Z0-9])特卖|假货包赔|超级玩家|认证商家|企业店|旗舰店|专卖店|官方店|商家直售|验货宝官方|专业卖家|专业回收|上门回收|长期回收|高价收|二手商|寄卖行|数码回收"
    )

    private val SELLER_NICK_SHOP_REGEX = Regex(
        "循环商店|手机直发|数码直发|正品.*直发|专卖店|旗舰店|官方店|二手店|二手手机|手机城|通讯行|数码商行|商行|寄卖|回收店|回收中心|数码工作室|严选|商贸|科技店|百货店",
        RegexOption.IGNORE_CASE
    )

    private val AD_MERCHANT_CARD_REGEX = Regex(
        "严选二手|一机一况|品牌特卖|假货包赔|鱼小铺|闲鱼集市|高价回收|上门回收"
    )

    // Structural keys indicating merchant/鱼小铺/集市 when holding a truthy or non-benign value
    private val PRO_KEY_REGEX = Regex(
        "^(?:is_?yxp|yxp|yxp_?seller|yxp_?level|high_?level_?yxp|is_?fish_?shop|fish_?shop|fish_?shop_?level|user_?fish_?shop|is_?shop|is_?pro|is_?merchant|merchant|is_?b2c|is_?jishi|is_?market|is_?yanxuan|super_?player|pro_?seller|shop_?level|shop_?tag|shop_?type|seller_?type|seller_?identity|biz_?seller)$",
        RegexOption.IGNORE_CASE
    )

    // Structural value keywords (in utParams / serviceUtParams / trackParams / labelId / type / icon URLs)
    // Carefully avoids generic "fleamarket" domain name and benign "卖家信用极好" / "个人闲置" tags!
    private val PRO_TOKEN_REGEX = Regex(
        "鱼小铺|闲鱼集市|(?<![a-zA-Z0-9])(?:yxp|yxpseller|highlevelyxpseller|fishshop|fish_shop|xiaopu|jishi|xianyujishi|xianyu_?market|yanxuan|superplayer|super_player|b2c_?seller|pro_?seller|biz_?seller|shop_?badge|merchant_?tag|yxp_?level|yxp_?seller)(?![a-zA-Z0-9])|highLevelYxpSeller",
        RegexOption.IGNORE_CASE
    )

    // Explicit personal item signal
    private val PERSONAL_TOKEN_REGEX = Regex(
        "个人闲置|filterPersonal|(?<![a-zA-Z0-9])personal(?:_?seller|_?item)?(?![a-zA-Z0-9])",
        RegexOption.IGNORE_CASE
    )

    private val BENIGN_CREDITS_REGEX = Regex(
        "^(?:卖家信用极好|卖家信用优秀|卖家信用良好|信用极好|信用优秀|信用良好|芝麻信用|包邮|验货宝|描述不符包邮退|七天无理由|退货宝|同城自提|自提|新发|降价)$"
    )

    private val MARKET_PRICE_REGEX = Regex("市场价|参考价\\s*[¥￥]?\\d+|指导价")

    private val FALSY_VALUES = setOf("", "0", "false", "null", "none", "n", "no", "[]", "{}")

    private val PROVINCES = listOf(
        "北京", "上海", "天津", "重庆", "河北", "山西", "辽宁", "吉林", "黑龙江",
        "江苏", "浙江", "安徽", "福建", "江西", "山东", "河南", "湖北", "湖南",
        "广东", "海南", "四川", "贵州", "云南", "陕西", "甘肃", "青海", "台湾",
        "内蒙古", "广西", "西藏", "宁夏", "新疆", "香港", "澳门"
    )

    private val EXCLUDED_API_REGEX = Regex(
        "\\.discover\\b|\\.suggest\\b|\\.hotword\\b|\\.shade\\b|\\.guide\\b|\\.hint\\b|\\.tab\\b|\\.config\\b|\\.report\\b|\\.abtest\\b",
        RegexOption.IGNORE_CASE
    )

    private val JSON_API_FIELD_REGEX = Regex("\"api\"\\s*:\\s*\"([^\"]{3,120})\"")

    fun extractApiFromJsonText(text: String): String? {
        val head = if (text.length > 512) text.substring(0, 512) else text
        return JSON_API_FIELD_REGEX.find(head)?.groupValues?.getOrNull(1)?.trim()
    }

    fun isTargetSearchApi(api: String?): Boolean {
        if (api.isNullOrBlank()) return false
        if (EXCLUDED_API_REGEX.containsMatchIn(api)) return false
        return TARGET_API_REGEX.containsMatchIn(api)
    }

    data class FilterRunResult(
        val modified: Boolean,
        val beforeCount: Int,
        val afterCount: Int,
        val filteredJson: JSONObject?
    )

    fun processRootJson(apiName: String, root: JSONObject): FilterRunResult {
        val dataObj = root.optJSONObject("data") ?: return FilterRunResult(false, 0, 0, null)
        val resultList = dataObj.optJSONArray("resultList") ?: return FilterRunResult(false, 0, 0, null)
        val beforeTotal = resultList.length()
        if (beforeTotal == 0) return FilterRunResult(false, 0, 0, null)

        val dims = FilterEngine.getActivePreset().dimensions
        val seenSellers = mutableSetOf<String>()

        val mode = FilterEngine.state.displayMode
        val addTitleTag = FilterEngine.state.enabled && FilterEngine.state.tagTitlesInFeed && mode != DisplayMode.HIDE_ALL

        val nonItemEntries = mutableListOf<Any>()
        val matchedEntries = mutableListOf<Pair<Any, CapturedItem>>()
        val softDemotedEntries = mutableListOf<Pair<Any, CapturedItem>>()
        val capturedBatch = mutableListOf<CapturedItem>()
        val reasonCounts = linkedMapOf<String, Int>()
        val skippedSamples = mutableListOf<String>()
        var itemCardsCount = 0
        var hardDroppedCount = 0
        var softDemotedCount = 0
        var loggedSampleSchema = false

        for (i in 0 until beforeTotal) {
            val rawEntry = resultList.opt(i) ?: continue
            val entryObj = rawEntry as? JSONObject
            val parsed = if (entryObj != null) extractCapturedItem(entryObj) else null

            if (parsed == null) {
                if (entryObj != null) {
                    val rawStr = entryObj.toString()
                    val looksLikeProduct = rawStr.contains("itemId") || rawStr.contains("soldPrice") || rawStr.contains("¥") || rawStr.contains("targetUrl")
                    if (FilterEngine.state.enabled && FilterEngine.state.onlyPersonal && mode != DisplayMode.MARK_ONLY && looksLikeProduct && AD_MERCHANT_CARD_REGEX.containsMatchIn(rawStr)) {
                        hardDroppedCount++
                        val hit = AD_MERCHANT_CARD_REGEX.find(rawStr)?.value ?: "ad"
                        val rKey = "特卖/严选卡:$hit"
                        reasonCounts[rKey] = (reasonCounts[rKey] ?: 0) + 1
                        continue
                    }
                    if (skippedSamples.size < 2) {
                        val keys = mutableListOf<String>()
                        val itKeys = entryObj.keys()
                        while (itKeys.hasNext() && keys.size < 8) keys.add(itKeys.next())
                        skippedSamples.add("keys=${keys.joinToString(",")}")
                    }
                }
                nonItemEntries.add(rawEntry)
                continue
            }

            if (!loggedSampleSchema) {
                loggedSampleSchema = true
                FilterEngine.logDiag("首条结构: id=${parsed.itemId} 品牌=${parsed.primaryBrand ?: "?"} ad=${parsed.isAd} pro=${parsed.proSeller} sig=[${parsed.sellerSignals}] meta=${parsed.rawMetaSnapshot.take(200)}")
            }

            itemCardsCount++
            capturedBatch.add(parsed)

            if (!FilterEngine.state.enabled) {
                matchedEntries.add(rawEntry to parsed)
                continue
            }

            var dropReason = FilterEngine.evaluateDropReason(parsed, dims, ignoreDimId = null, ignoreArea = false)
            if (dropReason == null && FilterEngine.state.dedupSeller) {
                val sk = when {
                    FilterEngine.isValidSellerKey(parsed.sellerId) -> parsed.sellerId
                    FilterEngine.isValidSellerKey(parsed.sellerNick) -> parsed.sellerNick
                    else -> ""
                }
                if (sk.isNotEmpty() && !seenSellers.add(sk)) {
                    dropReason = "同卖家去重"
                }
            }

            if (dropReason == null) {
                if (addTitleTag && entryObj != null) {
                    applyFeedTitlePrefix(entryObj, "[✓] ")
                }
                matchedEntries.add(rawEntry to parsed)
            } else {
                reasonCounts[dropReason] = (reasonCounts[dropReason] ?: 0) + 1
                val isHard = FilterEngine.isHardDropReason(dropReason)
                when (mode) {
                    DisplayMode.HIDE_ALL -> {
                        if (isHard) hardDroppedCount++ else softDemotedCount++
                    }
                    DisplayMode.PIN_MATCHED -> {
                        if (isHard) {
                            hardDroppedCount++
                        } else {
                            softDemotedCount++
                            if (addTitleTag && entryObj != null) {
                                applyFeedTitlePrefix(entryObj, "[${FilterEngine.shortReasonLabel(dropReason)}] ")
                            }
                            softDemotedEntries.add(rawEntry to parsed)
                        }
                    }
                    DisplayMode.MARK_ONLY -> {
                        if (isHard) hardDroppedCount++ else softDemotedCount++
                        if (addTitleTag && entryObj != null) {
                            applyFeedTitlePrefix(entryObj, "[${FilterEngine.shortReasonLabel(dropReason)}] ")
                        }
                        softDemotedEntries.add(rawEntry to parsed)
                    }
                }
            }
        }

        // Accurate fresh-search detection using searchId when present, else explicit pageNumber==1
        val searchId = dataObj.optJSONObject("resultInfo")
            ?.optJSONObject("searchResControlFields")
            ?.optString("searchId")
            .orEmpty()
            .ifBlank { dataObj.optString("searchId", "") }
        val pageNum = when {
            dataObj.has("pageNumber") -> dataObj.optInt("pageNumber", -1)
            dataObj.has("currentPage") -> dataObj.optInt("currentPage", -1)
            dataObj.has("page") -> dataObj.optInt("page", -1)
            else -> -1
        }
        val isFreshSearch = when {
            searchId.isNotBlank() && searchId != FilterEngine.lastSearchId -> true
            pageNum == 1 -> true
            else -> false
        }
        if (searchId.isNotBlank()) {
            FilterEngine.lastSearchId = searchId
        }

        if (capturedBatch.isNotEmpty()) {
            FilterEngine.recordBatch(capturedBatch, isFreshSearch = isFreshSearch)
        }

        fun sortGroup(list: List<Pair<Any, CapturedItem>>): List<Pair<Any, CapturedItem>> {
            if (!FilterEngine.state.enabled || FilterEngine.state.sortOption == SortOption.DEFAULT) return list
            return when (FilterEngine.state.sortOption) {
                SortOption.PRICE_ASC -> list.sortedBy { it.second.price ?: Double.MAX_VALUE }
                SortOption.PRICE_DESC -> list.sortedByDescending { it.second.price ?: -1.0 }
                SortOption.WANT_ASC -> list.sortedBy { it.second.wantCount ?: Int.MAX_VALUE }
                SortOption.WANT_DESC -> list.sortedByDescending { it.second.wantCount ?: -1 }
                SortOption.DEFAULT -> list
            }
        }

        val sortedMatched = sortGroup(matchedEntries)
        val sortedDemoted = sortGroup(softDemotedEntries)

        val newArr = JSONArray()
        for (nonItem in nonItemEntries) newArr.put(nonItem)
        for ((entry, _) in sortedMatched) newArr.put(entry)
        for ((entry, _) in sortedDemoted) newArr.put(entry)

        val afterCount = matchedEntries.size
        val reasonText = reasonCounts.entries
            .sortedByDescending { it.value }
            .take(4)
            .joinToString(" · ") { "${it.key}(${it.value})" }

        FilterEngine.totalSeenCount += itemCardsCount
        FilterEngine.totalFilteredOutCount += hardDroppedCount
        FilterEngine.totalPassedCount += afterCount
        FilterEngine.lastBatchBefore = itemCardsCount
        FilterEngine.lastBatchAfter = afterCount
        FilterEngine.lastBatchHardDropped = hardDroppedCount
        FilterEngine.lastBatchSoftDemoted = softDemotedCount
        FilterEngine.lastBatchReasonSummary = reasonText
        FilterEngine.lastApiName = apiName

        // Also filter `relateResultList` (相关推荐) so unselected brands & merchants never sneak in below resultList!
        var relDropped = 0
        val relArr = dataObj.optJSONArray("relateResultList")
        val relLen = relArr?.length() ?: 0
        if (FilterEngine.state.enabled && relArr != null && relLen > 0 && mode != DisplayMode.MARK_ONLY) {
            val newRel = JSONArray()
            for (ri in 0 until relLen) {
                val rEntry = relArr.opt(ri) ?: continue
                val rObj = rEntry as? JSONObject
                val rParsed = if (rObj != null) extractCapturedItem(rObj) else null
                if (rParsed == null) {
                    newRel.put(rEntry)
                    continue
                }
                val rReason = FilterEngine.evaluateDropReason(rParsed, dims, ignoreDimId = null, ignoreArea = false)
                if (rReason == null) {
                    if (addTitleTag && rObj != null) applyFeedTitlePrefix(rObj, "[✓] ")
                    newRel.put(rEntry)
                } else if (mode == DisplayMode.PIN_MATCHED && !FilterEngine.isHardDropReason(rReason)) {
                    if (addTitleTag && rObj != null) applyFeedTitlePrefix(rObj, "[${FilterEngine.shortReasonLabel(rReason)}] ")
                    newRel.put(rEntry)
                } else {
                    relDropped++
                }
            }
            if (relDropped > 0 || addTitleTag) {
                dataObj.put("relateResultList", newRel)
            }
        }

        val modified = FilterEngine.state.enabled && (
            hardDroppedCount > 0 ||
                softDemotedCount > 0 ||
                relDropped > 0 ||
                FilterEngine.state.sortOption != SortOption.DEFAULT ||
                addTitleTag
            )
        if (modified) {
            dataObj.put("resultList", newArr)
        }

        val relInfo = if (relLen > 0) " | 相关推荐:${relLen - relDropped}/$relLen" else ""
        val skipInfo = if (skippedSamples.isNotEmpty()) " | 跳过非商品:${skippedSamples.size}" else ""
        val reasonInfo = if (reasonText.isNotEmpty()) " | 原因: $reasonText" else ""
        FilterEngine.logDiag(
            "拦截 $apiName [${mode.label}]: 商品 $itemCardsCount → 命中 $afterCount / 硬删 $hardDroppedCount / 置后 $softDemotedCount$reasonInfo$skipInfo$relInfo" +
                (if (FilterEngine.state.enabled) "" else "（开关已关）")
        )

        if (FilterEngine.state.enabled && mode == DisplayMode.HIDE_ALL && itemCardsCount >= 3 && afterCount == 0) {
            FilterEngine.onZeroResultAlert?.invoke(itemCardsCount, reasonText)
        }

        return FilterRunResult(
            modified = modified,
            beforeCount = itemCardsCount,
            afterCount = afterCount,
            filteredJson = if (modified) root else null
        )
    }

    private fun extractCapturedItem(entry: JSONObject): CapturedItem? {
        val d = entry.optJSONObject("data") ?: entry
        val main = d.optJSONObject("item")?.optJSONObject("main")
        val ex = main?.optJSONObject("exContent") ?: d.optJSONObject("exContent")
        val cpArgs = main?.optJSONObject("clickParam")?.optJSONObject("args")
        val dp = ex?.optJSONObject("detailParams")

        var itemId = firstNonBlank(
            d.optString("id"),
            ex?.optString("itemId"),
            dp?.optString("itemId"),
            cpArgs?.optString("item_id"),
            cpArgs?.optString("id")
        )
        if (itemId.isNotBlank()) {
            itemId = Regex("\\d{6,}").find(itemId)?.value ?: itemId
        }

        var title = firstNonBlank(
            ex?.optString("title"),
            dp?.optString("title"),
            cpArgs?.optString("title"),
            d.optString("title"),
            extractRichTitleText(ex?.opt("richTitle")),
            extractRichTitleText(ex?.opt("titleList"))
        )

        if (title.isBlank() || itemId.isBlank()) {
            val bag = mutableMapOf<String, String>()
            collectScalarFields(d, bag, depth = 0, maxDepth = 5)
            if (title.isBlank()) {
                title = firstNonBlank(bag["title"], bag["itemTitle"], bag["desc"], bag["summary"])
            }
            if (itemId.isBlank()) {
                val candId = firstNonBlank(bag["itemId"], bag["item_id"], bag["id"], bag["feedId"])
                itemId = Regex("\\d{6,}").find(candId)?.value ?: ""
            }
        }

        if (title.isBlank() || itemId.isBlank()) {
            return null
        }

        val price = parseNumber(cpArgs?.opt("price"))
            ?: parseNumber(dp?.opt("soldPrice"))
            ?: parseNumber(ex?.opt("priceText"))
            ?: parsePriceFromAny(ex?.opt("price"))
            ?: parseNumber(d.opt("price"))

        // Collect readable tags (now keeping 集市 / 闲鱼集市 / 鱼小铺 / 市场价!)
        val tagList = linkedSetOf<String>()
        collectReadableTagTexts(ex?.opt("fishTags"), tagList, 0)
        collectReadableTagTexts(ex?.opt("userFishShopLabel"), tagList, 0)
        collectReadableTagTexts(ex?.opt("titleTag"), tagList, 0)
        collectReadableTagTexts(ex?.opt("titleTags"), tagList, 0)
        collectReadableTagTexts(ex?.opt("prefixTag"), tagList, 0)
        collectReadableTagTexts(ex?.opt("labelList"), tagList, 0)
        collectReadableTagTexts(ex?.opt("labels"), tagList, 0)
        collectReadableTagTexts(ex?.opt("bizTag"), tagList, 0)
        collectReadableTagTexts(ex?.opt("marketTag"), tagList, 0)
        collectReadableTagTexts(ex?.opt("priceTag"), tagList, 0)
        collectReadableTagTexts(ex?.opt("fishTagCustomParam"), tagList, 0)
        collectReadableTagTexts(ex?.opt("price"), tagList, 0)
        val tagName = cpArgs?.optString("tagname").orEmpty().trim()
        if (tagName.isNotEmpty() && tagName.length <= 32 && !CIRCLE_NOISE_REGEX.containsMatchIn(tagName)) {
            tagList.add(tagName)
        }
        val tagsText = tagList.joinToString(" ")

        var wantCount = parseNumber(cpArgs?.opt("wantNum"))?.toInt()
        if (wantCount == null) {
            wantCount = extractWantCount(tagsText) ?: extractWantCount(dp?.toString())
        }

        var area = firstNonBlank(ex?.optString("area"), cpArgs?.optString("area"), d.optString("area"))
        if (area.isBlank()) {
            area = PROVINCES.firstOrNull { tagsText.contains(it) || title.contains(it) } ?: ""
        }

        val sellerNick = firstNonBlank(
            ex?.optString("userNickName"),
            dp?.optString("userNick"),
            cpArgs?.optString("user_nick"),
            d.optString("userNick"),
            ex?.optString("sellerNick")
        )
        val sellerId = firstNonBlank(
            d.optString("userId"),
            ex?.optString("userId"),
            dp?.optString("sellerId"),
            dp?.optString("userId"),
            ex?.optString("sellerId"),
            cpArgs?.optString("seller_id"),
            cpArgs?.optString("sellerId"),
            cpArgs?.optString("user_id")
        )

        // Deep seller classification (鱼小铺 / 闲鱼集市 / 严选 / 商家 / 市场价 / 个人闲置)
        val signals = linkedSetOf<String>()
        var isExplicitPersonal = false

        // 1. Check readable tag texts (with negation guard)
        val tagCheckCleaned = BENIGN_SELLER_NEGATION_REGEX.replace("$tagsText $title", " ")
        PRO_TAG_TEXT_REGEX.findAll(tagCheckCleaned).forEach { m ->
            signals.add("tag:${m.value}")
        }
        if (sellerNick.isNotBlank()) {
            SELLER_NICK_SHOP_REGEX.find(sellerNick)?.let { m ->
                signals.add("nick:${m.value}")
            }
        }
        if (PERSONAL_TOKEN_REGEX.containsMatchIn(tagsText)) {
            isExplicitPersonal = true
        }

        // 2. Deep scan structured nodes (userFishShopLabel, fishTags, titleTag, clickParam.args, detailParams, utArgs, trackParams)
        val metaContainers = listOf(
            "fishShopLabel" to ex?.opt("userFishShopLabel"),
            "fishTags" to ex?.opt("fishTags"),
            "titleTag" to ex?.opt("titleTag"),
            "titleTags" to ex?.opt("titleTags"),
            "prefixTag" to ex?.opt("prefixTag"),
            "labelList" to ex?.opt("labelList"),
            "bizTag" to ex?.opt("bizTag"),
            "marketTag" to ex?.opt("marketTag"),
            "sellerInfo" to ex?.opt("sellerInfo"),
            "shopInfo" to ex?.opt("shopInfo"),
            "clickArgs" to cpArgs,
            "utArgs" to main?.opt("utArgs"),
            "detailParams" to dp,
            "trackParams" to d.opt("trackParams"),
            "jump2XianYuHao" to ex?.opt("jump2XianYuHao"),
            "extInfo" to ex?.opt("extInfo"),
            "fishTagCustomParam" to ex?.opt("fishTagCustomParam"),
            "priceTag" to ex?.opt("priceTag"),
            "probeParamMap" to ex?.opt("probeParamMap")
        )

        for ((prefix, node) in metaContainers) {
            if (node == null) continue
            val hitPersonal = scanProSignalsRecursive(prefix, node, signals, depth = 0)
            if (hitPersonal) isExplicitPersonal = true
        }

        // 3. Check market price presence (e.g. 市场价2644元)
        val rawPriceNode = ex?.opt("price")?.toString().orEmpty()
        val rawPriceText = ex?.optString("priceText").orEmpty()
        val rawOriPrice = ex?.opt("oriPrice")?.toString().orEmpty()
        val rawPriceInfo = ex?.opt("priceInfo")?.toString().orEmpty()
        val priceDump = "$rawPriceNode $rawPriceText $rawOriPrice $rawPriceInfo $tagsText"
        val hasMarketPrice = MARKET_PRICE_REGEX.containsMatchIn(priceDump) ||
            (ex?.has("marketPrice") == true && firstNonBlank(ex.optString("marketPrice")).isNotEmpty())

        // 4. Compact raw metadata snapshot for diagnostics & 1-tap copy on cards
        val rawMetaSnapshot = buildCompactMetaSnapshot(ex, cpArgs, dp)

        val fullTagCheck = "$tagsText $title"
        val freeShip = Regex("包邮|免运费").containsMatchIn(fullTagCheck)
        val adRaw = ex?.opt("isAliMaMaAD")
        val isAd = when (adRaw) {
            is Boolean -> adRaw
            is Number -> adRaw.toInt() > 0
            is String -> adRaw.equals("true", true) || adRaw == "1"
            else -> false
        }
        val proSeller = signals.isNotEmpty()

        return FilterEngine.buildCapturedItem(
            itemId = itemId,
            title = title,
            price = price,
            wantCount = wantCount,
            area = area,
            sellerNick = sellerNick,
            sellerId = sellerId,
            tags = tagsText,
            freeShip = freeShip,
            proSeller = proSeller,
            isAd = isAd,
            hasMarketPrice = hasMarketPrice,
            isExplicitPersonal = isExplicitPersonal,
            sellerSignals = signals.take(5).joinToString("|"),
            rawMetaSnapshot = rawMetaSnapshot
        )
    }

    private fun scanProSignalsRecursive(
        prefix: String,
        node: Any?,
        outSignals: MutableSet<String>,
        depth: Int
    ): Boolean {
        if (node == null || depth > 6) return false
        var sawPersonal = false
        when (node) {
            is JSONObject -> {
                val keys = node.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val v = node.opt(k)
                    val kl = k.lowercase()

                    if (v is String) {
                        val vs = v.trim()
                        val vl = vs.lowercase()

                        if (PERSONAL_TOKEN_REGEX.containsMatchIn(vs)) {
                            sawPersonal = true
                        }
                        if (PRO_KEY_REGEX.matches(k) && vl !in FALSY_VALUES && !vl.contains("personal") && !BENIGN_CREDITS_REGEX.matches(vs)) {
                            // e.g. seller_type="yxp" or "shop" or "b2c" or isYxp="1" or shop_level="L5"
                            if (kl.contains("seller_type") || kl.contains("sellertype") || kl.contains("biz_type") || kl.contains("biztype")) {
                                if (!vl.equals("idle_market") && Regex("yxp|shop|pro|b2c|merchant|jishi|xianyu_market|yanxuan|business|dealer|recycle|^[2345]$", RegexOption.IGNORE_CASE).containsMatchIn(vl)) {
                                    outSignals.add("key:$k=${vs.take(16)}")
                                }
                            } else {
                                outSignals.add("key:$k=${vs.take(16)}")
                            }
                        } else if (!BENIGN_CREDITS_REGEX.matches(vs)) {
                            // Inspect string value (including JSON-encoded serviceUtParams / utParams / image URLs)
                            if (vs.startsWith("[") || vs.startsWith("{")) {
                                val parsedInner = runCatching {
                                    if (vs.startsWith("{")) JSONObject(vs) else JSONArray(vs)
                                }.getOrNull()
                                if (parsedInner != null) {
                                    if (scanProSignalsRecursive("$prefix.$k", parsedInner, outSignals, depth + 1)) {
                                        sawPersonal = true
                                    }
                                    continue
                                }
                            }
                            if (PRO_TOKEN_REGEX.containsMatchIn(vs)) {
                                val tok = PRO_TOKEN_REGEX.find(vs)?.value ?: k
                                outSignals.add("$prefix:$tok")
                            }
                            // Detect explicit 鱼小铺 L1-L10 level inside userFishShopLabel / fishShop nodes
                            if (prefix.contains("fishShopLabel", true) && Regex("^L(?:v)?\\s*(?:[1-9]|10)$", RegexOption.IGNORE_CASE).matches(vs)) {
                                outSignals.add("yxpLvl:$vs")
                            }
                        }
                    } else if (v is Boolean && v) {
                        if (PRO_KEY_REGEX.matches(k)) outSignals.add("flag:$k=true")
                        if (kl.contains("personal")) sawPersonal = true
                    } else if (v is Number && v.toDouble() > 0.0) {
                        if (PRO_KEY_REGEX.matches(k)) outSignals.add("num:$k=$v")
                    } else if (v is JSONObject || v is JSONArray) {
                        if (scanProSignalsRecursive("$prefix.$k", v, outSignals, depth + 1)) {
                            sawPersonal = true
                        }
                    }
                }
            }
            is JSONArray -> {
                for (i in 0 until minOf(node.length(), 20)) {
                    if (scanProSignalsRecursive(prefix, node.opt(i), outSignals, depth + 1)) {
                        sawPersonal = true
                    }
                }
            }
            is String -> {
                val vs = node.trim()
                if (PERSONAL_TOKEN_REGEX.containsMatchIn(vs)) sawPersonal = true
                if (!BENIGN_CREDITS_REGEX.matches(vs) && PRO_TOKEN_REGEX.containsMatchIn(vs)) {
                    val tok = PRO_TOKEN_REGEX.find(vs)?.value ?: vs.take(12)
                    outSignals.add("$prefix:$tok")
                }
            }
        }
        return sawPersonal
    }

    private fun buildCompactMetaSnapshot(ex: JSONObject?, cpArgs: JSONObject?, dp: JSONObject?): String {
        val snap = JSONObject()
        ex?.let { e ->
            snap.put("exKeys", JSONArray().apply {
                val it = e.keys()
                var cnt = 0
                while (it.hasNext() && cnt < 30) { put(it.next()); cnt++ }
            })
            e.opt("userFishShopLabel")?.let { snap.put("userFishShopLabel", it.toString().take(500)) }
            e.opt("fishTags")?.let { snap.put("fishTags", it.toString().take(900)) }
            e.opt("titleTag")?.let { snap.put("titleTag", it.toString().take(300)) }
            e.opt("titleTags")?.let { snap.put("titleTags", it.toString().take(300)) }
            e.opt("labelList")?.let { snap.put("labelList", it.toString().take(300)) }
            e.opt("price")?.let { snap.put("price", it.toString().take(250)) }
        }
        cpArgs?.let { c ->
            snap.put("clickArgs", c.toString().take(700))
        }
        dp?.let { dObj ->
            val filtered = JSONObject()
            val it = dObj.keys()
            while (it.hasNext()) {
                val k = it.next()
                if (!k.equals("title", true) && !k.equals("picUrl", true)) {
                    filtered.put(k, dObj.optString(k).take(120))
                }
            }
            snap.put("detailParams", filtered.toString().take(500))
        }
        return snap.toString()
    }

    private fun extractRichTitleText(node: Any?): String {
        if (node == null) return ""
        return when (node) {
            is String -> node.trim()
            is JSONArray -> {
                val sb = StringBuilder()
                for (i in 0 until node.length()) {
                    val part = extractRichTitleText(node.opt(i))
                    if (part.isNotEmpty()) {
                        if (sb.isNotEmpty()) sb.append(' ')
                        sb.append(part)
                    }
                }
                sb.toString().trim()
            }
            is JSONObject -> firstNonBlank(node.optString("text"), node.optString("content"), node.optString("value"))
            else -> ""
        }
    }

    private fun firstNonBlank(vararg values: String?): String {
        for (v in values) {
            val s = v?.trim().orEmpty()
            if (s.isNotEmpty() && s != "null") return s
        }
        return ""
    }

    private fun parseNumber(raw: Any?): Double? {
        if (raw == null) return null
        if (raw is Number) {
            val d = raw.toDouble()
            return if (d.isFinite() && d >= 0.0) d else null
        }
        val str = raw.toString().replace(Regex("[,¥￥\\s]"), "")
        val m = Regex("(\\d+(?:\\.\\d+)?)(万)?").find(str) ?: return null
        val n = m.groupValues[1].toDoubleOrNull() ?: return null
        return if (m.groupValues[2] == "万") n * 10000.0 else n
    }

    private fun parsePriceFromAny(raw: Any?): Double? {
        if (raw == null) return null
        if (raw is JSONArray) {
            val sb = StringBuilder()
            for (i in 0 until raw.length()) {
                val item = raw.opt(i)
                if (item is JSONObject) sb.append(item.optString("text"))
                else if (item != null) sb.append(item.toString())
            }
            return parseNumber(sb.toString())
        }
        return parseNumber(raw)
    }

    private fun extractWantCount(text: String?): Int? {
        if (text.isNullOrBlank()) return null
        val m = Regex("(\\d+(?:\\.\\d+)?)\\s*(万)?\\s*人?想要").find(text) ?: return null
        val n = m.groupValues[1].toDoubleOrNull() ?: return null
        return (if (m.groupValues[2] == "万") n * 10000.0 else n).toInt()
    }

    private fun collectReadableTagTexts(node: Any?, out: MutableSet<String>, depth: Int) {
        if (node == null || depth > 5) return
        when (node) {
            is String -> {
                val s = node.trim()
                if (s.isNotEmpty() && s.length <= 32 && !CIRCLE_NOISE_REGEX.containsMatchIn(s) && !s.startsWith("http")) {
                    out.add(s)
                }
            }
            is JSONArray -> {
                for (i in 0 until node.length()) collectReadableTagTexts(node.opt(i), out, depth + 1)
            }
            is JSONObject -> {
                for (key in listOf("content", "text", "label", "name", "labelText")) {
                    node.optString(key).takeIf { it.isNotBlank() }?.let { collectReadableTagTexts(it, out, depth + 1) }
                }
                if (node.has("tagList")) collectReadableTagTexts(node.opt("tagList"), out, depth + 1)
                node.optJSONObject("config")?.optString("content")?.let { collectReadableTagTexts(it, out, depth + 1) }
                val keys = node.keys()
                while (keys.hasNext()) {
                    val v = node.opt(keys.next())
                    if (v is JSONObject || v is JSONArray) collectReadableTagTexts(v, out, depth + 1)
                }
            }
        }
    }

    private fun applyFeedTitlePrefix(entry: JSONObject, prefix: String) {
        try {
            val d = entry.optJSONObject("data") ?: entry
            val main = d.optJSONObject("item")?.optJSONObject("main")
            val ex = main?.optJSONObject("exContent") ?: d.optJSONObject("exContent") ?: return
            val origTitle = ex.optString("title")
            if (origTitle.isNotBlank() && origTitle != "null" && !origTitle.startsWith("[")) {
                ex.put("title", "$prefix$origTitle")
            }
            val rt = ex.opt("richTitle")
            if (rt is String && rt.isNotBlank() && !rt.startsWith("[")) {
                ex.put("richTitle", "$prefix$rt")
            } else if (rt is JSONArray) {
                for (idx in 0 until rt.length()) {
                    val node = rt.opt(idx)
                    if (node is String && node.isNotBlank()) {
                        if (!node.startsWith("[")) rt.put(idx, "$prefix$node")
                        break
                    } else if (node is JSONObject && !node.has("url") && !node.has("icon")) {
                        val tKey = when {
                            node.optString("text").isNotBlank() -> "text"
                            node.optString("content").isNotBlank() -> "content"
                            else -> null
                        }
                        if (tKey != null) {
                            val tv = node.optString(tKey)
                            if (tv != "null") {
                                if (!tv.startsWith("[")) node.put(tKey, "$prefix$tv")
                                break
                            }
                        }
                    }
                }
            }
        } catch (_: Throwable) {
            // Ignore title decoration failure on unexpected card layouts
        }
    }

    private fun collectScalarFields(node: Any?, bag: MutableMap<String, String>, depth: Int, maxDepth: Int) {
        if (node == null || depth > maxDepth) return
        when (node) {
            is JSONObject -> {
                val keys = node.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val v = node.opt(k)
                    if (v is String && v.isNotBlank() && !bag.containsKey(k)) {
                        bag[k] = v.trim()
                    } else if (v is Number && !bag.containsKey(k)) {
                        bag[k] = v.toString()
                    } else if (v is JSONObject || v is JSONArray) {
                        collectScalarFields(v, bag, depth + 1, maxDepth)
                    }
                }
            }
            is JSONArray -> {
                for (i in 0 until minOf(node.length(), 8)) {
                    collectScalarFields(node.opt(i), bag, depth + 1, maxDepth)
                }
            }
        }
    }
}
