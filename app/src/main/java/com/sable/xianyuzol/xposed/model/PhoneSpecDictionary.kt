package com.sable.xianyuzol.xposed.model

data class PhoneModelSpec(
    val canonicalName: String,
    val regex: Regex,
    val specText: String
)

object PhoneSpecDictionary {
    val models: List<PhoneModelSpec> = listOf(
        PhoneModelSpec(
            canonicalName = "荣耀 Power 2",
            regex = Regex("(?:荣耀|HONOR)?\\s*Power\\s*2(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "荣耀 2026年 安卓Android MagicOS 天玑8500 天玑8500 Elite 5G 三防 10080mAh 直面屏 120Hz 2K 6.79英寸 AMOLED 80W 61w-100w DC调光 7.98mm 216g IP68等级"
        ),
        PhoneModelSpec(
            canonicalName = "红米 Turbo 5 Max",
            regex = Regex("(?:红米|Redmi)\\s*Turbo\\s*5\\s*Max(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "红米 2026年 安卓Android 澎湃OS 天玑9400/9500 天玑9500s 游戏 快充 5G 9000mAh 100W 61w-100w"
        ),
        PhoneModelSpec(
            canonicalName = "红米 Turbo 5",
            regex = Regex("(?:红米|Redmi)\\s*Turbo\\s*5(?!\\s*Max)(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "红米 2026年 安卓Android 澎湃OS 天玑8500 5G"
        ),
        PhoneModelSpec(
            canonicalName = "真我 GT7 Pro 竞速版",
            regex = Regex("(?:真我|realme)\\s*GT\\s*7\\s*Pro\\s*竞速版", RegexOption.IGNORE_CASE),
            specText = "真我 2025年 安卓Android 高通CPU 骁龙 8 Elite 游戏 快充 5G 三防 5000万像素 1600万像素及以下 6500mAh 6.78英寸 120W 101w-150w 屏幕指纹 LPDDR5X UFS 4.0 八核 双扬声器 光学防抖 450ppi 8.55mm 218g WiFi7 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 GLONASS导航 USB Type-C接口 双卡 IP68等级"
        ),
        PhoneModelSpec(
            canonicalName = "真我 GT7 Pro",
            regex = Regex("(?:真我|realme)\\s*GT\\s*7\\s*Pro(?!\\s*竞速版)(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "真我 2024年 安卓Android 高通CPU 骁龙 8 Elite 拍照 游戏 快充 5G 三防 5000万像素 1600万像素及以下 6500mAh 6.78英寸 120W 101w-150w 屏幕指纹 超声波指纹 LPDDR5X UFS 4.0 八核 双扬声器 三摄像头 光学防抖 DC调光 450ppi 8.55mm 222.8g WiFi7 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 GLONASS导航 USB Type-C接口 双卡 IP68等级"
        ),
        PhoneModelSpec(
            canonicalName = "荣耀 WIN RT",
            regex = Regex("(?:荣耀|HONOR)?\\s*WIN\\s*RT(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "荣耀 2025年 安卓Android MagicOS 高通CPU 骁龙 8 Elite 游戏 快充 5G 三防 5000万像素 10000mAh 直面屏 185Hz 2K 6.83英寸 OLED 100W 61w-100w 屏幕指纹 超声波指纹 八核 双扬声器 光学防抖 DC调光 支持HDR技术 8.3mm 225g 支持蓝牙 支持NFC 红外遥控 USB Type-C接口 双卡 IP68等级"
        ),
        PhoneModelSpec(
            canonicalName = "荣耀 WIN",
            regex = Regex("(?:荣耀|HONOR)?\\s*WIN(?!\\s*RT)(?!\\s*平板)(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "荣耀 2025年 安卓Android MagicOS 高通CPU 骁龙 8 Elite Gen5 游戏 快充 5G 10000mAh 直面屏 185Hz OLED LPDDR5X UFS 4.0 八核 双扬声器 229g 支持蓝牙 支持NFC USB Type-C接口 双卡"
        ),
        PhoneModelSpec(
            canonicalName = "小米 17 Pro Max",
            regex = Regex("(?:小米|Xiaomi|Mi)\\s*17\\s*Pro\\s*Max(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "小米 2025年 安卓Android 澎湃OS 高通CPU 骁龙 8 Elite Gen5 拍照 徕卡 AI 快充 5G 5000万像素 6.9英寸 OLED 无线充电 LPDDR5X UFS 4.0 八核 双扬声器 三摄像头 光学防抖 支持蓝牙 支持NFC 红外遥控 USB Type-C接口 双卡"
        ),
        PhoneModelSpec(
            canonicalName = "小米 17 Pro",
            regex = Regex("(?:小米|Xiaomi|Mi)\\s*17\\s*Pro(?!\\s*Max)(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "小米 2025年 安卓Android 澎湃OS 高通CPU 骁龙 8 Elite Gen5 拍照 徕卡 AI 快充 5G 5000万像素 6300mAh 直面屏 6.3英寸 OLED 100W 61w-100w 无线充电 LPDDR5X UFS 4.0 八核 双扬声器 三摄像头 光学防抖 支持蓝牙 支持NFC 红外遥控 USB Type-C接口 双卡"
        ),
        PhoneModelSpec(
            canonicalName = "小米 17",
            regex = Regex("(?:小米|Xiaomi|Mi)\\s*17(?!\\s*(?:Pro|Ultra|Max))(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "小米 2025年 安卓Android 澎湃OS 高通CPU 骁龙 8 Elite Gen5 拍照 徕卡 AI 快充 5G 三防 5000万像素 7000mAh 直面屏 120Hz 2K 6.3英寸 OLED 100W 61w-100w 无线充电 LPDDR5X UFS 4.0 八核 双扬声器 三摄像头 光学防抖 8.06mm 191g 支持蓝牙 支持NFC 红外遥控 USB Type-C接口 双卡 IP68等级"
        ),
        PhoneModelSpec(
            canonicalName = "红米 K90 Pro Max",
            regex = Regex("(?:红米|Redmi)\\s*K90\\s*Pro\\s*Max(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "红米 2025年 安卓Android 澎湃OS 高通CPU 骁龙 8 Elite Gen5 游戏 快充 5G 三防 5000万像素 7560mAh 直面屏 2K 6.9英寸 OLED 100W 61w-100w 无线充电 屏幕指纹 超声波指纹 LPDDR5X UFS 4.0 八核 双扬声器 三摄像头 光学防抖 支持蓝牙 支持NFC 红外遥控 USB Type-C接口 双卡 IP68等级"
        ),
        PhoneModelSpec(
            canonicalName = "红米 K90",
            regex = Regex("(?:红米|Redmi)\\s*K90(?!\\s*(?:Pro|至尊|Ultra))(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "红米 2025年 安卓Android 澎湃OS 高通CPU 骁龙 8 Elite 游戏 快充 5G 三防 5000万像素 7100mAh 直面屏 120Hz 6.59英寸 OLED 100W 61w-100w 屏幕指纹 超声波指纹 LPDDR5X UFS 4.0 八核 双扬声器 三摄像头 光学防抖 DC调光 支持蓝牙 支持NFC 红外遥控 USB Type-C接口 双卡 IP68等级"
        ),
        PhoneModelSpec(
            canonicalName = "iPhone 17 Pro Max",
            regex = Regex("(?:iPhone|苹果)\\s*17\\s*Pro\\s*Max(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "苹果 2025年 苹果iOS 苹果A19/A18 拍照 AI 5G 4800万像素 5000mAh 直面屏 120Hz 6.9英寸 OLED 无线充电 面部识别 双扬声器 三摄像头 光学防抖 超瓷晶 支持HDR技术 支持蓝牙 支持NFC USB Type-C接口 双卡"
        ),
        PhoneModelSpec(
            canonicalName = "iPhone 17 Pro",
            regex = Regex("(?:iPhone|苹果)\\s*17\\s*Pro(?!\\s*Max)(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "苹果 2025年 苹果iOS 苹果A19/A18 拍照 AI 5G 4800万像素 直面屏 120Hz 6.3英寸 OLED 40w 20w-40w 无线充电 面部识别 双扬声器 三摄像头 光学防抖 超瓷晶 支持HDR技术 460ppi 8.75mm 204g 支持蓝牙 支持NFC USB Type-C接口 双卡"
        ),
        PhoneModelSpec(
            canonicalName = "华为 Mate 80",
            regex = Regex("(?:华为|HUAWEI)?\\s*Mate\\s*80(?!\\s*(?:Pro|RS))(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "华为 2025年 HarmonyOS 麒麟9010/9020 拍照 商务 快充 5G 5000万像素 5750mAh 6.75英寸 OLED 66W 61w-100w 无线充电 八核 四摄像头 光学防抖 支持蓝牙 支持NFC USB Type-C接口 双卡"
        ),
        PhoneModelSpec(
            canonicalName = "荣耀 Magic 8",
            regex = Regex("(?:荣耀|HONOR)?\\s*Magic\\s*8(?!\\s*(?:Pro|RSR))(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "荣耀 2025年 安卓Android MagicOS 高通CPU 骁龙 8 Elite Gen5 拍照 AI 快充 5G 7000mAh 直面屏 6.58英寸 OLED LTPO 90W 61w-100w 无线充电 7.95mm 205g 支持蓝牙 支持NFC 红外遥控 USB Type-C接口 双卡"
        ),
        PhoneModelSpec(
            canonicalName = "iQOO 15",
            regex = Regex("iQOO\\s*15(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "iQOO 2025年 安卓Android OriginOS 高通CPU 骁龙 8 Elite Gen5 游戏 快充 5G 7000mAh 直面屏 2K OLED 100W 61w-100w 无线充电 支持蓝牙 支持NFC USB Type-C接口 双卡"
        ),
        PhoneModelSpec(
            canonicalName = "一加 15",
            regex = Regex("(?:一加|OnePlus)\\s*15(?!\\s*T)(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "一加 2025年 安卓Android ColorOS 高通CPU 骁龙 8 Elite Gen5 游戏 快充 5G 8.1mm 211g 支持蓝牙 支持NFC USB Type-C接口 双卡"
        ),
        PhoneModelSpec(
            canonicalName = "OPPO Find X9 Pro",
            regex = Regex("(?:OPPO\\s*)?Find\\s*X9\\s*Pro(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "OPPO 2025年 安卓Android ColorOS 天玑9400/9500 拍照 哈苏 AI 快充 5G 7500mAh 80W 61w-100w 无线充电 8.25mm 224g 支持蓝牙 支持NFC USB Type-C接口 双卡"
        ),
        PhoneModelSpec(
            canonicalName = "OPPO Find X9",
            regex = Regex("(?:OPPO\\s*)?Find\\s*X9(?!\\s*(?:Pro|Ultra))(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "OPPO 2025年 安卓Android ColorOS 天玑9400/9500 拍照 哈苏 AI 快充 5G 7025mAh 6.59英寸 AMOLED 四摄像头 光学防抖 支持蓝牙 支持NFC USB Type-C接口 双卡"
        ),
        PhoneModelSpec(
            canonicalName = "vivo X300 Pro",
            regex = Regex("vivo\\s*X300\\s*Pro(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "vivo 2025年 安卓Android OriginOS 天玑9400/9500 拍照 蔡司 AI 快充 5G 6510mAh 90W 61w-100w 无线充电 7.99mm 226g 支持蓝牙 支持NFC USB Type-C接口 双卡"
        ),
        PhoneModelSpec(
            canonicalName = "vivo X300",
            regex = Regex("vivo\\s*X300(?!\\s*(?:Pro|Ultra))(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "vivo 2025年 安卓Android OriginOS 天玑9400/9500 拍照 蔡司 AI 快充 5G 2亿像素及以上 6.31英寸 AMOLED 三摄像头 光学防抖 支持蓝牙 支持NFC USB Type-C接口 双卡"
        ),
        PhoneModelSpec(
            canonicalName = "iPhone 16 Pro Max",
            regex = Regex("(?:iPhone|苹果)\\s*16\\s*Pro\\s*Max(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "苹果 2024年 苹果iOS 苹果A19/A18 拍照 游戏 AI 快充 5G 三防 4800万像素 4685mAh 直面屏 120Hz 2K 6.9英寸 OLED LTPO 20w-40w 无线充电 面部识别 LPDDR5X 双扬声器 三摄像头 LED补光灯 光学防抖 超瓷晶 杜比视界 支持HDR技术 460ppi 8.25mm 227g WiFi7 支持蓝牙 支持NFC GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "iPhone 16 Pro",
            regex = Regex("(?:iPhone|苹果)\\s*16\\s*Pro(?!\\s*Max)(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "苹果 2024年 苹果iOS 苹果A19/A18 拍照 游戏 AI 快充 5G 三防 4800万像素 3582mAh 直面屏 120Hz 2K 6.3英寸 OLED LTPO 20w-40w 无线充电 面部识别 LPDDR5X 双扬声器 三摄像头 LED补光灯 光学防抖 超瓷晶 杜比视界 支持HDR技术 460ppi 8.25mm 199g WiFi7 支持蓝牙 支持NFC GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "iPhone 16 Plus",
            regex = Regex("(?:iPhone|苹果)\\s*16\\s*Plus(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "苹果 2024年 苹果iOS 苹果A19/A18 拍照 AI 5G 三防 4800万像素 4674mAh 直面屏 90Hz及以下 2K 6.7英寸 OLED 20w-40w 无线充电 面部识别 双扬声器 光学防抖 超瓷晶 支持杜比视界 支持HDR技术 460ppi 7.8mm 199g WiFi7 支持蓝牙 支持NFC GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "iPhone 16e",
            regex = Regex("(?:iPhone|苹果)\\s*16e(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "苹果 2025年 苹果iOS 苹果A19/A18 AI 5G 三防 4800万像素 4005mAh 直面屏 90Hz及以下 1080p 6.1英寸 OLED 20w-40w 无线充电 面部识别 光学防抖 超瓷晶 支持HDR技术 460ppi 7.8mm 167g WIFI6 支持蓝牙 支持NFC GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "iPhone 16",
            regex = Regex("(?:iPhone|苹果)\\s*16(?!\\s*(?:Pro|Plus|e))(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "苹果 2024年 苹果iOS 苹果A19/A18 拍照 AI 5G 三防 4800万像素 3561mAh 直面屏 90Hz及以下 1080p 6.1英寸 OLED 20w-40w 无线充电 面部识别 双扬声器 光学防抖 超瓷晶 支持杜比视界 支持HDR技术 460ppi 7.8mm 170g WiFi7 支持蓝牙 支持NFC GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "iPhone 15 Pro Max",
            regex = Regex("(?:iPhone|苹果)\\s*15\\s*Pro\\s*Max(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "苹果 2023年 苹果iOS 苹果A17/A16 拍照 游戏 快充 5G 三防 4800万像素 4422mAh 直面屏 120Hz 2K 6.7英寸 OLED LTPO 20w-40w 无线充电 面部识别 双扬声器 三摄像头 LED补光灯 光学防抖 超瓷晶 支持杜比视界 支持HDR技术 460ppi 8.25mm 221g WIFI6 支持蓝牙 支持NFC GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "iPhone 15 Pro",
            regex = Regex("(?:iPhone|苹果)\\s*15\\s*Pro(?!\\s*Max)(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "苹果 2023年 苹果iOS 苹果A17/A16 拍照 游戏 快充 5G 三防 4800万像素 3274mAh 直面屏 120Hz 1080p 6.1英寸 OLED LTPO 20w-40w 无线充电 面部识别 双扬声器 三摄像头 LED补光灯 光学防抖 超瓷晶 支持杜比视界 支持HDR技术 461ppi 8.25mm 187g WIFI6 支持蓝牙 支持NFC GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "iPhone 15 Plus",
            regex = Regex("(?:iPhone|苹果)\\s*15\\s*Plus(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "苹果 2023年 苹果iOS 苹果A17/A16 拍照 5G 三防 4800万像素 4383mAh 直面屏 90Hz及以下 2K 6.7英寸 OLED 20w-40w 无线充电 面部识别 双扬声器 光学防抖 超瓷晶 支持杜比视界 支持HDR技术 460ppi 7.8mm 201g WIFI6 支持蓝牙 支持NFC GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "iPhone 15",
            regex = Regex("(?:iPhone|苹果)\\s*15(?!\\s*(?:Pro|Plus))(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "苹果 2023年 苹果iOS 苹果A17/A16 拍照 5G 三防 4800万像素 3349mAh 直面屏 90Hz及以下 1080p 6.1英寸 OLED 20w-40w 无线充电 面部识别 双扬声器 光学防抖 超瓷晶 支持杜比视界 支持HDR技术 461ppi 7.8mm 171g WIFI6 支持蓝牙 支持NFC GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "iPhone 14 Pro Max",
            regex = Regex("(?:iPhone|苹果)\\s*14\\s*Pro\\s*Max(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "苹果 2022年 苹果iOS 苹果A17/A16 拍照 5G 三防 4800万像素 4323mAh 直面屏 120Hz 2K 6.7英寸 OLED LTPO 20w-40w 无线充电 面部识别 双扬声器 三摄像头 光学防抖 超瓷晶 支持杜比视界 支持HDR技术 460ppi 7.85mm 240g WIFI6 支持蓝牙 支持NFC GPS导航 北斗导航 Lightning接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "iPhone 14 Pro",
            regex = Regex("(?:iPhone|苹果)\\s*14\\s*Pro(?!\\s*Max)(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "苹果 2022年 苹果iOS 苹果A17/A16 拍照 5G 三防 4800万像素 3200mAh 直面屏 120Hz 1080p 6.1英寸 OLED LTPO 20w-40w 无线充电 面部识别 双扬声器 三摄像头 光学防抖 超瓷晶 支持杜比视界 支持HDR技术 460ppi 7.85mm 206g WIFI6 支持蓝牙 支持NFC GPS导航 北斗导航 Lightning接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "iPhone 14",
            regex = Regex("(?:iPhone|苹果)\\s*14(?!\\s*(?:Pro|Plus))(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "苹果 2022年 苹果iOS 苹果A15及以下 5G 三防 3279mAh 直面屏 90Hz及以下 1080p 6.1英寸 OLED 20w-40w 无线充电 面部识别 双扬声器 光学防抖 超瓷晶 支持杜比视界 支持HDR技术 460ppi 7.8mm 172g WIFI6 支持蓝牙 支持NFC GPS导航 北斗导航 Lightning接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "iPhone 13 Pro Max",
            regex = Regex("(?:iPhone|苹果)\\s*13\\s*Pro\\s*Max(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "苹果 2021年 苹果iOS iOS15 苹果A15及以下 拍照 5G 三防 4352mAh 直面屏 120Hz 2K 6.7英寸 OLED LTPO 20w-40w 无线充电 面部识别 双扬声器 三摄像头 光学防抖 超瓷晶 支持杜比视界 支持HDR技术 458ppi 7.65mm 238g WIFI6 支持蓝牙 支持NFC GPS导航 北斗导航 Lightning接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "iPhone 13 Pro",
            regex = Regex("(?:iPhone|苹果)\\s*13\\s*Pro(?!\\s*Max)(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "苹果 2021年 苹果iOS iOS15 苹果A15及以下 拍照 5G 三防 3095mAh 直面屏 120Hz 1080p 6.1英寸 OLED LTPO 20w-40w 无线充电 面部识别 双扬声器 三摄像头 光学防抖 超瓷晶 支持杜比视界 支持HDR技术 460ppi 7.65mm 203g WIFI6 支持蓝牙 支持NFC GPS导航 北斗导航 Lightning接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "iPhone 13",
            regex = Regex("(?:iPhone|苹果)\\s*13(?!\\s*(?:Pro|mini))(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "苹果 2021年 苹果iOS iOS15 苹果A15及以下 5G 三防 3227mAh 直面屏 90Hz及以下 1080p 6.1英寸 OLED 20w-40w 无线充电 面部识别 双扬声器 光学防抖 超瓷晶 支持杜比视界 支持HDR技术 460ppi 7.65mm 173g WIFI6 支持蓝牙 支持NFC GPS导航 北斗导航 Lightning接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "小米 15 Ultra",
            regex = Regex("(?:小米|Xiaomi|Mi)\\s*15\\s*Ultra(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "小米 2025年 安卓Android 澎湃OS 高通CPU 骁龙 8 Elite 拍照 徕卡 游戏 AI 快充 5G 商务 三防 2亿像素及以上 5000万像素 前置3200万像素 6000mAh 曲面屏 微曲屏 120Hz 2K 6.73英寸 AMOLED LTPO 90W 61w-100w 无线充电 屏幕指纹 超声波指纹 面部识别 LPDDR5X UFS 4.0 八核 双扬声器 四摄像头 LED补光灯 光学防抖 龙晶玻璃 莱茵TUV低蓝光认证 DC调光 支持杜比视界 支持HDR技术 522ppi 9.35mm 226g WiFi7 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 素皮后壳"
        ),
        PhoneModelSpec(
            canonicalName = "小米 15 Pro",
            regex = Regex("(?:小米|Xiaomi|Mi)\\s*15\\s*Pro(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "小米 2025年 安卓Android 澎湃OS 高通CPU 骁龙 8 Elite 拍照 徕卡 游戏 AI 快充 5G 三防 5000万像素 前置3200万像素 6100mAh 曲面屏 微曲屏 120Hz 2K 6.73英寸 AMOLED LTPO 90W 61w-100w 无线充电 屏幕指纹 超声波指纹 面部识别 LPDDR5X UFS 4.0 八核 双扬声器 三摄像头 LED补光灯 光学防抖 龙晶玻璃 莱茵TUV低蓝光认证 DC调光 支持杜比视界 支持HDR技术 522ppi 8.35mm 213g WiFi7 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "小米 15",
            regex = Regex("(?:小米|Xiaomi|Mi)\\s*15(?!\\s*(?:Pro|Ultra|S))(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "小米 2024年 安卓Android 澎湃OS 高通CPU 骁龙 8 Elite 拍照 徕卡 AI 快充 5G 三防 5000万像素 前置3200万像素 5400mAh 直面屏 120Hz 1080p 6.36英寸 OLED LTPO 90W 61w-100w 无线充电 屏幕指纹 超声波指纹 面部识别 LPDDR5X UFS 4.0 八核 双扬声器 三摄像头 LED补光灯 光学防抖 龙晶玻璃 莱茵TUV低蓝光认证 DC调光 支持杜比视界 支持HDR技术 460ppi 8.08mm 191g WiFi7 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "小米 14 Ultra",
            regex = Regex("(?:小米|Xiaomi|Mi)\\s*14\\s*Ultra(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "小米 2024年 安卓Android 澎湃OS 高通CPU 骁龙8 Gen3 拍照 徕卡 AI 快充 5G 商务 三防 5000万像素 前置3200万像素 5300mAh 曲面屏 微曲屏 120Hz 2K 6.73英寸 AMOLED LTPO 90W 61w-100w 无线充电 屏幕指纹 面部识别 LPDDR5X UFS 4.0 八核 双扬声器 四摄像头 光学防抖 龙晶玻璃 莱茵TUV低蓝光认证 DC调光 支持杜比视界 支持HDR技术 522ppi 9.2mm 224g WiFi7 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 素皮后壳"
        ),
        PhoneModelSpec(
            canonicalName = "小米 14 Pro",
            regex = Regex("(?:小米|Xiaomi|Mi)\\s*14\\s*Pro(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "小米 2023年 安卓Android 澎湃OS 高通CPU 骁龙8 Gen3 拍照 徕卡 快充 5G 三防 5000万像素 前置3200万像素 4880mAh 曲面屏 微曲屏 120Hz 2K 6.73英寸 AMOLED LTPO 120W 101w-150w 无线充电 屏幕指纹 面部识别 LPDDR5X UFS 4.0 八核 双扬声器 三摄像头 光学防抖 龙晶玻璃 DC调光 支持杜比视界 支持HDR技术 522ppi 8.49mm 223g WiFi7 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "小米 14",
            regex = Regex("(?:小米|Xiaomi|Mi)\\s*14(?!\\s*(?:Pro|Ultra|Civi))(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "小米 2023年 安卓Android 澎湃OS 高通CPU 骁龙8 Gen3 拍照 徕卡 快充 5G 三防 5000万像素 前置3200万像素 4610mAh 直面屏 120Hz 1080p 6.36英寸 OLED LTPO 90W 61w-100w 无线充电 屏幕指纹 面部识别 LPDDR5X UFS 4.0 八核 双扬声器 三摄像头 光学防抖 康宁大猩猩玻璃 DC调光 支持杜比视界 支持HDR技术 460ppi 8.2mm 193g WiFi7 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "小米 13 Ultra",
            regex = Regex("(?:小米|Xiaomi|Mi)\\s*13\\s*Ultra(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "小米 2023年 安卓Android 高通CPU 骁龙8 Gen2 拍照 徕卡 快充 5G 三防 5000万像素 前置3200万像素 5000mAh 曲面屏 120Hz 2K 6.73英寸 AMOLED LTPO 90W 61w-100w 无线充电 屏幕指纹 LPDDR5X UFS 4.0 八核 双扬声器 四摄像头 光学防抖 康宁大猩猩玻璃 支持杜比视界 支持HDR技术 522ppi 9.06mm 227g WIFI6 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 素皮后壳"
        ),
        PhoneModelSpec(
            canonicalName = "小米 13 Pro",
            regex = Regex("(?:小米|Xiaomi|Mi)\\s*13\\s*Pro(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "小米 2022年 安卓Android 高通CPU 骁龙8 Gen2 拍照 徕卡 快充 5G 三防 5000万像素 前置3200万像素 4820mAh 曲面屏 120Hz 2K 6.73英寸 AMOLED LTPO 120W 101w-150w 无线充电 屏幕指纹 LPDDR5X UFS 4.0 八核 双扬声器 三摄像头 光学防抖 康宁大猩猩玻璃 支持杜比视界 支持HDR技术 522ppi 8.38mm 229g WIFI6 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "小米 13",
            regex = Regex("(?:小米|Xiaomi|Mi)\\s*13(?!\\s*(?:Pro|Ultra|Lite))(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "小米 2022年 安卓Android 高通CPU 骁龙8 Gen2 拍照 徕卡 快充 5G 三防 5000万像素 前置3200万像素 4500mAh 直面屏 120Hz 1080p 6.36英寸 OLED 67W 61w-100w 无线充电 屏幕指纹 LPDDR5X UFS 4.0 八核 双扬声器 三摄像头 光学防抖 康宁大猩猩玻璃 支持杜比视界 支持HDR技术 413ppi 7.98mm 189g WIFI6 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "红米 K80 Pro",
            regex = Regex("(?:红米|Redmi)\\s*K80\\s*Pro(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "红米 2024年 安卓Android 澎湃OS 高通CPU 骁龙 8 Elite 游戏 快充 5G 三防 5000万像素 前置2000万像素 6000mAh 直面屏 120Hz 2K 6.67英寸 OLED LTPS 120W 101w-150w 无线充电 屏幕指纹 超声波指纹 LPDDR5X UFS 4.0 八核 双扬声器 三摄像头 光学防抖 龙晶玻璃 莱茵TUV低蓝光认证 DC调光 支持杜比视界 支持HDR技术 526ppi 8.39mm 212g WiFi7 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "红米 K80",
            regex = Regex("(?:红米|Redmi)\\s*K80(?!\\s*Pro)(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "红米 2024年 安卓Android 澎湃OS 高通CPU 骁龙8 Gen3 游戏 快充 5G 三防 5000万像素 前置2000万像素 6550mAh 直面屏 120Hz 2K 6.67英寸 OLED 90W 61w-100w 屏幕指纹 超声波指纹 LPDDR5X UFS 4.0 八核 双扬声器 光学防抖 康宁大猩猩玻璃 莱茵TUV低蓝光认证 DC调光 支持HDR技术 526ppi 8.12mm 206g WiFi7 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "红米 K70 至尊版",
            regex = Regex("(?:红米|Redmi)\\s*K70\\s*(?:至尊版|Ultra)(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "红米 2024年 安卓Android 澎湃OS 天玑9300/9200 游戏 快充 5G 三防 5000万像素 前置2000万像素 5500mAh 直面屏 144Hz 2K 6.67英寸 OLED 120W 101w-150w 屏幕指纹 LPDDR5X UFS 4.0 八核 双扬声器 三摄像头 光学防抖 龙晶玻璃 DC调光 支持杜比视界 支持HDR技术 446ppi 8.39mm 211g WiFi7 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "红米 K70 Pro",
            regex = Regex("(?:红米|Redmi)\\s*K70\\s*Pro(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "红米 2023年 安卓Android 澎湃OS 高通CPU 骁龙8 Gen3 游戏 快充 5G 5000万像素 前置1600万像素及以下 5000mAh 直面屏 120Hz 2K 6.67英寸 OLED 120W 101w-150w 屏幕指纹 LPDDR5X UFS 4.0 八核 双扬声器 三摄像头 光学防抖 DC调光 支持杜比视界 支持HDR技术 526ppi 8.21mm 209g WiFi7 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "红米 K70",
            regex = Regex("(?:红米|Redmi)\\s*K70(?!\\s*(?:Pro|E|至尊|Ultra))(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "红米 2023年 安卓Android 澎湃OS 高通CPU 骁龙8 Gen2 游戏 快充 5G 5000万像素 前置1600万像素及以下 5000mAh 直面屏 120Hz 2K 6.67英寸 OLED 120W 101w-150w 屏幕指纹 LPDDR5X UFS 4.0 八核 双扬声器 三摄像头 光学防抖 DC调光 支持杜比视界 支持HDR技术 526ppi 8.21mm 209g WiFi7 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "红米 K60 Pro",
            regex = Regex("(?:红米|Redmi)\\s*K60\\s*Pro(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "红米 2022年 安卓Android 高通CPU 骁龙8 Gen2 游戏 快充 5G 5000万像素 前置1600万像素及以下 5000mAh 直面屏 120Hz 2K 6.67英寸 OLED 120W 101w-150w 无线充电 屏幕指纹 LPDDR5X UFS 4.0 八核 双扬声器 三摄像头 光学防抖 DC调光 支持杜比视界 支持HDR技术 526ppi 8.59mm 205g WIFI6 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "红米 K60",
            regex = Regex("(?:红米|Redmi)\\s*K60(?!\\s*(?:Pro|E|至尊|Ultra))(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "红米 2022年 安卓Android 高通CPU 骁龙8+ Gen1 游戏 快充 5G 6400万像素 前置1600万像素及以下 5500mAh 直面屏 120Hz 2K 6.67英寸 OLED 67W 61w-100w 无线充电 屏幕指纹 LPDDR5 UFS 3.1 八核 双扬声器 三摄像头 光学防抖 DC调光 支持杜比视界 支持HDR技术 526ppi 8.59mm 204g WIFI6 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "红米 Turbo 4",
            regex = Regex("(?:红米|Redmi)\\s*Turbo\\s*4(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "红米 2025年 安卓Android 澎湃OS 游戏 快充 5G 三防 5000万像素 前置2000万像素 6550mAh 直面屏 120Hz 2K 6.67英寸 OLED 90W 61w-100w 屏幕指纹 LPDDR5X UFS 4.0 八核 双扬声器 光学防抖 康宁大猩猩玻璃 DC调光 支持HDR技术 446ppi 8.06mm 203g WIFI6 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "红米 Turbo 3",
            regex = Regex("(?:红米|Redmi)\\s*Turbo\\s*3(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "红米 2024年 安卓Android 澎湃OS 高通CPU 骁龙8S Gen3 游戏 快充 5G 5000万像素 前置2000万像素 5000mAh 直面屏 120Hz 2K 6.67英寸 OLED 90W 61w-100w 屏幕指纹 LPDDR5X UFS 4.0 八核 双扬声器 光学防抖 康宁大猩猩玻璃 DC调光 支持HDR技术 446ppi 7.8mm 179g WIFI6 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP64 塑料后壳"
        ),
        PhoneModelSpec(
            canonicalName = "华为 Mate 70 Pro+",
            regex = Regex("(?:华为|HUAWEI)?\\s*Mate\\s*70\\s*Pro\\+(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "华为 2024年 HarmonyOS 麒麟9010/9020 拍照 商务 快充 5G 三防 5000万像素 5700mAh 曲面屏 微曲屏 120Hz 2K 6.9英寸 OLED LTPO 100W 61w-100w 无线充电 侧面指纹 面部识别 八核 双扬声器 四摄像头 光学防抖 昆仑玻璃 支持HDR技术 454ppi 8.25mm 226g WiFi7 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级"
        ),
        PhoneModelSpec(
            canonicalName = "华为 Mate 70 Pro",
            regex = Regex("(?:华为|HUAWEI)?\\s*Mate\\s*70\\s*Pro(?!\\+)(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "华为 2024年 HarmonyOS 麒麟9010/9020 拍照 商务 快充 5G 三防 5000万像素 5500mAh 曲面屏 微曲屏 120Hz 2K 6.9英寸 OLED LTPO 100W 61w-100w 无线充电 侧面指纹 面部识别 八核 双扬声器 四摄像头 光学防抖 昆仑玻璃 支持HDR技术 454ppi 8.2mm 221g WiFi7 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "华为 Mate 70",
            regex = Regex("(?:华为|HUAWEI)?\\s*Mate\\s*70(?!\\s*(?:Pro|RS))(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "华为 2024年 HarmonyOS 麒麟9010/9020 拍照 商务 快充 5G 三防 5000万像素 5300mAh 直面屏 120Hz 2K 6.7英寸 OLED LTPO 66W 61w-100w 无线充电 侧面指纹 八核 双扬声器 三摄像头 光学防抖 昆仑玻璃 支持HDR技术 440ppi 7.8mm 203g WiFi7 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "华为 Mate 60 Pro+",
            regex = Regex("(?:华为|HUAWEI)?\\s*Mate\\s*60\\s*Pro\\+(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "华为 2023年 HarmonyOS 麒麟9000系 拍照 商务 快充 5G 三防 4800万像素 5000mAh 曲面屏 120Hz 2K 6.82英寸 OLED LTPO 88W 61w-100w 无线充电 屏幕指纹 面部识别 八核 双扬声器 三摄像头 光学防抖 昆仑玻璃 支持HDR技术 440ppi 8.1mm 225g WIFI6 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 素皮后壳"
        ),
        PhoneModelSpec(
            canonicalName = "华为 Mate 60 Pro",
            regex = Regex("(?:华为|HUAWEI)?\\s*Mate\\s*60\\s*Pro(?!\\+)(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "华为 2023年 HarmonyOS 麒麟9000系 拍照 商务 快充 5G 三防 5000万像素 5000mAh 曲面屏 120Hz 2K 6.82英寸 OLED LTPO 88W 61w-100w 无线充电 屏幕指纹 面部识别 八核 双扬声器 三摄像头 光学防抖 昆仑玻璃 支持HDR技术 440ppi 8.1mm 225g WIFI6 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "华为 Mate 60",
            regex = Regex("(?:华为|HUAWEI)?\\s*Mate\\s*60(?!\\s*(?:Pro|RS))(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "华为 2023年 HarmonyOS 麒麟9000系 拍照 商务 快充 5G 三防 5000万像素 4750mAh 直面屏 120Hz 2K 6.69英寸 OLED LTPO 66W 61w-100w 无线充电 屏幕指纹 八核 双扬声器 三摄像头 光学防抖 昆仑玻璃 支持HDR技术 440ppi 7.95mm 209g WIFI6 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "华为 Pura 70 Ultra",
            regex = Regex("(?:华为|HUAWEI)?\\s*Pura\\s*70\\s*Ultra(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "华为 2024年 HarmonyOS 麒麟9010/9020 拍照 快充 5G 三防 5000万像素 5200mAh 曲面屏 微曲屏 120Hz 2K 6.8英寸 OLED LTPO 100W 61w-100w 无线充电 屏幕指纹 八核 双扬声器 三摄像头 光学防抖 昆仑玻璃 支持HDR技术 460ppi 8.4mm 226g WIFI6 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 素皮后壳"
        ),
        PhoneModelSpec(
            canonicalName = "华为 Pura 70 Pro",
            regex = Regex("(?:华为|HUAWEI)?\\s*Pura\\s*70\\s*Pro(?:\\+)?(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "华为 2024年 HarmonyOS 麒麟9010/9020 拍照 快充 5G 三防 5000万像素 5050mAh 曲面屏 微曲屏 120Hz 2K 6.8英寸 OLED LTPO 100W 61w-100w 无线充电 屏幕指纹 八核 双扬声器 三摄像头 光学防抖 昆仑玻璃 支持HDR技术 460ppi 8.4mm 220g WIFI6 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "华为 Pura 70",
            regex = Regex("(?:华为|HUAWEI)?\\s*Pura\\s*70(?!\\s*(?:Pro|Ultra))(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "华为 2024年 HarmonyOS 麒麟9000系 拍照 快充 5G 三防 5000万像素 4900mAh 直面屏 120Hz 2K 6.6英寸 OLED LTPO 66W 61w-100w 无线充电 屏幕指纹 八核 双扬声器 三摄像头 光学防抖 昆仑玻璃 支持HDR技术 460ppi 7.95mm 207g WIFI6 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "荣耀 Magic 7 Pro",
            regex = Regex("(?:荣耀|HONOR)?\\s*Magic\\s*7\\s*Pro(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "荣耀 2024年 安卓Android MagicOS 高通CPU 骁龙 8 Elite 拍照 AI 快充 5G 商务 三防 2亿像素及以上 5000万像素 5850mAh 曲面屏 微曲屏 120Hz 2K 6.8英寸 OLED LTPO 100W 61w-100w 无线充电 屏幕指纹 超声波指纹 面部识别 LPDDR5X UFS 4.0 八核 双扬声器 三摄像头 光学防抖 莱茵TUV低蓝光认证 DC调光 支持杜比视界 支持HDR技术 453ppi 8.8mm 223g WiFi7 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "荣耀 Magic 7",
            regex = Regex("(?:荣耀|HONOR)?\\s*Magic\\s*7(?!\\s*(?:Pro|RSR))(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "荣耀 2024年 安卓Android MagicOS 高通CPU 骁龙 8 Elite 拍照 AI 快充 5G 三防 5000万像素 5650mAh 直面屏 120Hz 2K 6.78英寸 OLED LTPO 100W 61w-100w 无线充电 屏幕指纹 超声波指纹 LPDDR5X UFS 4.0 八核 双扬声器 三摄像头 光学防抖 莱茵TUV低蓝光认证 DC调光 支持杜比视界 支持HDR技术 453ppi 7.95mm 199g WiFi7 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "荣耀 Magic 6 Pro",
            regex = Regex("(?:荣耀|HONOR)?\\s*Magic\\s*6\\s*Pro(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "荣耀 2024年 安卓Android MagicOS 高通CPU 骁龙8 Gen3 拍照 AI 快充 5G 商务 三防 1.6亿像素 5000万像素 5600mAh 曲面屏 120Hz 2K 6.8英寸 OLED LTPO 80W 61w-100w 无线充电 屏幕指纹 面部识别 LPDDR5X UFS 4.0 八核 双扬声器 三摄像头 光学防抖 莱茵TUV低蓝光认证 DC调光 支持杜比视界 支持HDR技术 453ppi 8.9mm 225g WiFi7 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "荣耀 Magic 6",
            regex = Regex("(?:荣耀|HONOR)?\\s*Magic\\s*6(?!\\s*(?:Pro|至臻|RSR))(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "荣耀 2024年 安卓Android MagicOS 高通CPU 骁龙8 Gen3 拍照 AI 快充 5G 5000万像素 前置3200万像素 5450mAh 曲面屏 120Hz 2K 6.78英寸 OLED LTPO 66W 61w-100w 无线充电 屏幕指纹 LPDDR5X UFS 4.0 八核 双扬声器 三摄像头 光学防抖 DC调光 支持HDR技术 453ppi 8.1mm 206g WiFi7 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "vivo X200 Pro",
            regex = Regex("vivo\\s*X200\\s*Pro(?:\\s*mini)?(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "vivo 2024年 安卓Android OriginOS 天玑9400/9500 拍照 蔡司 AI 快充 5G 三防 2亿像素及以上 5000万像素 前置3200万像素 6000mAh 曲面屏 微曲屏 120Hz 2K 6.78英寸 AMOLED LTPO 90W 61w-100w 无线充电 屏幕指纹 超声波指纹 LPDDR5X UFS 4.0 八核 双扬声器 三摄像头 光学防抖 蔡司 DC调光 支持杜比视界 支持HDR技术 452ppi 8.49mm 223g WiFi7 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "vivo X200",
            regex = Regex("vivo\\s*X200(?!\\s*(?:Pro|Ultra|s))(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "vivo 2024年 安卓Android OriginOS 天玑9400/9500 拍照 蔡司 AI 快充 5G 三防 5000万像素 前置3200万像素 5800mAh 曲面屏 微曲屏 120Hz 2K 6.67英寸 AMOLED 90W 61w-100w 屏幕指纹 LPDDR5X UFS 4.0 八核 双扬声器 三摄像头 光学防抖 DC调光 支持HDR技术 460ppi 7.99mm 197g WiFi7 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "vivo X100 Pro",
            regex = Regex("vivo\\s*X100\\s*Pro(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "vivo 2023年 安卓Android OriginOS 天玑9300/9200 拍照 蔡司 快充 5G 三防 5000万像素 前置3200万像素 5400mAh 曲面屏 120Hz 2K 6.78英寸 AMOLED LTPO 100W 61w-100w 无线充电 屏幕指纹 LPDDR5X UFS 4.0 八核 双扬声器 三摄像头 光学防抖 DC调光 支持HDR技术 452ppi 8.91mm 225g WiFi7 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 素皮后壳"
        ),
        PhoneModelSpec(
            canonicalName = "vivo X100",
            regex = Regex("vivo\\s*X100(?!\\s*(?:Pro|Ultra|s))(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "vivo 2023年 安卓Android OriginOS 天玑9300/9200 拍照 蔡司 快充 5G 三防 5000万像素 前置3200万像素 5000mAh 曲面屏 120Hz 2K 6.78英寸 AMOLED LTPO 120W 101w-150w 屏幕指纹 LPDDR5X UFS 4.0 八核 双扬声器 三摄像头 光学防抖 DC调光 支持HDR技术 452ppi 8.49mm 206g WiFi7 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "iQOO 13",
            regex = Regex("iQOO\\s*13(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "iQOO 2024年 安卓Android OriginOS 高通CPU 骁龙 8 Elite 游戏 快充 5G 三防 5000万像素 前置3200万像素 6150mAh 直面屏 144Hz 2K 6.82英寸 AMOLED LTPO 120W 101w-150w 屏幕指纹 超声波指纹 LPDDR5X UFS 4.0 八核 双扬声器 三摄像头 光学防抖 DC调光 支持HDR技术 510ppi 7.99mm 207g WiFi7 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "iQOO 12",
            regex = Regex("iQOO\\s*12(?!\\s*Pro)(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "iQOO 2023年 安卓Android OriginOS 高通CPU 骁龙8 Gen3 游戏 快充 5G 6400万像素 5000万像素 前置1600万像素及以下 5000mAh 直面屏 144Hz 2K 6.78英寸 AMOLED 120W 101w-150w 屏幕指纹 LPDDR5X UFS 4.0 八核 双扬声器 三摄像头 光学防抖 DC调光 支持HDR技术 452ppi 8.1mm 203g WiFi7 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP64 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "OPPO Find X8 Pro",
            regex = Regex("(?:OPPO\\s*)?Find\\s*X8\\s*Pro(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "OPPO 2024年 安卓Android ColorOS 天玑9400/9500 拍照 哈苏 AI 快充 5G 三防 5000万像素 前置3200万像素 5910mAh 曲面屏 微曲屏 120Hz 2K 6.78英寸 AMOLED LTPO 80W 61w-100w 无线充电 屏幕指纹 LPDDR5X UFS 4.0 八核 双扬声器 四摄像头 光学防抖 康宁大猩猩玻璃 莱茵TUV低蓝光认证 DC调光 支持杜比视界 支持HDR技术 450ppi 8.24mm 215g WiFi7 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "OPPO Find X8",
            regex = Regex("(?:OPPO\\s*)?Find\\s*X8(?!\\s*(?:Pro|Ultra|s))(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "OPPO 2024年 安卓Android ColorOS 天玑9400/9500 拍照 哈苏 AI 快充 5G 三防 5000万像素 前置3200万像素 5630mAh 直面屏 120Hz 2K 6.59英寸 AMOLED 80W 61w-100w 无线充电 屏幕指纹 LPDDR5X UFS 4.0 八核 双扬声器 三摄像头 光学防抖 康宁大猩猩玻璃 莱茵TUV低蓝光认证 DC调光 支持杜比视界 支持HDR技术 460ppi 7.85mm 193g WiFi7 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "OPPO Find X7 Ultra",
            regex = Regex("(?:OPPO\\s*)?Find\\s*X7\\s*Ultra(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "OPPO 2024年 安卓Android ColorOS 高通CPU 骁龙8 Gen3 拍照 哈苏 快充 5G 三防 5000万像素 前置3200万像素 5000mAh 曲面屏 120Hz 2K 6.82英寸 AMOLED LTPO 100W 61w-100w 无线充电 屏幕指纹 LPDDR5X UFS 4.0 八核 双扬声器 四摄像头 光学防抖 康宁大猩猩玻璃 DC调光 支持杜比视界 支持HDR技术 510ppi 9.5mm 221g WiFi7 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 素皮后壳"
        ),
        PhoneModelSpec(
            canonicalName = "一加 13",
            regex = Regex("(?:一加|OnePlus)\\s*13(?!\\s*T)(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "一加 2024年 安卓Android ColorOS 高通CPU 骁龙 8 Elite 拍照 哈苏 游戏 AI 快充 5G 三防 5000万像素 前置3200万像素 6000mAh 曲面屏 微曲屏 120Hz 2K 6.82英寸 AMOLED LTPO 100W 61w-100w 无线充电 屏幕指纹 超声波指纹 LPDDR5X UFS 4.0 八核 双扬声器 三摄像头 光学防抖 莱茵TUV低蓝光认证 DC调光 支持杜比视界 支持HDR技术 510ppi 8.5mm 213g WiFi7 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "一加 12",
            regex = Regex("(?:一加|OnePlus)\\s*12(?!\\s*R)(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "一加 2023年 安卓Android ColorOS 高通CPU 骁龙8 Gen3 拍照 哈苏 游戏 快充 5G 6400万像素 5000万像素 前置3200万像素 5400mAh 曲面屏 120Hz 2K 6.82英寸 AMOLED LTPO 100W 61w-100w 无线充电 屏幕指纹 LPDDR5X UFS 4.0 八核 双扬声器 三摄像头 光学防抖 康宁大猩猩玻璃 DC调光 支持杜比视界 支持HDR技术 510ppi 9.15mm 220g WiFi7 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP65 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "一加 Ace 5 Pro",
            regex = Regex("(?:一加|OnePlus)\\s*Ace\\s*5\\s*Pro(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "一加 2024年 安卓Android ColorOS 高通CPU 骁龙 8 Elite 游戏 快充 5G 5000万像素 前置1600万像素及以下 6100mAh 直面屏 120Hz 2K 6.78英寸 AMOLED LTPO 100W 61w-100w 屏幕指纹 LPDDR5X UFS 4.0 八核 双扬声器 三摄像头 光学防抖 DC调光 支持杜比视界 支持HDR技术 450ppi 8.14mm 203g WiFi7 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP65 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "一加 Ace 5",
            regex = Regex("(?:一加|OnePlus)\\s*Ace\\s*5(?!\\s*Pro)(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "一加 2024年 安卓Android ColorOS 高通CPU 骁龙8 Gen3 游戏 快充 5G 5000万像素 前置1600万像素及以下 6415mAh 直面屏 120Hz 2K 6.78英寸 AMOLED LTPO 80W 61w-100w 屏幕指纹 LPDDR5X UFS 4.0 八核 双扬声器 三摄像头 光学防抖 DC调光 支持杜比视界 支持HDR技术 450ppi 8.02mm 206g WiFi7 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP65 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "一加 Ace 3 Pro",
            regex = Regex("(?:一加|OnePlus)\\s*Ace\\s*3\\s*Pro(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "一加 2024年 安卓Android ColorOS 高通CPU 骁龙8 Gen3 游戏 快充 5G 5000万像素 前置1600万像素及以下 6100mAh 曲面屏 120Hz 2K 6.78英寸 AMOLED LTPO 100W 61w-100w 屏幕指纹 LPDDR5X UFS 4.0 八核 双扬声器 三摄像头 光学防抖 康宁大猩猩玻璃 DC调光 支持杜比视界 支持HDR技术 450ppi 8.85mm 212g WiFi7 支持蓝牙 支持NFC 红外遥控 GPS导航 北斗导航 USB Type-C接口 双卡 IP65 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "三星 Galaxy S25 Ultra",
            regex = Regex("(?:三星|Samsung|Galaxy)\\s*S25\\s*Ultra(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "三星 2025年 安卓Android 高通CPU 骁龙 8 Elite 拍照 AI 快充 5G 商务 三防 2亿像素及以上 5000万像素 5000mAh 直面屏 120Hz 2K 6.9英寸 AMOLED LTPO 45W 41w-60w 无线充电 屏幕指纹 超声波指纹 面部识别 LPDDR5X UFS 4.0 八核 双扬声器 四摄像头 光学防抖 康宁大猩猩玻璃 支持HDR技术 498ppi 8.2mm 218g WiFi7 支持蓝牙 支持NFC GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "三星 Galaxy S24 Ultra",
            regex = Regex("(?:三星|Samsung|Galaxy)\\s*S24\\s*Ultra(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "三星 2024年 安卓Android 高通CPU 骁龙8 Gen3 拍照 AI 快充 5G 商务 三防 2亿像素及以上 5000万像素 5000mAh 直面屏 120Hz 2K 6.8英寸 AMOLED LTPO 45W 41w-60w 无线充电 屏幕指纹 超声波指纹 面部识别 LPDDR5X UFS 4.0 八核 双扬声器 四摄像头 光学防抖 康宁大猩猩玻璃 支持HDR技术 505ppi 8.6mm 232g WiFi7 支持蓝牙 支持NFC GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        ),
        PhoneModelSpec(
            canonicalName = "三星 Galaxy S23 Ultra",
            regex = Regex("(?:三星|Samsung|Galaxy)\\s*S23\\s*Ultra(?![a-zA-Z0-9])", RegexOption.IGNORE_CASE),
            specText = "三星 2023年 安卓Android 高通CPU 骁龙8 Gen2 拍照 快充 5G 商务 三防 2亿像素及以上 5000mAh 曲面屏 120Hz 2K 6.8英寸 AMOLED LTPO 45W 41w-60w 无线充电 屏幕指纹 超声波指纹 面部识别 LPDDR5X UFS 4.0 八核 双扬声器 四摄像头 光学防抖 康宁大猩猩玻璃 支持HDR技术 500ppi 8.9mm 234g WIFI6 支持蓝牙 支持NFC GPS导航 北斗导航 USB Type-C接口 双卡 IP68等级 玻璃后壳"
        )
    )

    fun matchModel(text: String): PhoneModelSpec? {
        if (text.isBlank()) return null
        return models.firstOrNull { it.regex.containsMatchIn(text) }
    }
}
