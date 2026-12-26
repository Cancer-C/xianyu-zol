package com.sable.xianyuzol.xposed.model

import org.json.JSONArray
import org.json.JSONObject

enum class MatchLogic {
    OR, AND
}

enum class SortOption(val label: String) {
    DEFAULT("默认顺序"),
    PRICE_ASC("价格从低到高"),
    PRICE_DESC("价格从高到低"),
    WANT_ASC("想要升序(捡漏)"),
    WANT_DESC("想要降序(热门)")
}

enum class DisplayMode(val label: String) {
    PIN_MATCHED("置顶命中(不断流)"),
    HIDE_ALL("严格隐藏"),
    MARK_ONLY("仅标注不隐藏")
}

data class PriceRangeOption(
    val label: String,
    val min: Double?,
    val max: Double?
)

data class FilterOptionItem(
    val label: String,
    val pattern: String
)

data class FilterDimension(
    val id: String,
    val label: String,
    val group: String = "core",
    val defaultLogic: MatchLogic = MatchLogic.OR,
    val options: List<FilterOptionItem>
)

data class CategoryPreset(
    val id: String,
    val name: String,
    val priceRanges: List<PriceRangeOption>,
    val dimensions: List<FilterDimension>
)

data class JunkRule(
    val id: String,
    val label: String,
    val pattern: String
)

object PresetCatalog {
    val junkRules: List<JunkRule> = listOf(
        JunkRule("wanted", "屏蔽求购/回收", "求购|收一台|高价收|上门回收|上门收|专业回收|长期回收|收购"),
        JunkRule("rent", "屏蔽出租/租赁", "出租|租赁|日租|月租|免押金租|仅租"),
        JunkRule("deposit", "屏蔽定金/引流", "仅定金|定金链接|订金链接|补差价|勿拍|私信改价|加微信|加微|加V|看主页联系"),
        JunkRule("broken", "屏蔽坏件/维修", "尸体|坏件|故障机|不开机|进水|零件机|配件机|仅维修|修不好|报废|暗病|锁机|ID锁|监管锁|物主锁|激活锁|网络锁|ID有锁|有锁机"),
        JunkRule("accessory", "屏蔽纯空盒/膜壳", "空盒|空箱|仅盒|单卖盒|只要盒|仅售空盒|仅说明书|手机模型|展示机|机模|仅手机壳|仅保护壳|仅钢化膜|单卖保护壳|单卖充电线|只卖支架|包装盒|说明书|模型|手机壳|保护壳|钢化膜|贴纸|充电线|支架|散热器|键盘膜")
    )

    val presets: List<CategoryPreset> = listOf(
        CategoryPreset(
            id = "phone",
            name = "手机 / 平板",
            priceRanges = listOf(
                PriceRangeOption("1999元以下", 0.0, 1999.0),
                PriceRangeOption("2000-4599元", 2000.0, 4599.0),
                PriceRangeOption("4600-7599元", 4600.0, 7599.0),
                PriceRangeOption("7600元以上", 7600.0, null)
            ),
            dimensions = listOf(
            FilterDimension(
                id = "condition",
                label = "成色等级（几几成新）",
                group = "core",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("全新未拆封", "全新未拆封|未拆封|未开封|未激活|原封|全新未激活"),
                    FilterOptionItem("仅拆封/准新", "仅拆封|拆封未用|充新|几乎全新|准新|开箱未用|拆封激活未使用"),
                    FilterOptionItem("99新", "99\\s*新|9\\.9\\s*成?新|九九新|99\\s*成新"),
                    FilterOptionItem("98新", "98\\s*新|9\\.8\\s*成?新|9\\.8\\s*新|九八新|98\\s*成新"),
                    FilterOptionItem("95新", "95\\s*新|9\\.5\\s*成?新|9\\.5\\s*新|九五新|95\\s*成新|轻微使用痕迹"),
                    FilterOptionItem("9成新", "(?<![0-9.])9(?:0)?\\s*成?新|九成新|细微划痕|小划痕|轻微磕碰"),
                    FilterOptionItem("85新", "85\\s*新|8\\.5\\s*成?新|8\\.5\\s*新|八五新|85\\s*成新"),
                    FilterOptionItem("8成新", "(?<![0-9.])8(?:0)?\\s*成?新|八成新|明显划痕|明显磕碰|伊拉克成色"),
                    FilterOptionItem("7成新及以下", "(?<![0-9.])[3-7](?:0)?\\s*成?新|七成新|六成新|五成新|战损|伊拉克战损|大磕碰|严重划痕")
                )
            ),
            FilterDimension(
                id = "brand",
                label = "手机品牌",
                group = "core",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("华为", "华为|(?<![a-zA-Z0-9])Huawei(?![a-zA-Z0-9])|(?<![a-zA-Z0-9])Mate\\s*(?:[4-9]0|X\\d)|(?<![a-zA-Z0-9])Pura\\s*\\d+|(?<![a-zA-Z0-9])P(?:30|40|50|60|70)(?![a-zA-Z0-9])|(?<![a-zA-Z0-9])Nova\\s*\\d+|畅享\\s*\\d*"),
                    FilterOptionItem("vivo", "(?<![a-zA-Z0-9])vivo(?![a-zA-Z0-9])|(?<![a-zA-Z0-9])X(?:70|80|90|100|200|300)(?:\\s*(?:Pro|Ultra|s|mini))?(?![0-9])|(?<![a-zA-Z0-9])X\\s*(?:Fold|Flip)\\s*\\d*|(?<![a-zA-Z0-9])vivo\\s*[SY]\\d{2,3}"),
                    FilterOptionItem("OPPO", "(?<![a-zA-Z0-9])OPPO(?![a-zA-Z0-9])|(?<![a-zA-Z0-9])Find\\s*[XN]\\d*|(?<![a-zA-Z0-9])Reno\\s*\\d+"),
                    FilterOptionItem("苹果", "苹果|(?<![a-zA-Z0-9])iPhone(?![a-zA-Z0-9])|(?<![a-zA-Z0-9])iPad(?![a-zA-Z0-9])|(?<![a-zA-Z0-9])Apple(?![a-zA-Z0-9])"),
                    FilterOptionItem("三星", "三星|(?<![a-zA-Z0-9])Samsung(?![a-zA-Z0-9])|(?<![a-zA-Z0-9])Galaxy(?![a-zA-Z0-9])|(?<![a-zA-Z0-9])S2[0-6]\\s*(?:Ultra|Plus|\\+|FE)?(?![a-zA-Z0-9])|(?<![a-zA-Z0-9])Z\\s*(?:Fold|Flip)\\s*\\d*"),
                    FilterOptionItem("荣耀", "荣耀|(?<![a-zA-Z0-9])Honor(?![a-zA-Z0-9])|(?<![a-zA-Z0-9])Magic\\s*\\d+|(?<![a-zA-Z0-9])WIN\\s*RT(?![a-zA-Z0-9])|(?<![a-zA-Z0-9])Power\\s*2(?![a-zA-Z0-9])"),
                    FilterOptionItem("iQOO", "(?<![a-zA-Z0-9])iQOO(?![a-zA-Z0-9])|(?<![a-zA-Z0-9])iQOO\\s*(?:Neo|Z)\\s*\\d+|(?<!GT\\s)(?<![a-zA-Z0-9])Neo\\s*(?:[789]|10|11)(?![0-9])"),
                    FilterOptionItem("小米", "小米|(?<![a-zA-Z0-9])Xiaomi(?![a-zA-Z0-9])|(?<![a-zA-Z0-9])MIUI(?![a-zA-Z0-9])|(?<![a-zA-Z0-9])Mi\\s*1[0-7](?![0-9])|(?<![a-zA-Z0-9])MIX\\s*(?:Fold|Flip|\\d)|(?<![a-zA-Z0-9])Civi\\s*\\d*"),
                    FilterOptionItem("一加", "一加|(?<![a-zA-Z0-9])OnePlus(?![a-zA-Z0-9])|(?<![a-zA-Z0-9])Ace\\s*[2-6](?:\\s*(?:Pro|V|竞速版))?(?![0-9])"),
                    FilterOptionItem("魅族", "魅族|(?<![a-zA-Z0-9])Meizu(?![a-zA-Z0-9])|魅族\\s*2[01]"),
                    FilterOptionItem("真我", "真我|(?<![a-zA-Z0-9])realme(?![a-zA-Z0-9])|(?<![a-zA-Z0-9])GT\\s*Neo\\s*\\d*|(?<![a-zA-Z0-9])GT\\s*[5-9](?:\\s*Pro)?(?![0-9])"),
                    FilterOptionItem("努比亚", "努比亚|(?<![a-zA-Z0-9])nubia(?![a-zA-Z0-9])|红魔|努比亚\\s*Z\\d{2}"),
                    FilterOptionItem("红米", "红米|(?<![a-zA-Z0-9])Redmi(?![a-zA-Z0-9])|(?<![a-zA-Z0-9])K[4-9]0(?:\\s*(?:Pro|Ultra|E|至尊版))?(?![0-9])|(?<![a-zA-Z0-9])Turbo\\s*[3-6](?:\\s*(?:Pro|Max))?(?![0-9])|(?<![a-zA-Z0-9])Redmi\\s*Note\\s*\\d+"),
                    FilterOptionItem("星芒", "星芒"),
                    FilterOptionItem("Moto", "(?<![a-zA-Z0-9])Moto(?![a-zA-Z0-9])|摩托罗拉|(?<![a-zA-Z0-9])Motorola(?![a-zA-Z0-9])|(?<![a-zA-Z0-9])razr(?![a-zA-Z0-9])"),
                    FilterOptionItem("酷派", "酷派|(?<![a-zA-Z0-9])Coolpad(?![a-zA-Z0-9])"),
                    FilterOptionItem("中兴", "中兴|(?<![a-zA-Z0-9])ZTE(?![a-zA-Z0-9])|(?<![a-zA-Z0-9])Axon\\s*\\d*"),
                    FilterOptionItem("联想", "联想|(?<![a-zA-Z0-9])Lenovo(?![a-zA-Z0-9])|拯救者手机")
                )
            ),
            FilterDimension(
                id = "release_year",
                label = "上市日期",
                group = "core",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("2026年", "2026\\s*年?"),
                    FilterOptionItem("2025年", "2025\\s*年?"),
                    FilterOptionItem("2024年", "2024\\s*年?"),
                    FilterOptionItem("2023年", "2023\\s*年?"),
                    FilterOptionItem("2022年", "2022\\s*年?"),
                    FilterOptionItem("2021年", "2021\\s*年?"),
                    FilterOptionItem("2020年及以下", "(?:2020|201[0-9])\\s*年?")
                )
            ),
            FilterDimension(
                id = "rom",
                label = "ROM容量",
                group = "core",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("2TB", "(?<![0-9.])2\\s*T(?:B)?(?![a-zA-Z])"),
                    FilterOptionItem("1TB", "(?<![0-9.])1\\s*T(?:B)?(?![a-zA-Z])|1024\\s*G"),
                    FilterOptionItem("512GB", "(?<![0-9])512\\s*G(?:B)?(?![a-zA-Z])|(?<![0-9])(?:8|12|16|18|24)\\+\\s*512(?![0-9])"),
                    FilterOptionItem("256GB", "(?<![0-9])256\\s*G(?:B)?(?![a-zA-Z])|(?<![0-9])(?:6|8|12|16|18|24)\\+\\s*256(?![0-9])"),
                    FilterOptionItem("128GB", "(?<![0-9])128\\s*G(?:B)?(?![a-zA-Z])|(?<![0-9])(?:4|6|8|12|16)\\+\\s*128(?![0-9])"),
                    FilterOptionItem("64GB及以下", "(?<![0-9])(?:32|64)\\s*G(?:B)?(?![a-zA-Z])|(?<![0-9])(?:2|3|4|6|8)\\+\\s*(?:32|64)(?![0-9])|(?<![0-9])16\\s*G(?:B)?\\s*(?:ROM|存储|版)")
                )
            ),
            FilterDimension(
                id = "ram",
                label = "RAM容量",
                group = "core",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("24GB", "(?<![0-9])24\\s*(?:G(?:B)?(?![a-zA-Z])|\\+(?=\\s*(?:128|256|512|1024|[12]\\s*T)))"),
                    FilterOptionItem("18GB", "(?<![0-9])18\\s*(?:G(?:B)?(?![a-zA-Z])|\\+(?=\\s*(?:128|256|512|1024|[12]\\s*T)))"),
                    FilterOptionItem("16GB", "(?<![0-9])16\\s*(?:G(?:B)?(?![a-zA-Z])|\\+(?=\\s*(?:128|256|512|1024|[12]\\s*T)))"),
                    FilterOptionItem("12GB", "(?<![0-9])12\\s*(?:G(?:B)?(?![a-zA-Z])|\\+(?=\\s*(?:128|256|512|1024|[12]\\s*T)))"),
                    FilterOptionItem("10GB", "(?<![0-9])10\\s*(?:G(?:B)?(?![a-zA-Z])|\\+(?=\\s*(?:128|256|512|1024|[12]\\s*T)))"),
                    FilterOptionItem("8GB", "(?<![0-9])8\\s*(?:G(?:B)?(?![a-zA-Z])|\\+(?=\\s*(?:64|128|256|512|1024|[12]\\s*T)))"),
                    FilterOptionItem("6GB及以下", "(?<![0-9])(?:2|3|4|6)\\s*(?:G(?:B)?(?![a-zA-Z])|\\+(?=\\s*(?:16|32|64|128|256)))")
                )
            ),
            FilterDimension(
                id = "cpu",
                label = "CPU型号",
                group = "core",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("高通CPU", "高通|骁龙|Snapdragon"),
                    FilterOptionItem("骁龙8 Elite Gen6", "骁龙\\s*8\\s*Elite\\s*Gen\\s*6|8\\s*Elite\\s*Gen\\s*6"),
                    FilterOptionItem("骁龙8 Gen5", "骁龙\\s*8\\s*Gen\\s*5|8\\s*Gen\\s*5"),
                    FilterOptionItem("高通 骁龙8S Gen4", "骁龙\\s*8s\\s*Gen\\s*4|8s\\s*Gen\\s*4"),
                    FilterOptionItem("骁龙 8 Elite Gen5", "骁龙\\s*8\\s*Elite\\s*Gen\\s*5|8\\s*Elite\\s*Gen\\s*5"),
                    FilterOptionItem("骁龙 8 Elite", "(?:骁龙\\s*8\\s*Elite|8\\s*Elite|骁龙8至尊版)(?!\\s*Gen)"),
                    FilterOptionItem("骁龙8S Gen3", "骁龙\\s*8s\\s*Gen\\s*3|8s\\s*Gen\\s*3"),
                    FilterOptionItem("骁龙8 Gen3", "骁龙\\s*8\\s*Gen\\s*3|8\\s*Gen\\s*3"),
                    FilterOptionItem("骁龙8 Gen2", "骁龙\\s*8\\s*Gen\\s*2|8\\s*Gen\\s*2"),
                    FilterOptionItem("骁龙8+ Gen1", "骁龙\\s*8\\+\\s*(?:Gen\\s*1)?|8\\+\\s*Gen\\s*1"),
                    FilterOptionItem("骁龙8 Gen1", "骁龙\\s*8\\s*Gen\\s*1|8\\s*Gen\\s*1"),
                    FilterOptionItem("骁龙888 Plus", "888\\s*(?:Plus|\\+)"),
                    FilterOptionItem("骁龙888", "(?<![0-9])888(?!\\s*(?:Plus|\\+))"),
                    FilterOptionItem("骁龙870", "(?<![0-9])870(?![0-9])"),
                    FilterOptionItem("骁龙865 Plus", "865\\s*(?:Plus|\\+)"),
                    FilterOptionItem("骁龙7 Gen4", "骁龙\\s*7\\s*Gen\\s*4|7\\s*Gen\\s*4"),
                    FilterOptionItem("骁龙7 Gen1", "骁龙\\s*7\\s*Gen\\s*1|7\\s*Gen\\s*1"),
                    FilterOptionItem("骁龙7 Gen3", "骁龙\\s*7\\s*Gen\\s*3|7\\s*Gen\\s*3"),
                    FilterOptionItem("天玑9400/9500", "天玑\\s*9[45]00s?"),
                    FilterOptionItem("天玑8500", "天玑\\s*8500(?:\\s*Elite)?"),
                    FilterOptionItem("天玑9300/9200", "天玑\\s*9[23]00"),
                    FilterOptionItem("麒麟9010/9020", "麒麟\\s*90[12]0"),
                    FilterOptionItem("麒麟9000系", "麒麟\\s*9000"),
                    FilterOptionItem("苹果A19/A18", "\\bA1[89]\\s*(?:Pro)?\\b"),
                    FilterOptionItem("苹果A17/A16", "\\bA1[67]\\s*(?:Pro|Bionic)?\\b"),
                    FilterOptionItem("苹果A15及以下", "\\bA1[0-5]\\b")
                )
            ),
            FilterDimension(
                id = "version",
                label = "版本/网络(闲鱼常用)",
                group = "core",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("国行", "国行|双卡"),
                    FilterOptionItem("港版/澳版", "港版|澳版|港行"),
                    FilterOptionItem("美版/日版/卡贴", "美版|日版|韩版|欧版|卡贴|有锁|eSIM"),
                    FilterOptionItem("无锁/全网通", "无锁|全网通")
                )
            ),
            FilterDimension(
                id = "battery_health",
                label = "电池健康与维修(闲鱼常用)",
                group = "core",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("电池90%+", "电池\\s*(?:9\\d|100)|健康\\s*(?:9\\d|100)|效率\\s*(?:9\\d|100)"),
                    FilterOptionItem("全原无拆修", "纯原|全原|无拆|无修|气密|未修|未拆(?!封)"),
                    FilterOptionItem("在保/AC+", "在保|保修|AC\\+|AppleCare|碎屏险"),
                    FilterOptionItem("屏幕问题(留意)", "换屏|国产屏|绿线|烧屏|老化|亮点|黑斑|漏液|压屏")
                )
            ),
            FilterDimension(
                id = "scene",
                label = "使用场景",
                group = "core",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("拍照", "拍照|影像|人像|长焦|哈苏|蔡司|徕卡"),
                    FilterOptionItem("游戏", "游戏|电竞|肩键|散热|吃鸡|王者"),
                    FilterOptionItem("AI", "\\bAI\\b|大模型|人工智能"),
                    FilterOptionItem("送长辈", "长辈|老人|老年机|爸妈|大字|大音量"),
                    FilterOptionItem("快充", "快充|闪充|超级快充|秒充"),
                    FilterOptionItem("曲屏", "曲屏|曲面屏|微曲"),
                    FilterOptionItem("折叠屏", "折叠屏|折叠|大折叠|小折叠|Fold|Flip"),
                    FilterOptionItem("5G", "(?<![0-9])5G(?![a-zA-Z])"),
                    FilterOptionItem("4G", "(?<![0-9])4G(?![a-zA-Z])"),
                    FilterOptionItem("商务", "商务|办公|卫星通话"),
                    FilterOptionItem("音乐", "音乐|HiFi|杜比全景声|双扬声器"),
                    FilterOptionItem("三防", "三防|防水|防尘|抗摔|IP6[789]")
                )
            ),
            FilterDimension(
                id = "rear_cam",
                label = "后置摄像头",
                group = "hardware",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("2亿像素及以上", "2亿|二亿|200MP|20000万"),
                    FilterOptionItem("1.6亿像素", "1\\.6亿|160MP"),
                    FilterOptionItem("1亿像素", "(?<![0-9.])1亿|一亿|108MP|100MP"),
                    FilterOptionItem("6400万像素", "6400万|64MP"),
                    FilterOptionItem("5000万像素", "5000万|50MP"),
                    FilterOptionItem("4800万像素", "4800万|48MP"),
                    FilterOptionItem("4000万像素以下", "(?<!前置)(?<!前置 )(?:1200|1600|2000|3200|4000)万|(?:12|16|20|32|40)MP")
                )
            ),
            FilterDimension(
                id = "front_cam",
                label = "前置摄像头",
                group = "hardware",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("4400万像素以上", "前置.*(?:4[4-9]|5\\d|6\\d)00万|(?:5000|6000)万前置"),
                    FilterOptionItem("4000万像素", "前置.*4000万|4000万.*前置"),
                    FilterOptionItem("3200万像素", "前置.*3200万|3200万.*前置"),
                    FilterOptionItem("2400万像素", "前置.*2400万|2400万.*前置"),
                    FilterOptionItem("2000万像素", "前置.*2000万|2000万.*前置"),
                    FilterOptionItem("1600万像素及以下", "前置.*(?:800|1200|1300|1600)万|(?:800|1200|1300|1600)万.*前置")
                )
            ),
            FilterDimension(
                id = "battery_mah",
                label = "电池容量",
                group = "hardware",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("8000mAh以上", "(?:[89]\\d{3}|1\\d{4})\\s*mAh|8000mAh以上"),
                    FilterOptionItem("6000-8000mAh", "(?:[67]\\d{3})\\s*mAh|6000-8000mAh"),
                    FilterOptionItem("5500-6000mAh", "5[5-9]\\d{2}\\s*mAh|5500-6000mAh"),
                    FilterOptionItem("5000-5500mAh", "5[0-4]\\d{2}\\s*mAh|5000-5500mAh"),
                    FilterOptionItem("4500-5000mAh", "4[5-9]\\d{2}\\s*mAh|4500-5000mAh"),
                    FilterOptionItem("4000-4500mAh", "4[0-4]\\d{2}\\s*mAh|4000-4500mAh"),
                    FilterOptionItem("4000mAh及以下", "(?:[1-3]\\d{3})\\s*mAh|4000mAh及以下")
                )
            ),
            FilterDimension(
                id = "screen_type",
                label = "屏幕类型",
                group = "hardware",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("直面屏", "直面屏|直屏"),
                    FilterOptionItem("曲面屏", "曲面屏|曲屏|微曲屏|等深微曲"),
                    FilterOptionItem("折叠屏", "折叠屏|内屏|外屏|Fold|Flip")
                )
            ),
            FilterDimension(
                id = "refresh_rate",
                label = "屏幕刷新率",
                group = "hardware",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("185Hz", "185\\s*Hz"),
                    FilterOptionItem("165Hz", "165\\s*Hz"),
                    FilterOptionItem("144Hz", "144\\s*Hz"),
                    FilterOptionItem("120Hz", "120\\s*Hz"),
                    FilterOptionItem("90Hz及以下", "(?:60|90)\\s*Hz|90Hz及以下")
                )
            ),
            FilterDimension(
                id = "resolution",
                label = "分辨率",
                group = "hardware",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("4K", "(?<![0-9])4K(?![a-zA-Z])|3840x"),
                    FilterOptionItem("2K", "(?<![0-9])2K(?![a-zA-Z])|1\\.5K|3200x|3168x|2800x"),
                    FilterOptionItem("1080p", "1080[pP]|FHD\\+|2400x|2340x"),
                    FilterOptionItem("720p", "720[pP]|HD\\+")
                )
            ),
            FilterDimension(
                id = "screen_size",
                label = "屏幕尺寸",
                group = "hardware",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("7英寸以上", "(?<![0-9.])[7-9](?:\\.\\d+)?\\s*(?:英寸|寸)"),
                    FilterOptionItem("6.5-6.9英寸", "(?<![0-9.])6\\.[5-9]\\d?\\s*(?:英寸|寸)"),
                    FilterOptionItem("6.0-6.4英寸", "(?<![0-9.])6\\.[0-4]\\d?\\s*(?:英寸|寸)"),
                    FilterOptionItem("5.6-5.9英寸", "(?<![0-9.])5\\.[6-9]\\d?\\s*(?:英寸|寸)"),
                    FilterOptionItem("5.5英寸及以下", "(?<![0-9.])(?:[34]\\.\\d+|5\\.[0-5])\\s*(?:英寸|寸)")
                )
            ),
            FilterDimension(
                id = "screen_material",
                label = "屏幕材质",
                group = "hardware",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("AMOLED", "AMOLED"),
                    FilterOptionItem("OLED", "(?<!AM)OLED"),
                    FilterOptionItem("LCD", "\\bLCD\\b"),
                    FilterOptionItem("IPS", "\\bIPS\\b"),
                    FilterOptionItem("TFT", "\\bTFT\\b"),
                    FilterOptionItem("LTPO", "LTPO")
                )
            ),
            FilterDimension(
                id = "wired_charge",
                label = "有线充电",
                group = "hardware",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("20w-40w", "(?<![0-9])(?:2\\d|3\\d|40)\\s*[Ww](?![a-zA-Z])"),
                    FilterOptionItem("41w-60w", "(?<![0-9])(?:4[1-9]|5\\d|60)\\s*[Ww](?![a-zA-Z])"),
                    FilterOptionItem("61w-100w", "(?<![0-9])(?:6[1-9]|[789]\\d|100)\\s*[Ww](?![a-zA-Z])"),
                    FilterOptionItem("101w-150w", "(?<![0-9])(?:10[1-9]|1[1-4]\\d|150)\\s*[Ww](?![a-zA-Z])"),
                    FilterOptionItem("151w-200w", "(?<![0-9])(?:15[1-9]|1[6-9]\\d|200)\\s*[Ww](?![a-zA-Z])"),
                    FilterOptionItem("200w以上", "(?<![0-9])(?:20[1-9]|2[1-9]\\d|3\\d\\d)\\s*[Ww](?![a-zA-Z])")
                )
            ),
            FilterDimension(
                id = "wireless_charge",
                label = "无线充电",
                group = "hardware",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("支持", "无线充|无线快充|MagSafe|Qi")
                )
            ),
            FilterDimension(
                id = "fingerprint",
                label = "指纹识别",
                group = "hardware",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("屏幕指纹", "屏幕指纹|屏下指纹|超声波指纹|短焦指纹|光学指纹"),
                    FilterOptionItem("侧面指纹", "侧面指纹|侧边指纹"),
                    FilterOptionItem("后置指纹", "后置指纹|背部指纹"),
                    FilterOptionItem("前置指纹", "前置指纹|正面指纹|Home键指纹")
                )
            ),
            FilterDimension(
                id = "face_unlock",
                label = "面部识别",
                group = "hardware",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("支持", "面部识别|人脸识别|Face\\s*ID|3D结构光")
                )
            ),
            FilterDimension(
                id = "ram_type",
                label = "RAM存储类型",
                group = "hardware",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("LPDDR5X", "LPDDR\\s*5X"),
                    FilterOptionItem("LPDDR5", "LPDDR\\s*5(?!X)"),
                    FilterOptionItem("LPDDR4X", "LPDDR\\s*4X?")
                )
            ),
            FilterDimension(
                id = "rom_type",
                label = "ROM存储类型",
                group = "hardware",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("UFS 4.0", "UFS\\s*4\\.?0|UFS\\s*4\\.?1"),
                    FilterOptionItem("UFS 3.1", "UFS\\s*3\\.1"),
                    FilterOptionItem("UFS 3.0", "UFS\\s*3\\.0"),
                    FilterOptionItem("UFS 2.2", "UFS\\s*2\\.2"),
                    FilterOptionItem("UFS 2.1", "UFS\\s*2\\.1")
                )
            ),
            FilterDimension(
                id = "os_kernel",
                label = "出厂系统内核",
                group = "hardware",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("HarmonyOS", "HarmonyOS|鸿蒙"),
                    FilterOptionItem("安卓Android", "安卓|Android|澎湃OS|OriginOS|ColorOS|MagicOS"),
                    FilterOptionItem("安卓13", "安卓\\s*13|Android\\s*13"),
                    FilterOptionItem("安卓12", "安卓\\s*12|Android\\s*12"),
                    FilterOptionItem("安卓11及以下", "安卓\\s*(?:11|10|9|8)|Android\\s*(?:11|10|9|8)"),
                    FilterOptionItem("苹果iOS", "\\biOS\\b"),
                    FilterOptionItem("iOS15", "iOS\\s*15"),
                    FilterOptionItem("iOS14", "iOS\\s*14"),
                    FilterOptionItem("iOS13及以下", "iOS\\s*(?:13|12|11|10)"),
                    FilterOptionItem("其它系统", "其它系统|其它|Symbian|Windows\\s*Phone|黑莓")
                )
            ),
            FilterDimension(
                id = "cpu_cores",
                label = "CPU核心数",
                group = "hardware",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("十核", "十核|10核"),
                    FilterOptionItem("八核", "八核|8核"),
                    FilterOptionItem("六核及以下", "六核|6核|四核|4核|双核")
                )
            ),
            FilterDimension(
                id = "sd_card",
                label = "存储卡",
                group = "hardware",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("支持容量扩展", "支持(?:容量)?扩展|TF卡|SD卡|NM卡|存储卡"),
                    FilterOptionItem("不支持容量扩展", "不支持(?:容量)?扩展")
                )
            ),
            FilterDimension(
                id = "speaker",
                label = "扬声器",
                group = "hardware",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("双扬声器", "双扬声器|双扬|立体声")
                )
            ),
            FilterDimension(
                id = "cam_count",
                label = "摄像头总数",
                group = "hardware",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("六摄像头", "六摄|6摄|六摄像头"),
                    FilterOptionItem("五摄像头", "五摄|5摄|五摄像头"),
                    FilterOptionItem("四摄像头", "四摄|4摄|四摄像头"),
                    FilterOptionItem("三摄像头", "三摄|3摄|三摄像头")
                )
            ),
            FilterDimension(
                id = "flash",
                label = "闪光灯",
                group = "hardware",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("双色温闪光灯", "双色温闪光灯|双色温"),
                    FilterOptionItem("LED补光灯", "LED补光灯|闪光灯|补光灯")
                )
            ),
            FilterDimension(
                id = "ois_eis",
                label = "防抖功能",
                group = "hardware",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("光学防抖", "光学防抖|\\bOIS\\b"),
                    FilterOptionItem("电子防抖", "电子防抖|\\bEIS\\b")
                )
            ),
            FilterDimension(
                id = "screen_tech",
                label = "屏幕技术",
                group = "hardware",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("康宁大猩猩玻璃", "康宁|大猩猩玻璃|Victus|龙晶玻璃|昆仑玻璃|超瓷晶"),
                    FilterOptionItem("莱茵TUV低蓝光认证", "莱茵|TUV|低蓝光"),
                    FilterOptionItem("SGS护眼认证", "SGS|护眼认证"),
                    FilterOptionItem("DC调光", "DC调光|高频PWM|PWM调光"),
                    FilterOptionItem("支持杜比视界", "杜比视界|Dolby\\s*Vision")
                )
            ),
            FilterDimension(
                id = "hdr",
                label = "HDR技术",
                group = "hardware",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("支持HDR技术", "\\bHDR\\b|HDR10")
                )
            ),
            FilterDimension(
                id = "ppi",
                label = "像素密度",
                group = "detail",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("500ppi以上", "(?<![0-9])[5-9]\\d{2}\\s*ppi"),
                    FilterOptionItem("400ppi至500ppi", "(?<![0-9])(?:4\\d{2}|500)\\s*ppi"),
                    FilterOptionItem("350ppi至399ppi", "(?<![0-9])3[5-9]\\d\\s*ppi"),
                    FilterOptionItem("300ppi至349ppi", "(?<![0-9])3[0-4]\\d\\s*ppi"),
                    FilterOptionItem("300ppi以下", "(?<![0-9])[12]\\d{2}\\s*ppi")
                )
            ),
            FilterDimension(
                id = "thickness",
                label = "产品尺寸 厚度",
                group = "detail",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("7毫米以下", "(?<![0-9.])[456](?:\\.\\d+)?\\s*(?:mm|毫米)"),
                    FilterOptionItem("7-8毫米", "(?<![0-9.])7(?:\\.\\d+)?\\s*(?:mm|毫米)"),
                    FilterOptionItem("8-9毫米", "(?<![0-9.])8(?:\\.\\d+)?\\s*(?:mm|毫米)"),
                    FilterOptionItem("9毫米以上", "(?<![0-9.])(?:9(?:\\.\\d+)?|1\\d(?:\\.\\d+)?)\\s*(?:mm|毫米)")
                )
            ),
            FilterDimension(
                id = "weight",
                label = "重量",
                group = "detail",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("170g以下", "(?<![0-9.])1[0-6]\\d(?:\\.\\d+)?\\s*(?:(?-i:g)|克)(?![a-zA-Z])"),
                    FilterOptionItem("170g-180g", "(?<![0-9.])17\\d(?:\\.\\d+)?\\s*(?:(?-i:g)|克)(?![a-zA-Z])"),
                    FilterOptionItem("180g-190g", "(?<![0-9.])18\\d(?:\\.\\d+)?\\s*(?:(?-i:g)|克)(?![a-zA-Z])"),
                    FilterOptionItem("190g-200g", "(?<![0-9.])19\\d(?:\\.\\d+)?\\s*(?:(?-i:g)|克)(?![a-zA-Z])"),
                    FilterOptionItem("200g-210g", "(?<![0-9.])20\\d(?:\\.\\d+)?\\s*(?:(?-i:g)|克)(?![a-zA-Z])"),
                    FilterOptionItem("210g-220g", "(?<![0-9.])21\\d(?:\\.\\d+)?\\s*(?:(?-i:g)|克)(?![a-zA-Z])"),
                    FilterOptionItem("220g及以上", "(?<![0-9.])(?:2[2-9]\\d|3\\d{2})(?:\\.\\d+)?\\s*(?:(?-i:g)|克)(?![a-zA-Z])")
                )
            ),
            FilterDimension(
                id = "network",
                label = "网络类型",
                group = "detail",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("5G", "(?<![0-9])5G(?![a-zA-Z])"),
                    FilterOptionItem("4G", "(?<![0-9])4G(?![a-zA-Z])"),
                    FilterOptionItem("3G", "(?<![0-9])3G(?![a-zA-Z])")
                )
            ),
            FilterDimension(
                id = "wlan",
                label = "WLAN功能",
                group = "detail",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("WIFI6", "Wi-?Fi\\s*6"),
                    FilterOptionItem("WiFi7", "Wi-?Fi\\s*7")
                )
            ),
            FilterDimension(
                id = "bluetooth",
                label = "蓝牙",
                group = "detail",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("支持蓝牙", "蓝牙|Bluetooth")
                )
            ),
            FilterDimension(
                id = "nfc",
                label = "NFC",
                group = "detail",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("支持NFC", "(?<![a-zA-Z])NFC(?![a-zA-Z])|门禁卡|公交卡")
                )
            ),
            FilterDimension(
                id = "ir",
                label = "红外功能",
                group = "detail",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("红外遥控", "红外|万能遥控")
                )
            ),
            FilterDimension(
                id = "gps",
                label = "定位导航",
                group = "detail",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("GLONASS导航", "GLONASS|格洛纳斯"),
                    FilterOptionItem("GPS导航", "(?<![a-zA-Z])GPS(?![a-zA-Z])|双频GPS"),
                    FilterOptionItem("A-GPS技术", "A-?GPS"),
                    FilterOptionItem("北斗导航", "北斗|BeiDou")
                )
            ),
            FilterDimension(
                id = "ports",
                label = "机身接口",
                group = "detail",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("USB Type-C接口", "Type-?C|C口|USB-?C"),
                    FilterOptionItem("3.5mm耳机接口", "3\\.5\\s*mm|耳机孔|耳机接口"),
                    FilterOptionItem("Lightning接口", "Lightning|闪电接口"),
                    FilterOptionItem("Micro USB接口", "Micro\\s*USB")
                )
            ),
            FilterDimension(
                id = "sim_type",
                label = "SIM卡类型",
                group = "detail",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("双卡", "双卡|双待|双卡双待"),
                    FilterOptionItem("标准SIM卡", "标准\\s*SIM"),
                    FilterOptionItem("Micro SIM卡", "Micro\\s*SIM(?!/)"),
                    FilterOptionItem("Nano SIM卡", "(?<!/)Nano\\s*SIM"),
                    FilterOptionItem("Micro SIM卡/Nano SIM卡", "Micro\\s*SIM\\s*/\\s*Nano\\s*SIM")
                )
            ),
            FilterDimension(
                id = "gaming_btn",
                label = "游戏功能",
                group = "detail",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("游戏独立按键", "游戏独立按键|肩键|独立游戏键|压感按键")
                )
            ),
            FilterDimension(
                id = "ip_rating",
                label = "三防功能",
                group = "detail",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("IP68等级", "IP68|IP69"),
                    FilterOptionItem("IP67等级", "IP67"),
                    FilterOptionItem("IP53等级", "IP5[34]|IP64|IP65")
                )
            ),
            FilterDimension(
                id = "body_material",
                label = "机身材质",
                group = "detail",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("玻璃后壳", "玻璃后壳|玻璃背板|AG玻璃|磨砂玻璃"),
                    FilterOptionItem("塑料后壳", "塑料后壳|聚碳酸酯|塑胶"),
                    FilterOptionItem("素皮后壳", "素皮|皮革|科技纳米皮")
                )
            )
            )
        ),
        CategoryPreset(
            id = "general",
            name = "通用 / 数码综合",
            priceRanges = listOf(
                PriceRangeOption("0-200元", 0.0, 200.0),
                PriceRangeOption("200-500元", 200.0, 500.0),
                PriceRangeOption("500-1500元", 500.0, 1500.0),
                PriceRangeOption("1500-3000元", 1500.0, 3000.0),
                PriceRangeOption("3000-6000元", 3000.0, 6000.0),
                PriceRangeOption("6000元以上", 6000.0, null)
            ),
            dimensions = listOf(
            FilterDimension(
                id = "condition",
                label = "成色等级（几几成新）",
                group = "core",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("全新未拆封", "全新未拆封|未拆封|未开封|未激活|原封|全新未激活"),
                    FilterOptionItem("仅拆封/准新", "仅拆封|拆封未用|充新|几乎全新|准新|开箱未用|拆封激活未使用"),
                    FilterOptionItem("99新", "99\\s*新|9\\.9\\s*成?新|九九新|99\\s*成新"),
                    FilterOptionItem("98新", "98\\s*新|9\\.8\\s*成?新|9\\.8\\s*新|九八新|98\\s*成新"),
                    FilterOptionItem("95新", "95\\s*新|9\\.5\\s*成?新|9\\.5\\s*新|九五新|95\\s*成新|轻微使用痕迹"),
                    FilterOptionItem("9成新", "(?<![0-9.])9(?:0)?\\s*成?新|九成新|细微划痕|小划痕|轻微磕碰"),
                    FilterOptionItem("85新", "85\\s*新|8\\.5\\s*成?新|8\\.5\\s*新|八五新|85\\s*成新"),
                    FilterOptionItem("8成新", "(?<![0-9.])8(?:0)?\\s*成?新|八成新|明显划痕|明显磕碰|伊拉克成色"),
                    FilterOptionItem("7成新及以下", "(?<![0-9.])[3-7](?:0)?\\s*成?新|七成新|六成新|五成新|战损|伊拉克战损|大磕碰|严重划痕")
                )
            ),
            FilterDimension(
                id = "completeness",
                label = "包装与来源",
                group = "core",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("箱说全", "箱说全|原盒|包装齐全|三码合一"),
                    FilterOptionItem("有发票/在保", "发票|在保|保修|联保|质保|购机记录"),
                    FilterOptionItem("无拆无修", "无拆|无修|原装未拆|未修|纯原"),
                    FilterOptionItem("个人自用", "自用|一手|个人闲置|毕业出|换新出|吃灰")
                )
            ),
            FilterDimension(
                id = "trade",
                label = "交易偏好",
                group = "core",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("可小刀", "小刀|可刀|议价|面议"),
                    FilterOptionItem("支持自提", "自提|面交|当面"),
                    FilterOptionItem("验货宝", "验货宝|平台验机"),
                    FilterOptionItem("急出/降价", "急出|速出|跳楼|回血|亏本|新降价")
                )
            )
            )
        ),
        CategoryPreset(
            id = "laptop",
            name = "笔记本电脑",
            priceRanges = listOf(
                PriceRangeOption("2000元以下", 0.0, 2000.0),
                PriceRangeOption("2000-3500元", 2000.0, 3500.0),
                PriceRangeOption("3500-5000元", 3500.0, 5000.0),
                PriceRangeOption("5000-7500元", 5000.0, 7500.0),
                PriceRangeOption("7500-12000元", 7500.0, 12000.0),
                PriceRangeOption("12000元以上", 12000.0, null)
            ),
            dimensions = listOf(
            FilterDimension(
                id = "condition",
                label = "成色等级（几几成新）",
                group = "core",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("全新未拆封", "全新未拆封|未拆封|未开封|未激活|原封|全新未激活"),
                    FilterOptionItem("仅拆封/准新", "仅拆封|拆封未用|充新|几乎全新|准新|开箱未用|拆封激活未使用"),
                    FilterOptionItem("99新", "99\\s*新|9\\.9\\s*成?新|九九新|99\\s*成新"),
                    FilterOptionItem("98新", "98\\s*新|9\\.8\\s*成?新|9\\.8\\s*新|九八新|98\\s*成新"),
                    FilterOptionItem("95新", "95\\s*新|9\\.5\\s*成?新|9\\.5\\s*新|九五新|95\\s*成新|轻微使用痕迹"),
                    FilterOptionItem("9成新", "(?<![0-9.])9(?:0)?\\s*成?新|九成新|细微划痕|小划痕|轻微磕碰"),
                    FilterOptionItem("85新", "85\\s*新|8\\.5\\s*成?新|8\\.5\\s*新|八五新|85\\s*成新"),
                    FilterOptionItem("8成新", "(?<![0-9.])8(?:0)?\\s*成?新|八成新|明显划痕|明显磕碰|伊拉克成色"),
                    FilterOptionItem("7成新及以下", "(?<![0-9.])[3-7](?:0)?\\s*成?新|七成新|六成新|五成新|战损|伊拉克战损|大磕碰|严重划痕")
                )
            ),
            FilterDimension(
                id = "brand",
                label = "品牌",
                group = "core",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("联想/拯救者", "联想|拯救者|小新|ThinkPad|ThinkBook|Yoga|Y7000|Y9000|R7000|R9000"),
                    FilterOptionItem("苹果 MacBook", "苹果|MacBook|Mac|MBP|MBA"),
                    FilterOptionItem("华硕/ROG", "华硕|ROG|玩家国度|天选|灵耀|无畏|幻1[3456]"),
                    FilterOptionItem("惠普/暗影精灵", "惠普|暗影精灵|光影精灵|战66|战X|星Book"),
                    FilterOptionItem("戴尔/外星人", "戴尔|Dell|游匣|XPS|灵越|外星人|Alienware"),
                    FilterOptionItem("机械革命", "机械革命|蛟龙|极光|无界|耀世"),
                    FilterOptionItem("华为/荣耀", "华为|MateBook|荣耀|MagicBook"),
                    FilterOptionItem("小米/红米", "小米|RedmiBook|红米|Redmibook")
                )
            ),
            FilterDimension(
                id = "cpu",
                label = "处理器 CPU",
                group = "core",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("Intel Ultra", "Ultra\\s*[579]|酷睿\\s*Ultra|U[579]-?\\d{3}[HVU]?"),
                    FilterOptionItem("Intel i5", "\\bi5\\b|1[1234]\\d{2}0[HPU]|1240P|13500H|13420H"),
                    FilterOptionItem("Intel i7", "\\bi7\\b|1[1234][6789]00[HKX]|12700H|13700H|14700HX"),
                    FilterOptionItem("Intel i9", "\\bi9\\b|1[234]900[HKX]"),
                    FilterOptionItem("AMD R5/R7", "\\bR[57]\\b|锐龙[57]|5[68]00[HU]|6800H|7[678]4[05][HU]|8845H"),
                    FilterOptionItem("AMD R9", "\\bR9\\b|锐龙9|6900H|7945HX|8945H"),
                    FilterOptionItem("Apple M1/M2", "\\bM[12]\\s*(Pro|Max|Ultra)?\\b"),
                    FilterOptionItem("Apple M3/M4", "\\bM[34]\\s*(Pro|Max|Ultra)?\\b")
                )
            ),
            FilterDimension(
                id = "gpu",
                label = "显卡 GPU",
                group = "core",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("RTX 3050/3060", "3050|3060|3050Ti"),
                    FilterOptionItem("RTX 4050/4060", "4050|4060"),
                    FilterOptionItem("RTX 4070", "4070"),
                    FilterOptionItem("RTX 4080/4090", "4080|4090"),
                    FilterOptionItem("RTX 50系", "50[56789]0"),
                    FilterOptionItem("核显/集显/轻薄", "核显|集显|锐炬|780M|880M|Arc|轻薄本")
                )
            ),
            FilterDimension(
                id = "ram",
                label = "内存容量",
                group = "hardware",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("8GB", "(?<![0-9a-zA-Z])8\\s*(?:G|GB)(?![a-zA-Z])"),
                    FilterOptionItem("16GB", "(?<![0-9a-zA-Z])16\\s*(?:G|GB)(?![a-zA-Z])"),
                    FilterOptionItem("24GB", "(?<![0-9a-zA-Z])24\\s*(?:G|GB)(?![a-zA-Z])"),
                    FilterOptionItem("32GB", "(?<![0-9a-zA-Z])32\\s*(?:G|GB)(?![a-zA-Z])"),
                    FilterOptionItem("64GB+", "(?<![0-9a-zA-Z])(?:48|64|96|128)\\s*(?:G|GB)(?![a-zA-Z])")
                )
            ),
            FilterDimension(
                id = "storage",
                label = "硬盘容量",
                group = "hardware",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("256GB/512GB", "256\\s*G|512\\s*G|512GB"),
                    FilterOptionItem("1TB", "(?<![0-9.])1\\s*T(?:B)?(?![a-zA-Z])|1000G"),
                    FilterOptionItem("2TB+", "(?<![0-9.])[234]\\s*T(?:B)?(?![a-zA-Z])")
                )
            )
            )
        ),
        CategoryPreset(
            id = "gpu",
            name = "显卡 / DIY硬件",
            priceRanges = listOf(
                PriceRangeOption("1000元以下", 0.0, 1000.0),
                PriceRangeOption("1000-2000元", 1000.0, 2000.0),
                PriceRangeOption("2000-3500元", 2000.0, 3500.0),
                PriceRangeOption("3500-5500元", 3500.0, 5500.0),
                PriceRangeOption("5500-10000元", 5500.0, 10000.0),
                PriceRangeOption("10000元以上", 10000.0, null)
            ),
            dimensions = listOf(
            FilterDimension(
                id = "condition",
                label = "成色等级（几几成新）",
                group = "core",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("全新未拆封", "全新未拆封|未拆封|未开封|未激活|原封|全新未激活"),
                    FilterOptionItem("仅拆封/准新", "仅拆封|拆封未用|充新|几乎全新|准新|开箱未用|拆封激活未使用"),
                    FilterOptionItem("99新", "99\\s*新|9\\.9\\s*成?新|九九新|99\\s*成新"),
                    FilterOptionItem("98新", "98\\s*新|9\\.8\\s*成?新|9\\.8\\s*新|九八新|98\\s*成新"),
                    FilterOptionItem("95新", "95\\s*新|9\\.5\\s*成?新|9\\.5\\s*新|九五新|95\\s*成新|轻微使用痕迹"),
                    FilterOptionItem("9成新", "(?<![0-9.])9(?:0)?\\s*成?新|九成新|细微划痕|小划痕|轻微磕碰"),
                    FilterOptionItem("85新", "85\\s*新|8\\.5\\s*成?新|8\\.5\\s*新|八五新|85\\s*成新"),
                    FilterOptionItem("8成新", "(?<![0-9.])8(?:0)?\\s*成?新|八成新|明显划痕|明显磕碰|伊拉克成色"),
                    FilterOptionItem("7成新及以下", "(?<![0-9.])[3-7](?:0)?\\s*成?新|七成新|六成新|五成新|战损|伊拉克战损|大磕碰|严重划痕")
                )
            ),
            FilterDimension(
                id = "brand",
                label = "显卡品牌",
                group = "core",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("华硕/ROG", "华硕|ROG|猛禽|TUF|巨齿鲨|雪豹"),
                    FilterOptionItem("微星", "微星|魔龙|超龙|万图师"),
                    FilterOptionItem("技嘉", "技嘉|魔鹰|雪鹰|小雕|超级雕|风魔"),
                    FilterOptionItem("七彩虹", "七彩虹|火神|水神|AD|战斧|Ultra"),
                    FilterOptionItem("影驰/耕升/索泰", "影驰|金属大师|星曜|名人堂|耕升|索泰"),
                    FilterOptionItem("蓝宝石/讯景/撼讯", "蓝宝石|超白金|白金|讯景|撼讯|红魔")
                )
            ),
            FilterDimension(
                id = "vram",
                label = "显存容量",
                group = "core",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("8GB", "(?<![0-9a-zA-Z])8\\s*(?:G|GB)(?![a-zA-Z])"),
                    FilterOptionItem("12GB", "(?<![0-9a-zA-Z])12\\s*(?:G|GB)(?![a-zA-Z])"),
                    FilterOptionItem("16GB", "(?<![0-9a-zA-Z])16\\s*(?:G|GB)(?![a-zA-Z])"),
                    FilterOptionItem("20GB/24GB+", "(?<![0-9a-zA-Z])(?:20|24|32)\\s*(?:G|GB)(?![a-zA-Z])")
                )
            ),
            FilterDimension(
                id = "origin",
                label = "来源与保修",
                group = "core",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("个人自用", "自用|一手|非矿|不是矿"),
                    FilterOptionItem("在保/个人送保", "在保|个人送保|箱说全|原盒|三码合一"),
                    FilterOptionItem("无拆无修/防拆标", "无拆|无修|易碎贴|防拆标"),
                    FilterOptionItem("OC/超频/白卡", "OC|白色|白卡|冰刃|雪")
                )
            )
            )
        ),
        CategoryPreset(
            id = "camera",
            name = "相机 / 镜头",
            priceRanges = listOf(
                PriceRangeOption("2000元以下", 0.0, 2000.0),
                PriceRangeOption("2000-4500元", 2000.0, 4500.0),
                PriceRangeOption("4500-8000元", 4500.0, 8000.0),
                PriceRangeOption("8000-15000元", 8000.0, 15000.0),
                PriceRangeOption("15000元以上", 15000.0, null)
            ),
            dimensions = listOf(
            FilterDimension(
                id = "condition",
                label = "成色等级（几几成新）",
                group = "core",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("全新未拆封", "全新未拆封|未拆封|未开封|未激活|原封|全新未激活"),
                    FilterOptionItem("仅拆封/准新", "仅拆封|拆封未用|充新|几乎全新|准新|开箱未用|拆封激活未使用"),
                    FilterOptionItem("99新", "99\\s*新|9\\.9\\s*成?新|九九新|99\\s*成新"),
                    FilterOptionItem("98新", "98\\s*新|9\\.8\\s*成?新|9\\.8\\s*新|九八新|98\\s*成新"),
                    FilterOptionItem("95新", "95\\s*新|9\\.5\\s*成?新|9\\.5\\s*新|九五新|95\\s*成新|轻微使用痕迹"),
                    FilterOptionItem("9成新", "(?<![0-9.])9(?:0)?\\s*成?新|九成新|细微划痕|小划痕|轻微磕碰"),
                    FilterOptionItem("85新", "85\\s*新|8\\.5\\s*成?新|8\\.5\\s*新|八五新|85\\s*成新"),
                    FilterOptionItem("8成新", "(?<![0-9.])8(?:0)?\\s*成?新|八成新|明显划痕|明显磕碰|伊拉克成色"),
                    FilterOptionItem("7成新及以下", "(?<![0-9.])[3-7](?:0)?\\s*成?新|七成新|六成新|五成新|战损|伊拉克战损|大磕碰|严重划痕")
                )
            ),
            FilterDimension(
                id = "brand",
                label = "品牌",
                group = "core",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("索尼 Sony", "索尼|Sony|A7|ZV|A6\\d00|FX3"),
                    FilterOptionItem("佳能 Canon", "佳能|Canon|EOS|R[5678]|R50|R10|G7X"),
                    FilterOptionItem("尼康 Nikon", "尼康|Nikon|Z[356789]|Zfc|Zf"),
                    FilterOptionItem("富士 Fujifilm", "富士|Fuji|X-?T\\d|X-?S\\d|X100|X-?E\\d|X-?M5"),
                    FilterOptionItem("理光/松下/奥巴", "理光|GR3|GRIII|松下|Lumix|S5|奥巴|奥林巴斯|OM"),
                    FilterOptionItem("腾龙/适马/唯卓仕", "腾龙|适马|Sigma|唯卓仕|永诺|铭匠")
                )
            ),
            FilterDimension(
                id = "mount",
                label = "画幅 / 卡口",
                group = "core",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("全画幅", "全画幅|FE口|RF口|Z口|L口|全幅"),
                    FilterOptionItem("APS-C / 半画幅", "APS-?C|半画幅|E口|XF口|RF-?S|Z-?DX"),
                    FilterOptionItem("M43 / 卡片机", "M43|M4/3|卡片机|CCD|口袋机")
                )
            ),
            FilterDimension(
                id = "camera_cond",
                label = "快门与配件",
                group = "core",
                defaultLogic = MatchLogic.OR,
                options = listOf(
                    FilterOptionItem("快门低/少用", "快门\\s*\\d{2,4}|几百次|很少用|吃灰"),
                    FilterOptionItem("箱说全/国行", "箱说全|原盒|国行|在保|发票"),
                    FilterOptionItem("含镜头/套机", "套机|镜头|一机|带镜"),
                    FilterOptionItem("纯机身/单镜", "单机身|仅机身|不含镜"),
                    FilterOptionItem("镜片通透/无霉灰", "无霉|无灰|通透|无划痕|UV镜")
                )
            )
            )
        )
    )

    fun dimensionsToJson(dims: List<FilterDimension>): String {
        val arr = JSONArray()
        for (d in dims) {
            val obj = JSONObject()
            obj.put("id", d.id)
            obj.put("label", d.label)
            obj.put("group", d.group)
            obj.put("mode", d.defaultLogic.name)
            val opts = JSONArray()
            for (o in d.options) {
                val oObj = JSONObject()
                oObj.put("label", o.label)
                oObj.put("pattern", o.pattern)
                opts.put(oObj)
            }
            obj.put("options", opts)
            arr.put(obj)
        }
        return arr.toString(2)
    }

    fun dimensionsFromJson(raw: String): List<FilterDimension> {
        val arr = JSONArray(raw)
        val out = mutableListOf<FilterDimension>()
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val id = obj.getString("id")
            val label = obj.getString("label")
            val group = obj.optString("group", "core").ifBlank { "core" }
            val modeStr = obj.optString("mode", "OR")
            val logic = if (modeStr.equals("AND", ignoreCase = true)) MatchLogic.AND else MatchLogic.OR
            val optsArr = obj.getJSONArray("options")
            val opts = mutableListOf<FilterOptionItem>()
            for (j in 0 until optsArr.length()) {
                val o = optsArr.getJSONObject(j)
                opts.add(FilterOptionItem(o.getString("label"), o.getString("pattern")))
            }
            out.add(FilterDimension(id, label, group, logic, opts))
        }
        return out
    }
}
