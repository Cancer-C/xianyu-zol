package com.sable.xianyuzol.xposed.core

import android.content.Context
import android.content.SharedPreferences
import com.sable.xianyuzol.xposed.model.CategoryPreset
import com.sable.xianyuzol.xposed.model.FilterDimension
import com.sable.xianyuzol.xposed.model.MatchLogic
import com.sable.xianyuzol.xposed.model.PhoneSpecDictionary
import com.sable.xianyuzol.xposed.model.PresetCatalog
import com.sable.xianyuzol.xposed.model.DisplayMode
import com.sable.xianyuzol.xposed.model.SortOption
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.CopyOnWriteArrayList

data class CapturedItem(
    val itemId: String,
    val title: String,
    val price: Double?,
    val wantCount: Int?,
    val area: String,
    val sellerNick: String,
    val sellerId: String,
    val tags: String,
    val freeShip: Boolean,
    val proSeller: Boolean,
    val isAd: Boolean = false,
    val hasMarketPrice: Boolean = false,
    val isExplicitPersonal: Boolean = false,
    val sellerSignals: String = "",
    val rawMetaSnapshot: String = "",
    val rawSearchBase: String,
    val matchedModelName: String?,
    val primaryBrand: String? = null,
    val enrichedSearchText: String,
    val matched: Boolean,
    val dropReason: String? = null,
    val capturedAt: Long = System.currentTimeMillis()
)

data class FilterState(
    var enabled: Boolean = true,
    var presetId: String = "phone",
    var priceMin: String = "",
    var priceMax: String = "",
    var wantMin: String = "",
    var wantMax: String = "",
    val selectedAreas: MutableSet<String> = linkedSetOf(),
    var includeWords: String = "",
    var includeLogic: MatchLogic = MatchLogic.AND,
    var excludeWords: String = "",
    val enabledJunkRuleIds: MutableSet<String> = linkedSetOf("wanted", "rent", "deposit", "broken"),
    var onlyFreeShip: Boolean = false,
    var onlyPersonal: Boolean = false,          // 屏蔽鱼小铺 / 闲鱼集市 / 严选 / 商家
    var blockMarketPrice: Boolean = false,      // 屏蔽含「市场价」标的疑似商家商品
    var strictPersonalOnly: Boolean = false,    // 严格模式：仅保留明确带「个人闲置」标的条目
    var dedupSeller: Boolean = false,
    var autoEnrichSpecs: Boolean = true,
    var smartSoftMatch: Boolean = true,
    var autoResetPoolOnNewSearch: Boolean = true,
    var sortOption: SortOption = SortOption.DEFAULT,
    var displayMode: DisplayMode = DisplayMode.PIN_MATCHED,
    var tagTitlesInFeed: Boolean = true,
    var blockAlimamaAd: Boolean = true,
    var strictBrandOnly: Boolean = true,
    var showFloatingPill: Boolean = true,
    var floatOnlySearchPage: Boolean = false,
    var pillX: Int = -1,
    var pillY: Int = -1,
    val dimSelections: MutableMap<String, MutableSet<String>> = linkedMapOf(),
    val dimLogics: MutableMap<String, MatchLogic> = linkedMapOf(),
    val blockedSellers: MutableMap<String, String> = linkedMapOf(),
    val customDimJsonMap: MutableMap<String, String> = linkedMapOf()
)

object FilterEngine {
    private const val PREF_NAME = "xy_zol_lsposed_config_v1"
    private const val KEY_CONFIG_JSON = "config_json"

    private val BENIGN_NEGATION_REGEX = Regex(
        "无进水|没有进水|未进水|没进水|不进水|无暗病|没有暗病|没暗病|无故障|没有故障|非故障机?|无维修|未维修|未拆无?修|无拆无?修|不拆不修|无锁机?|官方回收|平台回收|支持回收|回收补贴|以旧换新|无定金|不需要定金|免定金|主页更多|非空盒|不是空盒|带原盒|原装包装盒|原包装盒|带包装盒|送手机壳|带手机壳|送保护壳|带保护壳|送钢化膜|已贴钢化膜|贴了钢化膜|送贴膜|带充电线|原装充电线|带说明书|全套说明书|不租|非出租|非定金"
    )

    private val ACCESSORY_STRICT_REGEX = Regex(
        "空盒|空箱|仅盒|单卖盒|只要盒|仅售空盒|仅说明书|手机模型|展示机|机模|仅手机壳|仅保护壳|仅钢化膜|单卖保护壳|单卖充电线|只卖支架",
        RegexOption.IGNORE_CASE
    )

    private val PHONE_BODY_CUE_REGEX = Regex(
        "\\d+\\+\\d+|(?<![0-9])(?:64|128|256|512|1024)\\s*G(?:B)?|(?<![0-9])[12]\\s*T(?:B)?|国行|在保|电池|99新|98新|95新|9成新|8成新|充新|自用|无拆|无修|双卡|5G",
        RegexOption.IGNORE_CASE
    )

    private val DUMMY_SELLER_KEYS = setOf("", "0", "-1", "null", "none", "false", "true", "undefined", "unknown", "匿名", "闲鱼用户")

    @Volatile
    private var prefs: SharedPreferences? = null

    val state = FilterState()
    val capturedItems = CopyOnWriteArrayList<CapturedItem>()
    val diagLogs = CopyOnWriteArrayList<String>()

    @Volatile var totalSeenCount: Int = 0
    @Volatile var totalFilteredOutCount: Int = 0
    @Volatile var totalPassedCount: Int = 0
    @Volatile var lastBatchBefore: Int = 0
    @Volatile var lastBatchAfter: Int = 0
    @Volatile var lastBatchHardDropped: Int = 0
    @Volatile var lastBatchSoftDemoted: Int = 0
    @Volatile var lastSearchId: String = ""
    @Volatile var lastReasonSummary: String = ""
    @Volatile var lastBatchReasonSummary: String = ""
    @Volatile var lastApiName: String = "尚未捕获"
    @Volatile var mtopHookStatus: String = "初始化中"
    @Volatile var onDataChanged: (() -> Unit)? = null
    @Volatile var onZeroResultAlert: ((Int, String) -> Unit)? = null

    private val timeFmt = SimpleDateFormat("HH:mm:ss", Locale.CHINA)

    fun logDiag(msg: String) {
        val line = "[${timeFmt.format(Date())}] $msg"
        diagLogs.add(0, line)
        while (diagLogs.size > 150) {
            diagLogs.removeAt(diagLogs.size - 1)
        }
        onDataChanged?.invoke()
    }

    @Synchronized
    fun init(context: Context) {
        if (prefs != null) return
        val p = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs = p
        loadFromPrefs()
    }

    fun getActivePreset(): CategoryPreset {
        val base = PresetCatalog.presets.find { it.id == state.presetId } ?: PresetCatalog.presets.first()
        val customRaw = state.customDimJsonMap[base.id]
        val dims = if (!customRaw.isNullOrBlank()) {
            runCatching { PresetCatalog.dimensionsFromJson(customRaw) }.getOrDefault(base.dimensions)
        } else {
            base.dimensions
        }
        return base.copy(dimensions = dims)
    }

    fun countActiveConditions(): Int {
        var c = 0
        if (state.priceMin.isNotBlank() || state.priceMax.isNotBlank()) c++
        if (state.wantMin.isNotBlank() || state.wantMax.isNotBlank()) c++
        if (state.selectedAreas.isNotEmpty()) c++
        if (state.includeWords.isNotBlank()) c++
        if (state.excludeWords.isNotBlank()) c++
        if (state.onlyFreeShip) c++
        if (state.onlyPersonal) c++
        if (state.blockMarketPrice) c++
        if (state.blockAlimamaAd) c++
        if (state.strictPersonalOnly) c++
        if (state.dedupSeller) c++
        state.dimSelections.values.forEach { if (it.isNotEmpty()) c++ }
        if (state.blockedSellers.isNotEmpty()) c++
        return c
    }

    fun isValidSellerKey(raw: String?): Boolean {
        val s = raw?.trim().orEmpty()
        if (s.isEmpty()) return false
        return s.lowercase() !in DUMMY_SELLER_KEYS
    }

    fun activeConditionsSummary(): String {
        val parts = mutableListOf<String>()
        if (state.priceMin.isNotBlank() || state.priceMax.isNotBlank()) {
            parts.add("价格:${state.priceMin.ifBlank { "0" }}-${state.priceMax.ifBlank { "不限" }}")
        }
        if (state.wantMin.isNotBlank() || state.wantMax.isNotBlank()) {
            parts.add("想要:${state.wantMin.ifBlank { "0" }}-${state.wantMax.ifBlank { "不限" }}")
        }
        if (state.selectedAreas.isNotEmpty()) {
            parts.add("地区:${state.selectedAreas.joinToString("/")}")
        }
        if (state.includeWords.isNotBlank()) {
            parts.add("必含:${state.includeWords}")
        }
        if (state.excludeWords.isNotBlank()) {
            parts.add("排除:${state.excludeWords}")
        }
        state.dimSelections.forEach { (dimId, labels) ->
            if (labels.isNotEmpty()) {
                val dimLabel = getActivePreset().dimensions.find { it.id == dimId }?.label ?: dimId
                parts.add("$dimLabel=${labels.joinToString("/")}")
            }
        }
        if (state.onlyFreeShip) parts.add("仅包邮")
        if (state.onlyPersonal) parts.add("屏蔽鱼小铺/集市/商家")
        if (state.blockMarketPrice) parts.add("屏蔽市场价标")
        if (state.blockAlimamaAd) parts.add("屏蔽推广AD")
        if (state.strictPersonalOnly) parts.add("仅含个人闲置标")
        if (state.dedupSeller) parts.add("同卖家去重")
        if (state.blockedSellers.isNotEmpty()) parts.add("黑名单${state.blockedSellers.size}人")
        if (state.enabledJunkRuleIds.contains("accessory")) parts.add("净化:纯空盒/膜壳")
        return parts.joinToString(" · ")
    }

    fun buildFilterReport(): String {
        val total = capturedItems.size
        val matched = capturedItems.count { it.matched }
        val droppedList = capturedItems.filter { !it.matched }
        val sb = StringBuilder()
        sb.appendLine("ZOL模块诊断报告 v2.7.0-api102")
        sb.appendLine("Hook: $mtopHookStatus")
        sb.appendLine("API: $lastApiName")
        sb.appendLine("模式: ${state.displayMode.label} | 严格品牌=${state.strictBrandOnly} | 标题标注=${state.tagTitlesInFeed} | 屏蔽AD=${state.blockAlimamaAd} | softMatch=${state.smartSoftMatch}")
        sb.appendLine("本页: 命中 $lastBatchAfter / $lastBatchBefore 件（硬删 $lastBatchHardDropped / 置后 $lastBatchSoftDemoted）| 累计池: 命中 $matched / $total 件")
        sb.appendLine("生效条件: ${activeConditionsSummary().ifBlank { "无" }}")
        sb.appendLine("净化开关: ${state.enabledJunkRuleIds.joinToString(",")}")
        sb.appendLine("本页过滤原因: ${lastBatchReasonSummary.ifBlank { "无" }}")
        sb.appendLine("累计池过滤原因: ${lastReasonSummary.ifBlank { "无" }}")
        sb.appendLine("被过滤样本(前8条):")
        droppedList.take(8).forEach { it ->
            sb.appendLine("- id=${it.itemId} | 品牌=${it.primaryBrand ?: "?"} | ¥${it.price ?: "?"} | 原因=${it.dropReason} | 标题=${it.title.take(36)} | tags=${it.tags.take(36)}")
        }
        return sb.toString()
    }

    fun isHardDropReason(reason: String?): Boolean {
        if (reason.isNullOrBlank()) return false
        return reason == "卖家黑名单" ||
            reason.startsWith("广告:") ||
            reason.startsWith("商家:") ||
            reason == "商家/鱼小铺/集市" ||
            reason == "含市场价标" ||
            reason.startsWith("净化:") ||
            reason.startsWith("排除词:") ||
            reason == "同卖家去重" ||
            reason.startsWith("品牌不符") ||
            (state.strictBrandOnly && reason == "参数:手机品牌")
    }

    fun shortReasonLabel(reason: String?): String {
        if (reason.isNullOrBlank()) return "未中"
        return when {
            reason == "价格过低" -> "价格低"
            reason == "价格过高" -> "价格高"
            reason == "无价格信息" -> "无价"
            reason == "想要过少" -> "想要少"
            reason == "想要过多" -> "想要多"
            reason == "无想要数" -> "无想要"
            reason == "非包邮" -> "非包邮"
            reason == "无个人闲置标" -> "无个标"
            reason == "必含词不符" -> "缺词"
            reason == "地区不符" -> "地区"
            reason == "无地区信息" -> "无地区"
            reason.startsWith("品牌不符:") -> reason.removePrefix("品牌不符:").take(4)
            reason == "品牌不符" -> "非所选品牌"
            reason.startsWith("参数:") -> {
                val lbl = reason.removePrefix("参数:")
                when {
                    lbl.contains("成色") -> "成色"
                    lbl.contains("品牌") -> "品牌"
                    lbl.contains("ROM") -> "ROM"
                    lbl.contains("RAM") -> "RAM"
                    lbl.contains("CPU") -> "CPU"
                    lbl.contains("电池") -> "电池"
                    lbl.contains("上市") -> "年份"
                    else -> lbl.take(4)
                }
            }
            else -> reason.take(6)
        }
    }

    fun clearPriceOnly() {
        state.priceMin = ""
        state.priceMax = ""
        saveToPrefs()
        reEvaluateCapturedPool()
    }

    fun clearConditionsOnly() {
        state.priceMin = ""
        state.priceMax = ""
        state.wantMin = ""
        state.wantMax = ""
        state.selectedAreas.clear()
        state.includeWords = ""
        state.excludeWords = ""
        state.dimSelections.clear()
        state.onlyFreeShip = false
        state.onlyPersonal = false
        state.blockMarketPrice = false
        state.strictPersonalOnly = false
        state.dedupSeller = false
        state.enabledJunkRuleIds.remove("accessory")
        state.sortOption = SortOption.DEFAULT
        saveToPrefs()
        reEvaluateCapturedPool()
    }

    fun saveToPrefs() {
        val p = prefs ?: return
        runCatching {
            p.edit().putString(KEY_CONFIG_JSON, exportConfigJson()).apply()
        }
    }

    fun exportConfigJson(): String {
        val root = JSONObject()
        root.put("enabled", state.enabled)
        root.put("presetId", state.presetId)
        root.put("priceMin", state.priceMin)
        root.put("priceMax", state.priceMax)
        root.put("wantMin", state.wantMin)
        root.put("wantMax", state.wantMax)
        root.put("includeWords", state.includeWords)
        root.put("includeLogic", state.includeLogic.name)
        root.put("excludeWords", state.excludeWords)
        root.put("onlyFreeShip", state.onlyFreeShip)
        root.put("onlyPersonal", state.onlyPersonal)
        root.put("blockMarketPrice", state.blockMarketPrice)
        root.put("strictPersonalOnly", state.strictPersonalOnly)
        root.put("dedupSeller", state.dedupSeller)
        root.put("autoEnrichSpecs", state.autoEnrichSpecs)
        root.put("smartSoftMatch", state.smartSoftMatch)
        root.put("autoResetPoolOnNewSearch", state.autoResetPoolOnNewSearch)
        root.put("sortOption", state.sortOption.name)
        root.put("displayMode", state.displayMode.name)
        root.put("tagTitlesInFeed", state.tagTitlesInFeed)
        root.put("blockAlimamaAd", state.blockAlimamaAd)
        root.put("strictBrandOnly", state.strictBrandOnly)
        root.put("showFloatingPill", state.showFloatingPill)
        root.put("floatOnlySearchPage", state.floatOnlySearchPage)
        root.put("pillX", state.pillX)
        root.put("pillY", state.pillY)

        root.put("selectedAreas", JSONArray(state.selectedAreas.toList()))
        root.put("enabledJunkRuleIds", JSONArray(state.enabledJunkRuleIds.toList()))

        val dimSelObj = JSONObject()
        state.dimSelections.forEach { (k, v) ->
            if (v.isNotEmpty()) dimSelObj.put(k, JSONArray(v.toList()))
        }
        root.put("dimSelections", dimSelObj)

        val dimLogicObj = JSONObject()
        state.dimLogics.forEach { (k, v) -> dimLogicObj.put(k, v.name) }
        root.put("dimLogics", dimLogicObj)

        val blObj = JSONObject()
        state.blockedSellers.forEach { (k, v) -> blObj.put(k, v) }
        root.put("blockedSellers", blObj)

        val custObj = JSONObject()
        state.customDimJsonMap.forEach { (k, v) -> custObj.put(k, v) }
        root.put("customDimJsonMap", custObj)

        return root.toString(2)
    }

    fun importConfigJson(raw: String): Result<Unit> = runCatching {
        val obj = JSONObject(raw)
        state.enabled = obj.optBoolean("enabled", true)
        state.presetId = obj.optString("presetId", "phone")
        state.priceMin = obj.optString("priceMin", "")
        state.priceMax = obj.optString("priceMax", "")
        state.wantMin = obj.optString("wantMin", "")
        state.wantMax = obj.optString("wantMax", "")
        state.includeWords = obj.optString("includeWords", "")
        state.includeLogic = if (obj.optString("includeLogic", "AND").equals("OR", true)) MatchLogic.OR else MatchLogic.AND
        state.excludeWords = obj.optString("excludeWords", "")
        state.onlyFreeShip = obj.optBoolean("onlyFreeShip", false)
        state.onlyPersonal = obj.optBoolean("onlyPersonal", false)
        state.blockMarketPrice = obj.optBoolean("blockMarketPrice", false)
        state.strictPersonalOnly = obj.optBoolean("strictPersonalOnly", false)
        state.dedupSeller = obj.optBoolean("dedupSeller", false)
        state.autoEnrichSpecs = obj.optBoolean("autoEnrichSpecs", true)
        state.smartSoftMatch = obj.optBoolean("smartSoftMatch", true)
        state.autoResetPoolOnNewSearch = obj.optBoolean("autoResetPoolOnNewSearch", true)
        state.sortOption = runCatching { SortOption.valueOf(obj.optString("sortOption", "DEFAULT")) }.getOrDefault(SortOption.DEFAULT)
        state.displayMode = if (obj.has("displayMode")) runCatching { DisplayMode.valueOf(obj.optString("displayMode", "PIN_MATCHED")) }.getOrDefault(DisplayMode.PIN_MATCHED) else DisplayMode.PIN_MATCHED
        state.tagTitlesInFeed = obj.optBoolean("tagTitlesInFeed", true)
        state.blockAlimamaAd = obj.optBoolean("blockAlimamaAd", true)
        state.strictBrandOnly = obj.optBoolean("strictBrandOnly", true)
        state.showFloatingPill = obj.optBoolean("showFloatingPill", true)
        state.floatOnlySearchPage = obj.optBoolean("floatOnlySearchPage", false)
        state.pillX = obj.optInt("pillX", -1)
        state.pillY = obj.optInt("pillY", -1)

        state.selectedAreas.clear()
        obj.optJSONArray("selectedAreas")?.let { arr ->
            for (i in 0 until arr.length()) state.selectedAreas.add(arr.optString(i))
        }

        if (obj.has("enabledJunkRuleIds")) {
            state.enabledJunkRuleIds.clear()
            obj.optJSONArray("enabledJunkRuleIds")?.let { arr ->
                for (i in 0 until arr.length()) state.enabledJunkRuleIds.add(arr.optString(i))
            }
        }

        state.dimSelections.clear()
        obj.optJSONObject("dimSelections")?.let { dObj ->
            val keys = dObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val arr = dObj.optJSONArray(k) ?: continue
                val set = linkedSetOf<String>()
                for (i in 0 until arr.length()) set.add(arr.optString(i))
                if (set.isNotEmpty()) state.dimSelections[k] = set
            }
        }

        state.dimLogics.clear()
        obj.optJSONObject("dimLogics")?.let { lObj ->
            val keys = lObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                state.dimLogics[k] = if (lObj.optString(k).equals("AND", true)) MatchLogic.AND else MatchLogic.OR
            }
        }

        state.blockedSellers.clear()
        obj.optJSONObject("blockedSellers")?.let { bObj ->
            val keys = bObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                state.blockedSellers[k] = bObj.optString(k, k)
            }
        }

        state.customDimJsonMap.clear()
        obj.optJSONObject("customDimJsonMap")?.let { cObj ->
            val keys = cObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val valJson = cObj.optString(k)
                if (valJson.isNotBlank()) {
                    PresetCatalog.dimensionsFromJson(valJson)
                    state.customDimJsonMap[k] = valJson
                }
            }
        }

        saveToPrefs()
        reEvaluateCapturedPool()
    }

    private fun loadFromPrefs() {
        val raw = prefs?.getString(KEY_CONFIG_JSON, null) ?: return
        importConfigJson(raw)
    }

    // Structured official Xianyu brand tags (e.g. "Apple/苹果", "MIUI/小米", "honor/荣耀", "HUAWEI/华为")
    private val STRUCTURED_BRAND_TAG_RULES: List<Pair<String, Regex>> = listOf(
        "苹果" to Regex("Apple/苹果|(?<![a-zA-Z0-9])Apple(?![a-zA-Z0-9])|(?<![a-zA-Z0-9])iPhone(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
        "红米" to Regex("REDMI/红米|红米|(?<![a-zA-Z0-9])Redmi(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
        "小米" to Regex("MIUI/小米|Xiaomi/小米|(?<![a-zA-Z0-9])Xiaomi(?![a-zA-Z0-9])|(?<![a-zA-Z0-9])MIUI(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
        "华为" to Regex("HUAWEI/华为|(?<![a-zA-Z0-9])Huawei(?![a-zA-Z0-9])|华为", RegexOption.IGNORE_CASE),
        "荣耀" to Regex("honor/荣耀|(?<![a-zA-Z0-9])Honor(?![a-zA-Z0-9])|荣耀", RegexOption.IGNORE_CASE),
        "iQOO" to Regex("(?<![a-zA-Z0-9])iQOO(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
        "vivo" to Regex("vivo/维沃|(?<![a-zA-Z0-9])vivo(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
        "一加" to Regex("OnePlus/一加|(?<![a-zA-Z0-9])OnePlus(?![a-zA-Z0-9])|一加", RegexOption.IGNORE_CASE),
        "OPPO" to Regex("OPPO/欧珀|(?<![a-zA-Z0-9])OPPO(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
        "真我" to Regex("realme/真我|(?<![a-zA-Z0-9])realme(?![a-zA-Z0-9])|真我", RegexOption.IGNORE_CASE),
        "三星" to Regex("Samsung/三星|(?<![a-zA-Z0-9])Samsung(?![a-zA-Z0-9])|三星", RegexOption.IGNORE_CASE),
        "魅族" to Regex("Meizu/魅族|(?<![a-zA-Z0-9])Meizu(?![a-zA-Z0-9])|魅族", RegexOption.IGNORE_CASE),
        "努比亚" to Regex("nubia/努比亚|(?<![a-zA-Z0-9])nubia(?![a-zA-Z0-9])|努比亚|红魔", RegexOption.IGNORE_CASE),
        "Moto" to Regex("Motorola/摩托罗拉|(?<![a-zA-Z0-9])Motorola(?![a-zA-Z0-9])|摩托罗拉|(?<![a-zA-Z0-9])Moto(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
        "中兴" to Regex("ZTE/中兴|(?<![a-zA-Z0-9])ZTE(?![a-zA-Z0-9])|中兴", RegexOption.IGNORE_CASE),
        "联想" to Regex("Lenovo/联想|(?<![a-zA-Z0-9])Lenovo(?![a-zA-Z0-9])|联想", RegexOption.IGNORE_CASE),
        "酷派" to Regex("Coolpad/酷派|(?<![a-zA-Z0-9])Coolpad(?![a-zA-Z0-9])|酷派", RegexOption.IGNORE_CASE),
        "星芒" to Regex("星芒", RegexOption.IGNORE_CASE)
    )

    private fun brandFromModelName(modelName: String?): String? {
        if (modelName.isNullOrBlank()) return null
        return when {
            modelName.startsWith("iPhone", true) -> "苹果"
            modelName.startsWith("红米") -> "红米"
            modelName.startsWith("小米") -> "小米"
            modelName.startsWith("华为") -> "华为"
            modelName.startsWith("荣耀") -> "荣耀"
            modelName.startsWith("iQOO", true) -> "iQOO"
            modelName.startsWith("vivo", true) -> "vivo"
            modelName.startsWith("一加") -> "一加"
            modelName.startsWith("OPPO", true) -> "OPPO"
            modelName.startsWith("真我") -> "真我"
            modelName.startsWith("三星") -> "三星"
            modelName.startsWith("魅族") -> "魅族"
            modelName.startsWith("努比亚") -> "努比亚"
            else -> null
        }
    }

    fun detectPrimaryBrand(title: String, tags: String, matchedModelName: String?): String? {
        // 1. Official structured brand tag from Xianyu (e.g. "MIUI/小米", "Apple/苹果", "honor/荣耀")
        //    Special case: Redmi listings often carry tag "MIUI/小米" while title starts with "红米/Redmi"
        var tagBrand: String? = null
        if (tags.isNotBlank()) {
            for ((brand, re) in STRUCTURED_BRAND_TAG_RULES) {
                if (re.containsMatchIn(tags)) {
                    tagBrand = brand
                    break
                }
            }
        }
        if (tagBrand == "小米" && Regex("红米|(?<![a-zA-Z0-9])Redmi(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE).containsMatchIn(title)) {
            return "红米"
        }
        if (tagBrand != null) return tagBrand

        // 2. Canonical matched model brand (matched from title)
        brandFromModelName(matchedModelName)?.let { return it }

        // 3. Earliest (leftmost) brand match in title ONLY (prevents "小米15换荣耀" or "苹果16送OPPO头" leakage!)
        val phonePreset = PresetCatalog.presets.find { it.id == "phone" }
        val brandDim = phonePreset?.dimensions?.find { it.id == "brand" } ?: return null
        var bestBrand: String? = null
        var bestIndex = Int.MAX_VALUE
        for (opt in brandDim.options) {
            val re = safeRegex(opt.pattern) ?: continue
            val m = re.find(title)
            if (m != null && m.range.first < bestIndex) {
                bestIndex = m.range.first
                bestBrand = opt.label
            }
        }
        return bestBrand
    }

    private fun safeRegex(pattern: String): Regex? {
        return try {
            Regex(pattern, RegexOption.IGNORE_CASE)
        } catch (_: Exception) {
            null
        }
    }

    fun buildCapturedItem(
        itemId: String,
        title: String,
        price: Double?,
        wantCount: Int?,
        area: String,
        sellerNick: String,
        sellerId: String,
        tags: String,
        freeShip: Boolean,
        proSeller: Boolean,
        hasMarketPrice: Boolean = false,
        isExplicitPersonal: Boolean = false,
        sellerSignals: String = "",
        rawMetaSnapshot: String = "",
        isAd: Boolean = false
    ): CapturedItem {
        val rawBase = "$title $tags $area $sellerNick"
        val matchedSpec = if (state.autoEnrichSpecs) {
            PhoneSpecDictionary.matchModel(title) ?: PhoneSpecDictionary.matchModel(rawBase)
        } else {
            null
        }
        val enriched = if (matchedSpec != null) "$rawBase ${matchedSpec.specText}".lowercase() else rawBase.lowercase()
        val primaryBrand = detectPrimaryBrand(title, tags, matchedSpec?.canonicalName)
        val temp = CapturedItem(
            itemId = itemId,
            title = title,
            price = price,
            wantCount = wantCount,
            area = area,
            sellerNick = sellerNick,
            sellerId = sellerId,
            tags = tags,
            freeShip = freeShip,
            proSeller = proSeller,
            isAd = isAd,
            hasMarketPrice = hasMarketPrice,
            isExplicitPersonal = isExplicitPersonal,
            sellerSignals = sellerSignals,
            rawMetaSnapshot = rawMetaSnapshot,
            rawSearchBase = rawBase,
            matchedModelName = matchedSpec?.canonicalName,
            primaryBrand = primaryBrand,
            enrichedSearchText = enriched,
            matched = true
        )
        val reason = evaluateDropReason(temp, getActivePreset().dimensions, ignoreDimId = null, ignoreArea = false)
        return temp.copy(matched = reason == null, dropReason = reason)
    }

    fun evaluateDropReason(
        item: CapturedItem,
        dimensions: List<FilterDimension>,
        ignoreDimId: String?,
        ignoreArea: Boolean
    ): String? {
        if (!state.enabled) return null

        if (state.blockedSellers.isNotEmpty()) {
            if ((isValidSellerKey(item.sellerId) && state.blockedSellers.containsKey(item.sellerId)) ||
                (isValidSellerKey(item.sellerNick) && state.blockedSellers.containsKey(item.sellerNick))
            ) {
                return "卖家黑名单"
            }
        }

        // 1. HARD DROPS first (always removed in PIN_MATCHED & HIDE_ALL modes!)
        if (state.blockAlimamaAd && item.isAd) return "广告:isAliMaMaAD"
        if (state.onlyPersonal && item.proSeller) {
            return if (item.sellerSignals.isNotBlank()) "商家:${item.sellerSignals.take(20)}" else "商家/鱼小铺/集市"
        }
        if (state.blockMarketPrice && item.hasMarketPrice) return "含市场价标"

        val text = if (state.autoEnrichSpecs) item.enrichedSearchText else item.rawSearchBase.lowercase()
        val junkSafeText = BENIGN_NEGATION_REGEX.replace(item.rawSearchBase, " ").lowercase()

        val looksLikeRealPhone = (item.price != null && item.price >= 400.0) || PHONE_BODY_CUE_REGEX.containsMatchIn(item.title)
        for (rule in PresetCatalog.junkRules) {
            if (state.enabledJunkRuleIds.contains(rule.id)) {
                if (rule.id == "accessory") {
                    if (ACCESSORY_STRICT_REGEX.containsMatchIn(junkSafeText)) {
                        return "净化:${rule.label}"
                    }
                    if (!looksLikeRealPhone) {
                        val re = safeRegex(rule.pattern)
                        if (re != null && re.containsMatchIn(junkSafeText)) return "净化:${rule.label}"
                    }
                } else {
                    val re = safeRegex(rule.pattern)
                    if (re != null && re.containsMatchIn(junkSafeText)) return "净化:${rule.label}"
                }
            }
        }

        val excludeTokens = state.excludeWords.split(Regex("[,，|;\\s]+")).filter { it.isNotBlank() }
        for (token in excludeTokens) {
            if (text.contains(token.lowercase())) return "排除词:$token"
        }

        // 1.5 HARD BRAND CHECK (before soft price/want checks so unselected brands NEVER survive into soft-demoted list!)
        if (ignoreDimId != "brand" && state.presetId == "phone" && state.strictBrandOnly) {
            val selectedBrands = state.dimSelections["brand"].orEmpty()
            if (selectedBrands.isNotEmpty()) {
                val pBrand = item.primaryBrand
                if (pBrand == null) return "品牌不符:未知"
                if (!selectedBrands.contains(pBrand)) return "品牌不符:$pBrand"
            }
        }

        // 2. SOFT CRITERIA checks (removed in HIDE_ALL, demoted below matches in PIN_MATCHED!)
        val pMin = state.priceMin.toDoubleOrNull()
        val pMax = state.priceMax.toDoubleOrNull()
        if (pMin != null && item.price != null && item.price < pMin) return "价格过低"
        if (pMax != null && item.price != null && item.price > pMax) return "价格过高"
        if ((pMin != null || pMax != null) && item.price == null && !state.smartSoftMatch) return "无价格信息"

        val wMin = state.wantMin.toIntOrNull()
        val wMax = state.wantMax.toIntOrNull()
        if (wMin != null && item.wantCount != null && item.wantCount < wMin) return "想要过少"
        if (wMax != null && item.wantCount != null && item.wantCount > wMax) return "想要过多"
        if ((wMin != null || wMax != null) && item.wantCount == null && !state.smartSoftMatch) return "无想要数"

        if (state.onlyFreeShip && !item.freeShip) return "非包邮"
        if (state.strictPersonalOnly && !item.isExplicitPersonal) return "无个人闲置标"

        val includeTokens = state.includeWords.split(Regex("[,，|;\\s]+")).filter { it.isNotBlank() }
        if (includeTokens.isNotEmpty()) {
            val hit = if (state.includeLogic == MatchLogic.AND) {
                includeTokens.all { text.contains(it.lowercase()) }
            } else {
                includeTokens.any { text.contains(it.lowercase()) }
            }
            if (!hit) return "必含词不符"
        }

        if (!ignoreArea && state.selectedAreas.isNotEmpty()) {
            val hasArea = item.area.isNotBlank()
            if (hasArea) {
                if (state.selectedAreas.none { item.area.contains(it) }) return "地区不符"
            } else if (!state.smartSoftMatch) {
                return "无地区信息"
            }
        }

        for (dim in dimensions) {
            if (dim.id == ignoreDimId) continue
            val selected = state.dimSelections[dim.id].orEmpty()
            if (selected.isEmpty()) continue
            val logic = state.dimLogics[dim.id] ?: dim.defaultLogic

            // Strict primary-brand enforcement for phone preset: NEVER allow unselected brands (小米/苹果/华为) to sneak in!
            if (dim.id == "brand" && state.presetId == "phone" && state.strictBrandOnly) {
                val pBrand = item.primaryBrand
                if (pBrand == null) {
                    return "品牌不符:未知"
                }
                if (!selected.contains(pBrand)) {
                    return "品牌不符:$pBrand"
                }
                continue
            }

            val optMap = dim.options.associate { it.label to it.pattern }
            val hitSelected = if (logic == MatchLogic.AND) {
                selected.all { lbl ->
                    val re = optMap[lbl]?.let { safeRegex(it) }
                    re != null && re.containsMatchIn(text)
                }
            } else {
                selected.any { lbl ->
                    val re = optMap[lbl]?.let { safeRegex(it) }
                    re != null && re.containsMatchIn(text)
                }
            }
            if (!hitSelected) {
                if (state.smartSoftMatch && dim.id != "brand") {
                    val mentionsAnyOptionInDim = dim.options.any { opt ->
                        val re = safeRegex(opt.pattern)
                        re != null && re.containsMatchIn(text)
                    }
                    if (!mentionsAnyOptionInDim) continue
                }
                return "参数:${dim.label}"
            }
        }

        return null
    }

    fun matchesItem(
        item: CapturedItem,
        dimensions: List<FilterDimension>,
        ignoreDimId: String?,
        ignoreArea: Boolean
    ): Boolean {
        return evaluateDropReason(item, dimensions, ignoreDimId, ignoreArea) == null
    }

    fun recordBatch(items: List<CapturedItem>, isFreshSearch: Boolean = false) {
        if (items.isEmpty()) return
        if (isFreshSearch && state.autoResetPoolOnNewSearch) {
            capturedItems.clear()
        }
        val existingMap = LinkedHashMap<String, CapturedItem>()
        for (old in capturedItems) existingMap[old.itemId] = old
        for (newItem in items) existingMap[newItem.itemId] = newItem

        val merged = existingMap.values.toList()
        val trimmed = if (merged.size > 400) merged.subList(merged.size - 400, merged.size) else merged
        capturedItems.clear()
        capturedItems.addAll(trimmed)
        reEvaluateCapturedPool()
    }

    fun reEvaluateCapturedPool() {
        val dims = getActivePreset().dimensions
        val updated = ArrayList<CapturedItem>(capturedItems.size)
        val reasonCounts = linkedMapOf<String, Int>()
        for (it in capturedItems) {
            val matchedSpec = if (state.autoEnrichSpecs) {
                PhoneSpecDictionary.matchModel(it.title) ?: PhoneSpecDictionary.matchModel(it.rawSearchBase)
            } else {
                null
            }
            val enriched = if (matchedSpec != null) "${it.rawSearchBase} ${matchedSpec.specText}".lowercase() else it.rawSearchBase.lowercase()
            val pBrand = detectPrimaryBrand(it.title, it.tags, matchedSpec?.canonicalName)
            val refreshed = it.copy(
                matchedModelName = matchedSpec?.canonicalName,
                primaryBrand = pBrand,
                enrichedSearchText = enriched
            )
            val reason = evaluateDropReason(refreshed, dims, ignoreDimId = null, ignoreArea = false)
            if (reason != null) {
                reasonCounts[reason] = (reasonCounts[reason] ?: 0) + 1
            }
            updated.add(refreshed.copy(matched = reason == null, dropReason = reason))
        }
        capturedItems.clear()
        capturedItems.addAll(updated)
        lastReasonSummary = reasonCounts.entries
            .sortedByDescending { it.value }
            .take(5)
            .joinToString(" · ") { "${it.key}(${it.value})" }
        onDataChanged?.invoke()
    }

    fun countOptionHits(dim: FilterDimension, optLabel: String, optPattern: String): Int {
        val dims = getActivePreset().dimensions
        if (dim.id == "brand" && state.presetId == "phone" && state.strictBrandOnly) {
            var count = 0
            for (item in capturedItems) {
                if (!matchesItem(item, dims, ignoreDimId = dim.id, ignoreArea = false)) continue
                if (item.primaryBrand == optLabel) count++
            }
            return count
        }
        val re = safeRegex(optPattern) ?: return 0
        var count = 0
        for (item in capturedItems) {
            if (!matchesItem(item, dims, ignoreDimId = dim.id, ignoreArea = false)) continue
            val text = if (state.autoEnrichSpecs) item.enrichedSearchText else item.rawSearchBase.lowercase()
            if (re.containsMatchIn(text)) count++
        }
        return count
    }

    fun computeAreaCounts(): List<Pair<String, Int>> {
        val dims = getActivePreset().dimensions
        val counts = linkedMapOf<String, Int>()
        for (item in capturedItems) {
            if (!matchesItem(item, dims, ignoreDimId = null, ignoreArea = true)) continue
            val a = item.area.trim()
            if (a.isNotEmpty()) counts[a] = (counts[a] ?: 0) + 1
        }
        return counts.entries.sortedByDescending { it.value }.map { it.key to it.value }
    }

    fun getSortedMatchedItems(): List<CapturedItem> {
        var list = capturedItems.filter { it.matched }
        if (state.dedupSeller) {
            val seen = mutableSetOf<String>()
            list = list.filter {
                val k = if (isValidSellerKey(it.sellerId)) it.sellerId else if (isValidSellerKey(it.sellerNick)) it.sellerNick else ""
                if (k.isEmpty()) true else seen.add(k)
            }
        }
        return when (state.sortOption) {
            SortOption.DEFAULT -> list.reversed()
            SortOption.PRICE_ASC -> list.sortedBy { it.price ?: Double.MAX_VALUE }
            SortOption.PRICE_DESC -> list.sortedByDescending { it.price ?: -1.0 }
            SortOption.WANT_ASC -> list.sortedBy { it.wantCount ?: Int.MAX_VALUE }
            SortOption.WANT_DESC -> list.sortedByDescending { it.wantCount ?: -1 }
        }
    }

    fun getDroppedItems(): List<CapturedItem> {
        return capturedItems.filter { !it.matched }.reversed()
    }

    fun loadDemoSamples() {
        val samples = listOf(
            buildCapturedItem(
                itemId = "9001020",
                title = "荣耀winRT，在保，白色，",
                price = 2499.0,
                wantCount = 12,
                area = "浙江杭州",
                sellerNick = "杭州个人出",
                sellerId = "seller_winrt",
                tags = "包邮 在保 个人闲置",
                freeShip = true,
                proSeller = false,
                hasMarketPrice = false,
                isExplicitPersonal = true,
                sellerSignals = "personal",
                rawMetaSnapshot = "{\"demo\":\"personal\"}",
                isAd = false
            ),
            buildCapturedItem(
                itemId = "9001021",
                title = "品牌 特卖 荣耀win r",
                price = 3021.32,
                wantCount = 1,
                area = "山东",
                sellerNick = "严选数码店",
                sellerId = "seller_jishi_demo",
                tags = "严选二手 包邮 假货包赔",
                freeShip = true,
                proSeller = true,
                hasMarketPrice = false,
                isExplicitPersonal = false,
                sellerSignals = "tag:品牌特卖|tag:假货包赔",
                rawMetaSnapshot = "{\"demo\":\"brand_sale\"}",
                isAd = false
            ),
            buildCapturedItem(
                itemId = "9001022",
                title = "荣耀power2 12+512",
                price = 2280.0,
                wantCount = 38,
                area = "湖北",
                sellerNick = "湖北玩家",
                sellerId = "seller_power2",
                tags = "验货宝 包邮 描述不符包邮退 市场价2699元",
                freeShip = true,
                proSeller = false,
                hasMarketPrice = true,
                isExplicitPersonal = false,
                sellerSignals = "",
                rawMetaSnapshot = "{\"demo\":\"power2_personal\"}",
                isAd = false
            ),
            buildCapturedItem(
                itemId = "9001012",
                title = "99新 小米15 Pro 16+512 仅拆封自用 无暗病无进水 杭州面交",
                price = 3780.0,
                wantCount = 41,
                area = "浙江杭州",
                sellerNick = "西湖个人闲置",
                sellerId = "seller_xh_mi15",
                tags = "包邮 99新 官方回收补贴 个人闲置",
                freeShip = true,
                proSeller = false,
                hasMarketPrice = false,
                isExplicitPersonal = true,
                sellerSignals = "personal",
                rawMetaSnapshot = "{\"demo\":\"personal\"}",
                isAd = false
            ),
            buildCapturedItem(
                itemId = "9001013",
                title = "95新 iPhone 16 Pro Max 256G 沙漠钛金 电池99% 国行在保",
                price = 7850.0,
                wantCount = 62,
                area = "广东广州",
                sellerNick = "天河果粉出",
                sellerId = "seller_ip16pm",
                tags = "包邮 95新 验货宝 鱼小铺",
                freeShip = true,
                proSeller = true,
                hasMarketPrice = false,
                isExplicitPersonal = false,
                sellerSignals = "tag:鱼小铺",
                rawMetaSnapshot = "{\"demo\":\"yxp\"}",
                isAd = false
            ),
            buildCapturedItem(
                itemId = "9001009",
                title = "95新 一加13 24+1TB 素皮后壳 轻微使用痕迹",
                price = 4250.0,
                wantCount = 19,
                area = "广东深圳",
                sellerNick = "深圳个人数码",
                sellerId = "seller_op13",
                tags = "包邮 95新",
                freeShip = true,
                proSeller = false,
                hasMarketPrice = false,
                isExplicitPersonal = false,
                sellerSignals = "",
                rawMetaSnapshot = "{\"demo\":\"unknown\"}",
                isAd = false
            ),
            buildCapturedItem(
                itemId = "9001003",
                title = "高价回收 华为 Mate 70 Pro 小米15 Pro 上门回收",
                price = 100.0,
                wantCount = 2,
                area = "广东深圳",
                sellerNick = "华强北回收中心",
                sellerId = "seller_recycle",
                tags = "回收",
                freeShip = false,
                proSeller = true,
                hasMarketPrice = false,
                isExplicitPersonal = false,
                sellerSignals = "tag:回收",
                rawMetaSnapshot = "{\"demo\":\"recycle\"}",
                isAd = false
            )
        )
        recordBatch(samples, isFreshSearch = true)
        logDiag("已载入 ${samples.size} 条本地演示样本（含集市与鱼小铺样本）")
    }
}
