package com.sable.xianyuzol.xposed.core

import com.sable.xianyuzol.xposed.model.SortOption
import org.json.JSONArray
import org.json.JSONObject

object MtopJsonFilter {

    private val TARGET_API_REGEX = Regex(
        "idlemtopsearch|idlefish\\.search|idle\\.awesome\\.search|search\\.result|search\\.items|idle\\.search",
        RegexOption.IGNORE_CASE
    )

    private val CIRCLE_NOISE_REGEX = Regex(
        "^.{1,10}圈$|\\d+(?:\\.\\d+)?万?.*在$|^\\d+期0?息$|闲鱼集市"
    )

    private val PROVINCES = listOf(
        "北京", "上海", "天津", "重庆", "河北", "山西", "辽宁", "吉林", "黑龙江",
        "江苏", "浙江", "安徽", "福建", "江西", "山东", "河南", "湖北", "湖南",
        "广东", "海南", "四川", "贵州", "云南", "陕西", "甘肃", "青海", "台湾",
        "内蒙古", "广西", "西藏", "宁夏", "新疆", "香港", "澳门"
    )

    fun isTargetSearchApi(api: String?): Boolean {
        if (api.isNullOrBlank()) return false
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

        val keptPairs = mutableListOf<Pair<Any, CapturedItem?>>()
        val capturedBatch = mutableListOf<CapturedItem>()
        val reasonCounts = linkedMapOf<String, Int>()
        val skippedSamples = mutableListOf<String>()
        var itemCardsCount = 0
        var droppedCount = 0

        for (i in 0 until beforeTotal) {
            val rawEntry = resultList.opt(i) ?: continue
            val entryObj = rawEntry as? JSONObject
            val parsed = if (entryObj != null) extractCapturedItem(entryObj) else null

            if (parsed == null) {
                if (entryObj != null && skippedSamples.size < 2) {
                    val keys = mutableListOf<String>()
                    val itKeys = entryObj.keys()
                    while (itKeys.hasNext() && keys.size < 8) keys.add(itKeys.next())
                    skippedSamples.add("keys=${keys.joinToString(",")}")
                }
                keptPairs.add(rawEntry to null)
                continue
            }

            itemCardsCount++
            capturedBatch.add(parsed)

            if (!FilterEngine.state.enabled) {
                keptPairs.add(rawEntry to parsed)
                continue
            }

            var dropReason = FilterEngine.evaluateDropReason(parsed, dims, ignoreDimId = null, ignoreArea = false)
            if (dropReason == null && FilterEngine.state.dedupSeller) {
                val sk = parsed.sellerId.ifBlank { parsed.sellerNick }
                if (sk.isNotBlank() && !seenSellers.add(sk)) {
                    dropReason = "同卖家去重"
                }
            }

            if (dropReason == null) {
                keptPairs.add(rawEntry to parsed)
            } else {
                droppedCount++
                reasonCounts[dropReason] = (reasonCounts[dropReason] ?: 0) + 1
            }
        }

        // Heuristic: detect fresh search if we see a batch of mostly new IDs on non-tiny payload
        val prevIds = FilterEngine.capturedItems.map { it.itemId }.toSet()
        val overlapCount = capturedBatch.count { prevIds.contains(it.itemId) }
        val looksFresh = itemCardsCount >= 6 && prevIds.isNotEmpty() && overlapCount == 0 &&
            (dataObj.optInt("pageNumber", -1) == 1 || dataObj.optInt("currentPage", -1) == 1 || !dataObj.has("pageNumber"))

        if (capturedBatch.isNotEmpty()) {
            FilterEngine.recordBatch(capturedBatch, isFreshSearch = looksFresh)
        }

        val sortedKept = if (FilterEngine.state.enabled && FilterEngine.state.sortOption != SortOption.DEFAULT) {
            val nonItems = keptPairs.filter { it.second == null }
            val itemsOnly = keptPairs.filter { it.second != null }
            val sortedItems = when (FilterEngine.state.sortOption) {
                SortOption.PRICE_ASC -> itemsOnly.sortedBy { it.second?.price ?: Double.MAX_VALUE }
                SortOption.PRICE_DESC -> itemsOnly.sortedByDescending { it.second?.price ?: -1.0 }
                SortOption.WANT_ASC -> itemsOnly.sortedBy { it.second?.wantCount ?: Int.MAX_VALUE }
                SortOption.WANT_DESC -> itemsOnly.sortedByDescending { it.second?.wantCount ?: -1 }
                SortOption.DEFAULT -> itemsOnly
            }
            nonItems + sortedItems
        } else {
            keptPairs
        }

        val newArr = JSONArray()
        for ((entry, _) in sortedKept) {
            newArr.put(entry)
        }

        val afterCount = itemCardsCount - droppedCount
        val reasonText = reasonCounts.entries
            .sortedByDescending { it.value }
            .take(4)
            .joinToString(" · ") { "${it.key}(${it.value})" }

        FilterEngine.totalSeenCount += itemCardsCount
        FilterEngine.totalFilteredOutCount += droppedCount
        FilterEngine.totalPassedCount += afterCount
        FilterEngine.lastBatchBefore = itemCardsCount
        FilterEngine.lastBatchAfter = afterCount
        if (reasonText.isNotEmpty()) FilterEngine.lastReasonSummary = reasonText
        FilterEngine.lastApiName = apiName

        val modified = FilterEngine.state.enabled && (droppedCount > 0 || FilterEngine.state.sortOption != SortOption.DEFAULT)
        if (modified) {
            dataObj.put("resultList", newArr)
        }

        val skipInfo = if (skippedSamples.isNotEmpty()) " | 跳过非商品:${skippedSamples.size}" else ""
        val reasonInfo = if (reasonText.isNotEmpty()) " | 原因: $reasonText" else ""
        FilterEngine.logDiag(
            "拦截 $apiName: 商品 $itemCardsCount 件 → 放行 $afterCount / 过滤 $droppedCount$reasonInfo$skipInfo" +
                (if (FilterEngine.state.enabled) "" else "（开关已关）")
        )

        if (FilterEngine.state.enabled && itemCardsCount >= 3 && afterCount == 0) {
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

        // Clean platform/circle noise tags (e.g., "苹果圈", "21.8万果粉在")
        val tagList = linkedSetOf<String>()
        collectTagTexts(ex?.opt("fishTags"), tagList, 0)
        collectTagTexts(ex?.optJSONObject("userFishShopLabel")?.opt("tagList"), tagList, 0)
        val tagName = cpArgs?.optString("tagname").orEmpty().trim()
        if (tagName.isNotEmpty() && tagName.length <= 24 && !CIRCLE_NOISE_REGEX.containsMatchIn(tagName)) {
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
            d.optString("userNick")
        )
        val sellerId = firstNonBlank(
            d.optString("userId"),
            dp?.optString("sellerId"),
            ex?.optString("sellerId"),
            cpArgs?.optString("seller_id")
        )

        val fullTagCheck = "$tagsText $title"
        val freeShip = Regex("包邮|免运费").containsMatchIn(fullTagCheck)
        val proSeller = Regex("鱼小铺|超级玩家|认证商家|回收|严选|验货宝官方").containsMatchIn(tagsText)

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
            proSeller = proSeller
        )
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

    private fun collectTagTexts(node: Any?, out: MutableSet<String>, depth: Int) {
        if (node == null || depth > 5) return
        when (node) {
            is String -> {
                val s = node.trim()
                if (s.isNotEmpty() && s.length <= 24 && !CIRCLE_NOISE_REGEX.containsMatchIn(s)) {
                    out.add(s)
                }
            }
            is JSONArray -> {
                for (i in 0 until node.length()) collectTagTexts(node.opt(i), out, depth + 1)
            }
            is JSONObject -> {
                node.optString("content").takeIf { it.isNotBlank() }?.let { collectTagTexts(it, out, depth + 1) }
                node.optString("text").takeIf { it.isNotBlank() }?.let { collectTagTexts(it, out, depth + 1) }
                if (node.has("tagList")) collectTagTexts(node.opt("tagList"), out, depth + 1)
                node.optJSONObject("config")?.optString("content")?.let { collectTagTexts(it, out, depth + 1) }
                val keys = node.keys()
                while (keys.hasNext()) {
                    val v = node.opt(keys.next())
                    if (v is JSONObject || v is JSONArray) collectTagTexts(v, out, depth + 1)
                }
            }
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
