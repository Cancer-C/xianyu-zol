package com.sable.xianyuzol.xposed

import android.app.Activity
import android.content.Intent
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
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dm = resources.displayMetrics
        fun dp(v: Int): Int = (v * dm.density + 0.5f).toInt()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#F5F7FA"))
        }

        // Top yellow strip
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
            text = "版本 2.1.1 · libxposed API 102 · 作用域：com.taobao.idlefish（闲鱼）"
            textSize = 13f
            setTextColor(Color.parseColor("#1677FF"))
            setPadding(0, dp(4), 0, dp(16))
        })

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
            text = "启用步骤"
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#1F2329"))
            setPadding(0, 0, 0, dp(8))
        })
        card.addView(TextView(this).apply {
            text = "1. 打开 LSPosed 管理器 → 「模块」 → 启用「闲鱼ZOL模块」。\n" +
                "2. 作用域已通过 staticScope 固定为「闲鱼（com.taobao.idlefish）」。\n" +
                "3. 强行停止并重新打开闲鱼 App。\n" +
                "4. 进入闲鱼后即可看到右侧可拖动的蓝色「ZOL筛选」悬浮球：\n" +
                "   · 单击：展开 46 项手机参数矩阵 / 9 档几几成新 / 命中列表 / 诊断日志\n" +
                "   · 长按：一键暂停 / 恢复实时过滤\n" +
                "   · 拖动：自由调整悬浮球位置并自动记住\n" +
                "5. 在闲鱼内搜索商品并下拉刷新，符合条件的内容会被实时筛选，垃圾/引流/黑名单卖家将被直接隐藏。"
            textSize = 13.5f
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
            text = "兼容提示：本模块已迁移至现代 libxposed API 102（META-INF/xposed/* 配置，minApiVersion=102 / targetApiVersion=102），需要支持 API 102 的 LSPosed 2.2+ / Vector 2.2+ 框架。配置直接保存在闲鱼私有目录内，无需额外悬浮窗或存储权限。\n\n" +
                "若某新版闲鱼未触发过滤，请点击悬浮球 → 「黑名单 & 诊断」 → 「复制日志」发给开发者排查具体 MTOP 方法签名。"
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
