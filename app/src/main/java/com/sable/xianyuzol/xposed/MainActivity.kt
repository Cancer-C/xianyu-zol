package com.sable.xianyuzol.xposed

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private fun aliasComponent(): ComponentName =
        ComponentName(this, "$packageName.MainActivityAlias")

    private fun isLauncherIconVisible(): Boolean {
        val state = packageManager.getComponentEnabledSetting(aliasComponent())
        return state != PackageManager.COMPONENT_ENABLED_STATE_DISABLED
    }

    private fun setLauncherIconVisible(show: Boolean) {
        val newState = if (show) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        }
        packageManager.setComponentEnabledSetting(
            aliasComponent(),
            newState,
            PackageManager.DONT_KILL_APP
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dm = resources.displayMetrics
        fun dp(v: Int): Int = (v * dm.density + 0.5f).toInt()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#F5F7FA"))
        }

        root.addView(View(this).apply {
            setBackgroundColor(Color.parseColor("#FFE60F"))
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(5)))

        val scroll = ScrollView(this)
        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(20), dp(18), dp(24))
        }

        body.addView(TextView(this).apply {
            text = "闲鱼 ZOL 高级筛选（LSPosed 模块）"
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#111827"))
        })

        body.addView(TextView(this).apply {
            text = "版本 2.4.0 · libxposed API 102 · 作用域：com.taobao.idlefish（闲鱼）"
            textSize = 13f
            setTextColor(Color.parseColor("#1677FF"))
            setPadding(0, dp(4), 0, dp(16))
        })

        // Desktop icon visibility toggle card
        val iconCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                setColor(Color.WHITE)
                cornerRadius = dp(12).toFloat()
                setStroke(dp(1), Color.parseColor("#E5E8EF"))
            }
        }
        val iconRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val iconTextCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        iconTextCol.addView(TextView(this).apply {
            text = "在桌面显示模块图标"
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#1F2329"))
        })
        val iconStatusTv = TextView(this).apply {
            val visible = isLauncherIconVisible()
            text = if (visible) "当前状态：已显示（关闭后可从 LSPosed 模块列表点设置恢复）" else "当前状态：已隐藏（仅可通过 LSPosed 管理器打开本页）"
            textSize = 12f
            setTextColor(Color.parseColor("#646A73"))
            setPadding(0, dp(3), dp(8), 0)
        }
        iconTextCol.addView(iconStatusTv)
        iconRow.addView(iconTextCol, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))

        val iconSwitch = Switch(this).apply {
            isChecked = isLauncherIconVisible()
            setOnCheckedChangeListener { _, checked ->
                runCatching {
                    setLauncherIconVisible(checked)
                    iconStatusTv.text = if (checked) {
                        "当前状态：已显示（关闭后可从 LSPosed 模块列表点设置恢复）"
                    } else {
                        "当前状态：已隐藏（仅可通过 LSPosed 管理器打开本页）"
                    }
                    Toast.makeText(
                        this@MainActivity,
                        if (checked) "已开启桌面图标（桌面可能需 1-2 秒刷新）" else "已隐藏桌面图标，后续可从 LSPosed 管理器 → 本模块 → 设置重新打开",
                        Toast.LENGTH_LONG
                    ).show()
                }.onFailure { err ->
                    isChecked = !checked
                    Toast.makeText(this@MainActivity, "切换失败: ${err.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
        iconRow.addView(iconSwitch)
        iconCard.addView(iconRow)
        body.addView(iconCard, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(12) })

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                setColor(Color.WHITE)
                cornerRadius = dp(12).toFloat()
                setStroke(dp(1), Color.parseColor("#E5E8EF"))
            }
        }
        card.addView(TextView(this).apply {
            text = "启用与优化说明（v2.4.0）"
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#1F2329"))
            setPadding(0, 0, 0, dp(8))
        })
        card.addView(TextView(this).apply {
            text = "1. 打开 LSPosed 管理器 → 「模块」 → 启用「闲鱼ZOL模块」（作用域已固定为闲鱼）。\n" +
                "2. 强行停止并重新打开闲鱼 App，右侧会出现蓝色「ZOL筛选」悬浮球。\n" +
                "3. 点击悬浮球可配置参数：\n" +
                "   · 宽松模式（默认开启）：卖家标题没写该项参数时保留，不误杀（如标题只写「荣耀winRT，在保，白色」）\n" +
                "   · 新词条扩充：已补入荣耀 WIN RT、荣耀 WIN、小米17系列、iPhone 17 Pro系列、华为Mate 80、红米K90系列、一加15、iQOO 15、vivo X300系列、OPPO Find X9系列等 2025-2026 机型\n" +
                "   · 防误杀净化：已修复「无暗病/无进水/官方回收补贴」被误当成垃圾信息屏蔽的问题\n" +
                "   · 鱼小铺/集市深度识别：修复「闲鱼集市」标签被误删问题，新增深度扫描 userFishShopLabel / fishTags / clickParam / detailParams / utParams / 图标URL 中的 yxp、fishshop、jishi、严选、L1-L10 等特征；新增「屏蔽市场价标」与「仅看含个人闲置标」开关\n" +
                "   · 卡片标签抓包：命中列表每张卡片支持一键「复制标签JSON」，若有漏网鱼小铺可秒定位字段\n" +
                "4. 若不再需要桌面图标，直接关闭上方「在桌面显示模块图标」即可。"
            textSize = 13f
            setLineSpacing(dp(4).toFloat(), 1f)
            setTextColor(Color.parseColor("#374151"))
        })
        body.addView(card)

        val noteCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                setColor(Color.parseColor("#E6F4FF"))
                cornerRadius = dp(10).toFloat()
                setStroke(dp(1), Color.parseColor("#91CAFF"))
            }
        }
        noteCard.addView(TextView(this).apply {
            text = "兼容提示：基于 libxposed API 102（minApiVersion=102 / targetApiVersion=102）。隐藏桌面图标后，请打开 LSPosed 管理器 → 模块 → 闲鱼ZOL模块 → 右上角/菜单「设置」即可回到本页重新开启。"
            textSize = 12.5f
            setTextColor(Color.parseColor("#0958D9"))
            setLineSpacing(dp(3).toFloat(), 1f)
        })
        body.addView(noteCard, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(12) })

        val openBtn = Button(this).apply {
            text = "打开闲鱼"
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            isAllCaps = false
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                setColor(Color.parseColor("#1677FF"))
                cornerRadius = dp(10).toFloat()
            }
            setOnClickListener {
                val launch = packageManager.getLaunchIntentForPackage("com.taobao.idlefish")
                if (launch != null) {
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(launch)
                } else {
                    Toast.makeText(this@MainActivity, "未检测到已安装的闲鱼 App", Toast.LENGTH_SHORT).show()
                }
            }
        }
        body.addView(openBtn, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(46)
        ).apply { topMargin = dp(16) })

        scroll.addView(body)
        root.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        setContentView(root)
    }
}
