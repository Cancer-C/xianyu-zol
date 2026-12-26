package com.sable.xianyuzol.xposed.ui

import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.text.Editable
import android.text.InputType
import android.text.TextUtils
import android.text.TextWatcher
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import com.sable.xianyuzol.xposed.core.FilterEngine
import com.sable.xianyuzol.xposed.model.FilterDimension
import com.sable.xianyuzol.xposed.model.DisplayMode
import com.sable.xianyuzol.xposed.model.MatchLogic
import com.sable.xianyuzol.xposed.model.PresetCatalog
import com.sable.xianyuzol.xposed.model.SortOption
import java.lang.ref.WeakReference
import kotlin.math.abs

object FloatingController {
    private const val PILL_TAG = "xy_zol_lsposed_floating_pill"

    private val ZOL_BLUE = Color.parseColor("#1677FF")
    private val ZOL_BLUE_DARK = Color.parseColor("#0958D9")
    private val ZOL_BLUE_BG = Color.parseColor("#E6F4FF")
    private val XY_YELLOW = Color.parseColor("#FFE60F")
    private val TEXT_DARK = Color.parseColor("#1F2329")
    private val TEXT_MUTED = Color.parseColor("#646A73")
    private val BG_GRAY = Color.parseColor("#F5F7FA")
    private val BORDER_GRAY = Color.parseColor("#D0D5DD")
    private val DANGER_RED = Color.parseColor("#CF1322")
    private val DANGER_BG = Color.parseColor("#FFF1F0")

    private var currentActivityRef: WeakReference<Activity>? = null
    private var activeDialog: Dialog? = null

    fun onActivityResumed(activity: Activity) {
        if (activity.isFinishing || activity.isDestroyed) return
        currentActivityRef = WeakReference(activity)
        FilterEngine.init(activity)
        attachOrUpdatePill(activity)
        FilterEngine.onDataChanged = {
            currentActivityRef?.get()?.runOnUiThread {
                currentActivityRef?.get()?.let { act ->
                    if (!act.isFinishing && !act.isDestroyed) {
                        updatePillText(act)
                    }
                }
            }
        }
        FilterEngine.onZeroResultAlert = { beforeCnt, reason ->
            currentActivityRef?.get()?.runOnUiThread {
                currentActivityRef?.get()?.let { act ->
                    if (!act.isFinishing && !act.isDestroyed) {
                        val suffix = if (reason.isNotBlank()) "（主要原因: $reason）" else ""
                        Toast.makeText(
                            act,
                            "ZOL筛选：本页 $beforeCnt 件全被过滤$suffix，点悬浮球查看或清空条件",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }
    }

    fun onActivityPaused(activity: Activity) {
        if (currentActivityRef?.get() === activity) {
            activeDialog?.dismiss()
            activeDialog = null
        }
    }

    private fun shouldShowOnActivity(activity: Activity): Boolean {
        if (!FilterEngine.state.showFloatingPill) return false
        val name = activity.javaClass.name.lowercase()
        if (name.contains("splash") || name.contains("welcome") || name.contains("wxentry") || name.contains("auth")) {
            return false
        }
        if (FilterEngine.state.floatOnlySearchPage) {
            return name.contains("search") || name.contains("flutter") || name.contains("main")
        }
        return true
    }

    @SuppressLint("ClickableViewAccessibility")
    fun attachOrUpdatePill(activity: Activity) {
        val decor = activity.window?.decorView as? FrameLayout ?: return
        var pill = decor.findViewWithTag<TextView>(PILL_TAG)

        if (!shouldShowOnActivity(activity)) {
            pill?.visibility = View.GONE
            return
        }

        val dm = activity.resources.displayMetrics
        fun dp(v: Int): Int = (v * dm.density + 0.5f).toInt()

        if (pill == null) {
            pill = TextView(activity).apply {
                tag = PILL_TAG
                textSize = 12f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.WHITE)
                setPadding(dp(12), dp(7), dp(12), dp(7))
                elevation = dp(12).toFloat()
                translationZ = dp(12).toFloat()
                background = roundedRect(ZOL_BLUE, dp(20), XY_YELLOW, dp(2))
            }

            val lp = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            if (FilterEngine.state.pillX >= 0 && FilterEngine.state.pillY >= 0) {
                lp.gravity = Gravity.TOP or Gravity.START
                lp.leftMargin = FilterEngine.state.pillX.coerceIn(0, maxOf(0, dm.widthPixels - dp(96)))
                lp.topMargin = FilterEngine.state.pillY.coerceIn(dp(28), maxOf(dp(28), dm.heightPixels - dp(100)))
            } else {
                lp.gravity = Gravity.TOP or Gravity.END
                lp.topMargin = (dm.heightPixels * 0.28f).toInt()
                lp.rightMargin = dp(8)
            }

            var downX = 0f
            var downY = 0f
            var startLeft = 0
            var startTop = 0
            var moved = false
            var longPressed = false

            val longPressRunnable = Runnable {
                if (!moved) {
                    longPressed = true
                    FilterEngine.state.enabled = !FilterEngine.state.enabled
                    FilterEngine.saveToPrefs()
                    FilterEngine.reEvaluateCapturedPool()
                    val status = if (FilterEngine.state.enabled) "已开启 ZOL 实时过滤" else "已暂停 ZOL 过滤"
                    Toast.makeText(activity, status, Toast.LENGTH_SHORT).show()
                    updatePillText(activity)
                }
            }

            pill.setOnTouchListener { v, event ->
                val params = v.layoutParams as FrameLayout.LayoutParams
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> {
                        moved = false
                        longPressed = false
                        downX = event.rawX
                        downY = event.rawY
                        if (params.gravity != (Gravity.TOP or Gravity.START)) {
                            params.gravity = Gravity.TOP or Gravity.START
                            params.leftMargin = v.left
                            params.topMargin = v.top
                            params.rightMargin = 0
                            v.layoutParams = params
                        }
                        startLeft = params.leftMargin
                        startTop = params.topMargin
                        v.postDelayed(longPressRunnable, 550)
                        true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val dx = event.rawX - downX
                        val dy = event.rawY - downY
                        if (abs(dx) > dp(6) || abs(dy) > dp(6)) {
                            moved = true
                            v.removeCallbacks(longPressRunnable)
                            params.leftMargin = (startLeft + dx.toInt()).coerceIn(0, maxOf(0, dm.widthPixels - v.width))
                            params.topMargin = (startTop + dy.toInt()).coerceIn(dp(24), maxOf(dp(24), dm.heightPixels - v.height - dp(24)))
                            v.layoutParams = params
                        }
                        true
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        v.removeCallbacks(longPressRunnable)
                        if (moved) {
                            FilterEngine.state.pillX = params.leftMargin
                            FilterEngine.state.pillY = params.topMargin
                            FilterEngine.saveToPrefs()
                        } else if (!longPressed && event.actionMasked == MotionEvent.ACTION_UP) {
                            showFilterDialog(activity)
                        }
                        true
                    }
                    else -> false
                }
            }

            decor.addView(pill, lp)
        } else {
            pill.visibility = View.VISIBLE
            pill.bringToFront()
        }

        updatePillText(activity)
    }

    private fun updatePillText(activity: Activity) {
        val decor = activity.window?.decorView as? FrameLayout ?: return
        val pill = decor.findViewWithTag<TextView>(PILL_TAG) ?: return
        val matched = FilterEngine.capturedItems.count { it.matched }
        val total = FilterEngine.capturedItems.size
        val dm = activity.resources.displayMetrics
        val stroke = (2 * dm.density + 0.5f).toInt()
        val radius = (20 * dm.density + 0.5f).toInt()
        if (FilterEngine.state.enabled) {
            pill.background = roundedRect(ZOL_BLUE, radius, XY_YELLOW, stroke)
            val lb = FilterEngine.lastBatchBefore
            val la = FilterEngine.lastBatchAfter
            val lh = FilterEngine.lastBatchHardDropped
            pill.text = when {
                FilterEngine.state.displayMode == DisplayMode.PIN_MATCHED && lb > 0 -> "ZOL ✓$la 删$lh · 池$matched/$total"
                FilterEngine.state.displayMode == DisplayMode.MARK_ONLY && lb > 0 -> "ZOL标$la/$lb"
                total > 0 && lb > 0 && total > lb -> "ZOL页$la/$lb·池$matched/$total"
                total > 0 -> "ZOL筛选 $matched/$total"
                else -> "ZOL筛选"
            }
        } else {
            pill.background = roundedRect(Color.parseColor("#6B7280"), radius, Color.WHITE, stroke)
            pill.text = "ZOL暂停"
        }
    }

    private fun showFilterDialog(activity: Activity) {
        activeDialog?.dismiss()
        val dm = activity.resources.displayMetrics
        fun dp(v: Int): Int = (v * dm.density + 0.5f).toInt()

        val dialog = Dialog(activity, android.R.style.Theme_Material_Light_NoActionBar)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        activeDialog = dialog

        var currentTab = 0 // 0: 矩阵, 1: 命中/被过滤, 2: 黑名单/诊断
        var resultsSubMode = 0 // 0: 已放行, 1: 被过滤明细
        var dimSearchQuery = ""
        var expandHardware = false
        var expandDetail = false

        val root = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(BG_GRAY)
        }

        // Yellow Xianyu accent top strip
        root.addView(View(activity).apply {
            setBackgroundColor(XY_YELLOW)
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(4)))

        // Header bar
        val header = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.WHITE)
            setPadding(dp(12), dp(10), dp(10), dp(10))
        }
        header.addView(TextView(activity).apply {
            text = "ZOL筛选"
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            setPadding(dp(6), dp(2), dp(6), dp(2))
            background = roundedRect(ZOL_BLUE, dp(4))
        })
        header.addView(TextView(activity).apply {
            text = " 闲鱼高级参数矩阵"
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(TEXT_DARK)
        }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))

        val enableSwitch = Switch(activity).apply {
            isChecked = FilterEngine.state.enabled
            text = if (isChecked) "启用 " else "暂停 "
            textSize = 12f
            setTextColor(TEXT_DARK)
        }
        header.addView(enableSwitch)

        header.addView(TextView(activity).apply {
            text = "关闭"
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(ZOL_BLUE)
            setPadding(dp(10), dp(4), dp(6), dp(4))
            setOnClickListener { dialog.dismiss() }
        })
        root.addView(header)

        // Tabs bar
        val tabBar = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.WHITE)
            setPadding(dp(10), dp(0), dp(10), dp(8))
        }

        val contentScroll = ScrollView(activity)
        val contentHost = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), dp(8), dp(10), dp(18))
        }
        contentScroll.addView(contentHost, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))

        lateinit var renderAll: () -> Unit

        enableSwitch.setOnCheckedChangeListener { _, checked ->
            FilterEngine.state.enabled = checked
            enableSwitch.text = if (checked) "启用 " else "暂停 "
            FilterEngine.saveToPrefs()
            FilterEngine.reEvaluateCapturedPool()
            updatePillText(activity)
            renderAll()
        }

        val tabTitles = listOf("参数矩阵", "命中结果", "黑名单 & 诊断")
        val tabViews = mutableListOf<TextView>()
        tabTitles.forEachIndexed { idx, title ->
            val tv = TextView(activity).apply {
                text = title
                gravity = Gravity.CENTER
                textSize = 13f
                setPadding(dp(8), dp(7), dp(8), dp(7))
                setOnClickListener {
                    currentTab = idx
                    renderAll()
                }
            }
            tabViews.add(tv)
            val lp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                if (idx > 0) leftMargin = dp(6)
            }
            tabBar.addView(tv, lp)
        }
        root.addView(tabBar)

        // Pinned live status + drop-reason + active-conditions bar (never scrolls away!)
        val pinnedBar = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#FFFBE6"))
            setPadding(dp(12), dp(6), dp(12), dp(6))
        }
        val pinnedTopRow = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val pinnedStatsTv = TextView(activity).apply {
            textSize = 11.5f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(TEXT_DARK)
        }
        val pinnedReportBtn = TextView(activity).apply {
            text = "复制报告"
            textSize = 10.5f
            setTextColor(ZOL_BLUE_DARK)
            setPadding(dp(7), dp(2), dp(7), dp(2))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                setColor(Color.WHITE)
                cornerRadius = dp(4).toFloat()
                setStroke(dp(1), Color.parseColor("#91CAFF"))
            }
            setOnClickListener {
                copyToClipboard(activity, "xy_zol_report", FilterEngine.buildFilterReport())
                Toast.makeText(activity, "已复制诊断报告（含过滤原因与样本）", Toast.LENGTH_LONG).show()
            }
        }
        val pinnedDroppedBtn = TextView(activity).apply {
            text = "看被过滤"
            textSize = 10.5f
            setTextColor(DANGER_RED)
            setPadding(dp(7), dp(2), dp(7), dp(2))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                setColor(DANGER_BG)
                cornerRadius = dp(4).toFloat()
                setStroke(dp(1), Color.parseColor("#FFA39E"))
            }
            setOnClickListener {
                currentTab = 1
                resultsSubMode = 1
                renderAll()
            }
        }
        pinnedTopRow.addView(pinnedStatsTv, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        val pinnedClearPriceBtn = TextView(activity).apply {
            text = "清价格"
            textSize = 10.5f
            setTextColor(ZOL_BLUE_DARK)
            setPadding(dp(7), dp(2), dp(7), dp(2))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                setColor(ZOL_BLUE_BG)
                cornerRadius = dp(4).toFloat()
                setStroke(dp(1), Color.parseColor("#91CAFF"))
            }
            setOnClickListener {
                FilterEngine.clearPriceOnly()
                Toast.makeText(activity, "已清空价格限制", Toast.LENGTH_SHORT).show()
                renderAll()
            }
        }
        pinnedTopRow.addView(pinnedClearPriceBtn, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { rightMargin = dp(6) })
        pinnedTopRow.addView(pinnedDroppedBtn, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { rightMargin = dp(6) })
        pinnedTopRow.addView(pinnedReportBtn)
        pinnedBar.addView(pinnedTopRow)

        val pinnedReasonTv = TextView(activity).apply {
            textSize = 10.5f
            setTextColor(Color.parseColor("#B45309"))
            setPadding(0, dp(2), 0, 0)
        }
        val pinnedCondTv = TextView(activity).apply {
            textSize = 10.5f
            setTextColor(ZOL_BLUE_DARK)
            setPadding(0, dp(1), 0, 0)
        }
        pinnedBar.addView(pinnedReasonTv)
        pinnedBar.addView(pinnedCondTv)
        root.addView(pinnedBar)

        root.addView(View(activity).apply {
            setBackgroundColor(Color.parseColor("#F0E6B8"))
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)))

        root.addView(contentScroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        // Bottom action footer
        val footer = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.WHITE)
            setPadding(dp(12), dp(8), dp(12), dp(10))
        }
        val btnClear = Button(activity).apply {
            text = "清空条件"
            textSize = 12f
            isAllCaps = false
            setTextColor(DANGER_RED)
            background = roundedRect(DANGER_BG, dp(8), Color.parseColor("#FFA39E"), dp(1))
            setOnClickListener {
                FilterEngine.clearConditionsOnly()
                Toast.makeText(activity, "已清空筛选条件", Toast.LENGTH_SHORT).show()
                renderAll()
            }
        }
        val btnApply = Button(activity).apply {
            text = "保存并应用（刷新搜索生效）"
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            isAllCaps = false
            setTextColor(Color.WHITE)
            background = roundedRect(ZOL_BLUE, dp(8))
            setOnClickListener {
                FilterEngine.saveToPrefs()
                FilterEngine.reEvaluateCapturedPool()
                updatePillText(activity)
                Toast.makeText(activity, "规则已保存！在闲鱼下拉刷新或重新搜索即可实时过滤", Toast.LENGTH_LONG).show()
                dialog.dismiss()
            }
        }
        footer.addView(btnClear, LinearLayout.LayoutParams(0, dp(38), 1f).apply { rightMargin = dp(8) })
        footer.addView(btnApply, LinearLayout.LayoutParams(0, dp(38), 2f))
        root.addView(footer)

        // Helper builders
        fun makeCard(): LinearLayout = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), dp(10), dp(10), dp(10))
            background = roundedRect(Color.WHITE, dp(10), Color.parseColor("#E5E8EF"), dp(1))
        }

        fun addCardSpace() {
            contentHost.addView(View(activity), LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(8)
            ))
        }

        fun makeChipRow(items: List<View>): LinearLayout {
            val wrapper = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
            }
            val maxRowWidth = dm.widthPixels - dp(48)
            var row = LinearLayout(activity).apply { orientation = LinearLayout.HORIZONTAL }
            var usedWidth = 0

            for (v in items) {
                v.measure(
                    View.MeasureSpec.makeMeasureSpec(maxRowWidth, View.MeasureSpec.AT_MOST),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
                )
                val vw = v.measuredWidth + dp(6)
                if (usedWidth > 0 && usedWidth + vw > maxRowWidth) {
                    wrapper.addView(row, LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = dp(5) })
                    row = LinearLayout(activity).apply { orientation = LinearLayout.HORIZONTAL }
                    usedWidth = 0
                }
                row.addView(v, LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { rightMargin = dp(6) })
                usedWidth += vw
            }
            if (row.childCount > 0) {
                wrapper.addView(row)
            }
            return wrapper
        }

        fun makeChip(
            label: String,
            active: Boolean,
            dangerStyle: Boolean = false,
            dimZero: Boolean = false,
            onClick: () -> Unit
        ): TextView {
            return TextView(activity).apply {
                text = label
                textSize = 11.5f
                setPadding(dp(9), dp(5), dp(9), dp(5))
                alpha = if (!active && dimZero) 0.5f else 1f
                when {
                    active && dangerStyle -> {
                        setTextColor(DANGER_RED)
                        typeface = Typeface.DEFAULT_BOLD
                        background = roundedRect(DANGER_BG, dp(6), Color.parseColor("#FF7875"), dp(1))
                    }
                    active -> {
                        setTextColor(Color.WHITE)
                        typeface = Typeface.DEFAULT_BOLD
                        background = roundedRect(ZOL_BLUE, dp(6))
                    }
                    else -> {
                        setTextColor(TEXT_DARK)
                        background = roundedRect(Color.parseColor("#F7F8FA"), dp(6), Color.parseColor("#E2E8F0"), dp(1))
                    }
                }
                setOnClickListener { onClick() }
            }
        }

        fun renderDimensionSection(parent: LinearLayout, dim: FilterDimension) {
            parent.addView(View(activity).apply {
                setBackgroundColor(Color.parseColor("#F0F2F5"))
            }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)).apply {
                topMargin = dp(8)
                bottomMargin = dp(6)
            })

            val head = LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            head.addView(TextView(activity).apply {
                text = dim.label
                textSize = 12f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(TEXT_DARK)
            }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))

            val curLogic = FilterEngine.state.dimLogics[dim.id] ?: dim.defaultLogic
            head.addView(TextView(activity).apply {
                text = if (curLogic == MatchLogic.OR) "OR(任一)" else "AND(全含)"
                textSize = 10.5f
                setPadding(dp(6), dp(2), dp(6), dp(2))
                setTextColor(if (curLogic == MatchLogic.AND) Color.parseColor("#D4380D") else TEXT_MUTED)
                background = roundedRect(
                    if (curLogic == MatchLogic.AND) Color.parseColor("#FFF2E8") else Color.parseColor("#F2F3F5"),
                    dp(4),
                    if (curLogic == MatchLogic.AND) Color.parseColor("#FFBB96") else BORDER_GRAY,
                    dp(1)
                )
                setOnClickListener {
                    FilterEngine.state.dimLogics[dim.id] = if (curLogic == MatchLogic.OR) MatchLogic.AND else MatchLogic.OR
                    FilterEngine.saveToPrefs()
                    FilterEngine.reEvaluateCapturedPool()
                    renderAll()
                }
            })
            parent.addView(head, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(5) })

            val selectedSet = FilterEngine.state.dimSelections.getOrPut(dim.id) { linkedSetOf() }
            val chips = dim.options.map { opt ->
                val cnt = FilterEngine.countOptionHits(dim, opt.label, opt.pattern)
                val isSel = selectedSet.contains(opt.label)
                makeChip("${opt.label} ($cnt)", active = isSel, dimZero = cnt == 0) {
                    if (selectedSet.contains(opt.label)) selectedSet.remove(opt.label)
                    else selectedSet.add(opt.label)
                    FilterEngine.saveToPrefs()
                    FilterEngine.reEvaluateCapturedPool()
                    renderAll()
                }
            }
            parent.addView(makeChipRow(chips))
        }

        fun renderMatrixTab() {
            val preset = FilterEngine.getActivePreset()
            val matchedCnt = FilterEngine.capturedItems.count { it.matched }
            val totalPool = FilterEngine.capturedItems.size

            // Summary + Preset switcher card
            val topCard = makeCard()
            val activeCondCnt = FilterEngine.countActiveConditions()
            topCard.addView(TextView(activity).apply {
                text = "命中 $matchedCnt / $totalPool 件 · 已选条件 $activeCondCnt 项 · 累计拦截 ${FilterEngine.totalFilteredOutCount} 件"
                textSize = 11.5f
                typeface = if (matchedCnt == 0 && totalPool > 0) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                setTextColor(if (matchedCnt == 0 && totalPool > 0) DANGER_RED else TEXT_MUTED)
            })
            if (FilterEngine.lastReasonSummary.isNotBlank()) {
                topCard.addView(TextView(activity).apply {
                    text = "过滤原因: ${FilterEngine.lastReasonSummary}"
                    textSize = 11f
                    setTextColor(Color.parseColor("#B45309"))
                    setPadding(0, dp(3), 0, 0)
                })
            }
            val presetScroll = HorizontalScrollView(activity).apply { isHorizontalScrollBarEnabled = false }
            val presetRow = LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, dp(8), 0, 0)
            }
            PresetCatalog.presets.forEach { p ->
                val chip = makeChip(p.name, active = p.id == preset.id) {
                    FilterEngine.state.presetId = p.id
                    FilterEngine.state.dimSelections.clear()
                    FilterEngine.saveToPrefs()
                    FilterEngine.reEvaluateCapturedPool()
                    renderAll()
                }
                presetRow.addView(chip, LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { rightMargin = dp(6) })
            }
            presetScroll.addView(presetRow)
            topCard.addView(presetScroll)
            contentHost.addView(topCard)
            addCardSpace()

            // Quick search box inside dimensions
            val searchCard = makeCard()
            val searchInput = EditText(activity).apply {
                hint = "快搜参数维度（如 成色、NFC、UFS、骁龙、IP68）"
                setText(dimSearchQuery)
                setSelection(text.length)
                textSize = 12f
                isSingleLine = true
                background = roundedRect(Color.parseColor("#F8FAFC"), dp(6), BORDER_GRAY, dp(1))
                setPadding(dp(10), dp(7), dp(10), dp(7))
            }
            lateinit var rebuildDimsOnly: () -> Unit
            searchInput.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    val v = s?.toString().orEmpty()
                    if (v != dimSearchQuery) {
                        dimSearchQuery = v
                        rebuildDimsOnly()
                    }
                }
            })
            searchCard.addView(searchInput)
            contentHost.addView(searchCard)
            addCardSpace()

            // Price card
            val priceCard = makeCard()
            priceCard.addView(TextView(activity).apply {
                text = "价格区间"
                textSize = 12.5f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(TEXT_DARK)
            }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(6) })

            val priceChips = preset.priceRanges.map { pr ->
                val minS = pr.min?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() }.orEmpty()
                val maxS = pr.max?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() }.orEmpty()
                val act = FilterEngine.state.priceMin == minS && FilterEngine.state.priceMax == maxS
                makeChip(pr.label, active = act) {
                    if (act) {
                        FilterEngine.state.priceMin = ""
                        FilterEngine.state.priceMax = ""
                    } else {
                        FilterEngine.state.priceMin = minS
                        FilterEngine.state.priceMax = maxS
                    }
                    FilterEngine.saveToPrefs()
                    FilterEngine.reEvaluateCapturedPool()
                    renderAll()
                }
            }
            priceCard.addView(makeChipRow(priceChips))

            val customPriceRow = LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(8), 0, 0)
            }
            val etMin = EditText(activity).apply {
                hint = "最低价"
                inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
                setText(FilterEngine.state.priceMin)
                textSize = 12f
                background = roundedRect(Color.parseColor("#F8FAFC"), dp(6), BORDER_GRAY, dp(1))
                setPadding(dp(8), dp(5), dp(8), dp(5))
            }
            val etMax = EditText(activity).apply {
                hint = "最高价"
                inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
                setText(FilterEngine.state.priceMax)
                textSize = 12f
                background = roundedRect(Color.parseColor("#F8FAFC"), dp(6), BORDER_GRAY, dp(1))
                setPadding(dp(8), dp(5), dp(8), dp(5))
            }
            etMin.addTextChangedListener(simpleWatcher {
                FilterEngine.state.priceMin = it
                FilterEngine.saveToPrefs()
                FilterEngine.reEvaluateCapturedPool()
            })
            etMax.addTextChangedListener(simpleWatcher {
                FilterEngine.state.priceMax = it
                FilterEngine.saveToPrefs()
                FilterEngine.reEvaluateCapturedPool()
            })
            customPriceRow.addView(etMin, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            customPriceRow.addView(TextView(activity).apply { text = "  -  "; setTextColor(TEXT_MUTED) })
            customPriceRow.addView(etMax, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            priceCard.addView(customPriceRow)
            contentHost.addView(priceCard)
            addCardSpace()

            // ZOL Dimensions Card (grouped + collapsible; rebuilds in-place so search input keeps focus!)
            val dimCard = makeCard()
            rebuildDimsOnly = {
                dimCard.removeAllViews()
                val q = dimSearchQuery.trim()
                val matching = if (q.isEmpty()) preset.dimensions else preset.dimensions.filter { d ->
                    d.label.contains(q, true) || d.options.any { it.label.contains(q, true) }
                }
                val coreDims = matching.filter { it.group == "core" }
                val hwDims = matching.filter { it.group == "hardware" }
                val dtDims = matching.filter { it.group == "detail" }

                if (matching.isEmpty()) {
                    dimCard.addView(TextView(activity).apply {
                        text = "未找到包含「$q」的参数维度"
                        textSize = 12f
                        setTextColor(TEXT_MUTED)
                        setPadding(0, dp(6), 0, dp(6))
                    })
                } else {
                    coreDims.forEach { renderDimensionSection(dimCard, it) }

                    if (hwDims.isNotEmpty()) {
                        val selCount = hwDims.sumOf { d -> FilterEngine.state.dimSelections[d.id]?.size ?: 0 }
                        val isOpen = expandHardware || q.isNotEmpty()
                        val toggle = TextView(activity).apply {
                            text = "进阶硬件 / 屏幕 / 影像 / 充电（${hwDims.size}项" + (if (selCount > 0) " · 已选$selCount" else "") + "）   " + (if (isOpen) "▲ 收起" else "▼ 展开")
                            textSize = 12f
                            typeface = Typeface.DEFAULT_BOLD
                            setTextColor(ZOL_BLUE_DARK)
                            gravity = Gravity.CENTER
                            setPadding(dp(8), dp(9), dp(8), dp(9))
                            background = roundedRect(Color.parseColor("#F0F5FF"), dp(6), Color.parseColor("#ADC6FF"), dp(1))
                            setOnClickListener {
                                expandHardware = !expandHardware
                                rebuildDimsOnly()
                            }
                        }
                        dimCard.addView(toggle, LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                        ).apply { topMargin = dp(10) })
                        if (isOpen) hwDims.forEach { renderDimensionSection(dimCard, it) }
                    }

                    if (dtDims.isNotEmpty()) {
                        val selCount = dtDims.sumOf { d -> FilterEngine.state.dimSelections[d.id]?.size ?: 0 }
                        val isOpen = expandDetail || q.isNotEmpty()
                        val toggle = TextView(activity).apply {
                            text = "连接 / 接口 / 尺寸 / 机身细节（${dtDims.size}项" + (if (selCount > 0) " · 已选$selCount" else "") + "）   " + (if (isOpen) "▲ 收起" else "▼ 展开")
                            textSize = 12f
                            typeface = Typeface.DEFAULT_BOLD
                            setTextColor(ZOL_BLUE_DARK)
                            gravity = Gravity.CENTER
                            setPadding(dp(8), dp(9), dp(8), dp(9))
                            background = roundedRect(Color.parseColor("#F0F5FF"), dp(6), Color.parseColor("#ADC6FF"), dp(1))
                            setOnClickListener {
                                expandDetail = !expandDetail
                                rebuildDimsOnly()
                            }
                        }
                        dimCard.addView(toggle, LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                        ).apply { topMargin = dp(8) })
                        if (isOpen) dtDims.forEach { renderDimensionSection(dimCard, it) }
                    }
                }
            }
            rebuildDimsOnly()
            contentHost.addView(dimCard)
            addCardSpace()

            // Area facets
            val areas = FilterEngine.computeAreaCounts()
            if (areas.isNotEmpty()) {
                val areaCard = makeCard()
                areaCard.addView(TextView(activity).apply {
                    text = "发货地区（从当前已捕获商品聚合）"
                    textSize = 12.5f
                    typeface = Typeface.DEFAULT_BOLD
                    setTextColor(TEXT_DARK)
                }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(6) })
                val areaChips = areas.take(20).map { (a, c) ->
                    val sel = FilterEngine.state.selectedAreas.contains(a)
                    makeChip("$a ($c)", active = sel) {
                        if (sel) FilterEngine.state.selectedAreas.remove(a) else FilterEngine.state.selectedAreas.add(a)
                        FilterEngine.saveToPrefs()
                        FilterEngine.reEvaluateCapturedPool()
                        renderAll()
                    }
                }
                areaCard.addView(makeChipRow(areaChips))
                contentHost.addView(areaCard)
                addCardSpace()
            }

            // Anti-junk & quality switches
            val guardCard = makeCard()
            guardCard.addView(TextView(activity).apply {
                text = "显示模式（推荐「置顶命中」防单卡卡翻页）"
                textSize = 12f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(ZOL_BLUE_DARK)
            }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(5) })
            val modeChips = DisplayMode.values().map { m ->
                makeChip(m.label, active = FilterEngine.state.displayMode == m) {
                    FilterEngine.state.displayMode = m
                    FilterEngine.saveToPrefs()
                    renderAll()
                }
            }
            guardCard.addView(makeChipRow(modeChips))
            guardCard.addView(View(activity), LinearLayout.LayoutParams(1, dp(8)))

            guardCard.addView(TextView(activity).apply {
                text = "净化与防坑"
                textSize = 12.5f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(TEXT_DARK)
            }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(6) })

            val guardChips = mutableListOf<View>()
            PresetCatalog.junkRules.forEach { rule ->
                val act = FilterEngine.state.enabledJunkRuleIds.contains(rule.id)
                guardChips.add(makeChip(rule.label, active = act, dangerStyle = true) {
                    if (act) FilterEngine.state.enabledJunkRuleIds.remove(rule.id) else FilterEngine.state.enabledJunkRuleIds.add(rule.id)
                    FilterEngine.saveToPrefs()
                    FilterEngine.reEvaluateCapturedPool()
                    renderAll()
                })
            }
            guardChips.add(makeChip("仅看包邮", active = FilterEngine.state.onlyFreeShip) {
                FilterEngine.state.onlyFreeShip = !FilterEngine.state.onlyFreeShip
                FilterEngine.saveToPrefs(); FilterEngine.reEvaluateCapturedPool(); renderAll()
            })
            guardChips.add(makeChip("屏蔽鱼小铺/集市/严选/假货包赔", active = FilterEngine.state.onlyPersonal) {
                FilterEngine.state.onlyPersonal = !FilterEngine.state.onlyPersonal
                FilterEngine.saveToPrefs(); FilterEngine.reEvaluateCapturedPool(); renderAll()
            })
            guardChips.add(makeChip("屏蔽市场价标", active = FilterEngine.state.blockMarketPrice) {
                FilterEngine.state.blockMarketPrice = !FilterEngine.state.blockMarketPrice
                FilterEngine.saveToPrefs(); FilterEngine.reEvaluateCapturedPool(); renderAll()
            })
            guardChips.add(makeChip("仅看含个人闲置标(严格)", active = FilterEngine.state.strictPersonalOnly) {
                FilterEngine.state.strictPersonalOnly = !FilterEngine.state.strictPersonalOnly
                FilterEngine.saveToPrefs(); FilterEngine.reEvaluateCapturedPool(); renderAll()
            })
            guardChips.add(makeChip("同一卖家去重", active = FilterEngine.state.dedupSeller) {
                FilterEngine.state.dedupSeller = !FilterEngine.state.dedupSeller
                FilterEngine.saveToPrefs(); FilterEngine.reEvaluateCapturedPool(); renderAll()
            })
            guardChips.add(makeChip("机型参数自动补全(85款)", active = FilterEngine.state.autoEnrichSpecs) {
                FilterEngine.state.autoEnrichSpecs = !FilterEngine.state.autoEnrichSpecs
                FilterEngine.saveToPrefs(); FilterEngine.reEvaluateCapturedPool(); renderAll()
            })
            guardChips.add(makeChip("宽松模式(未标参数保留)", active = FilterEngine.state.smartSoftMatch) {
                FilterEngine.state.smartSoftMatch = !FilterEngine.state.smartSoftMatch
                FilterEngine.saveToPrefs(); FilterEngine.reEvaluateCapturedPool(); renderAll()
            })
            guardChips.add(makeChip("严格只显勾选品牌", active = FilterEngine.state.strictBrandOnly) {
                FilterEngine.state.strictBrandOnly = !FilterEngine.state.strictBrandOnly
                FilterEngine.saveToPrefs(); FilterEngine.reEvaluateCapturedPool(); renderAll()
            })
            guardChips.add(makeChip("屏蔽推广AD", active = FilterEngine.state.blockAlimamaAd, dangerStyle = true) {
                FilterEngine.state.blockAlimamaAd = !FilterEngine.state.blockAlimamaAd
                FilterEngine.saveToPrefs(); FilterEngine.reEvaluateCapturedPool(); renderAll()
            })
            guardChips.add(makeChip("标题前标注[✓/原因]", active = FilterEngine.state.tagTitlesInFeed) {
                FilterEngine.state.tagTitlesInFeed = !FilterEngine.state.tagTitlesInFeed
                FilterEngine.saveToPrefs(); renderAll()
            })
            guardChips.add(makeChip("新搜索自动清空旧池", active = FilterEngine.state.autoResetPoolOnNewSearch) {
                FilterEngine.state.autoResetPoolOnNewSearch = !FilterEngine.state.autoResetPoolOnNewSearch
                FilterEngine.saveToPrefs(); renderAll()
            })
            guardCard.addView(makeChipRow(guardChips))
            contentHost.addView(guardCard)
            addCardSpace()

            // Keywords & Want Count & Sort
            val kwCard = makeCard()
            kwCard.addView(TextView(activity).apply {
                text = "精准词与排序（修改后下次搜索/刷新生效）"
                textSize = 12.5f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(TEXT_DARK)
            }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(6) })

            val incRow = LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            val etInc = EditText(activity).apply {
                hint = "必含词（空格分隔）"
                setText(FilterEngine.state.includeWords)
                textSize = 12f
                background = roundedRect(Color.parseColor("#F8FAFC"), dp(6), BORDER_GRAY, dp(1))
                setPadding(dp(8), dp(6), dp(8), dp(6))
            }
            etInc.addTextChangedListener(simpleWatcher {
                FilterEngine.state.includeWords = it
                FilterEngine.saveToPrefs(); FilterEngine.reEvaluateCapturedPool()
            })
            val incLogicBtn = makeChip(FilterEngine.state.includeLogic.name, active = FilterEngine.state.includeLogic == MatchLogic.AND) {
                FilterEngine.state.includeLogic = if (FilterEngine.state.includeLogic == MatchLogic.AND) MatchLogic.OR else MatchLogic.AND
                FilterEngine.saveToPrefs(); FilterEngine.reEvaluateCapturedPool(); renderAll()
            }
            incRow.addView(etInc, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { rightMargin = dp(6) })
            incRow.addView(incLogicBtn)
            kwCard.addView(incRow)

            val etExc = EditText(activity).apply {
                hint = "排除词（空格分隔，如 战损 换屏 引流）"
                setText(FilterEngine.state.excludeWords)
                textSize = 12f
                background = roundedRect(Color.parseColor("#F8FAFC"), dp(6), BORDER_GRAY, dp(1))
                setPadding(dp(8), dp(6), dp(8), dp(6))
            }
            etExc.addTextChangedListener(simpleWatcher {
                FilterEngine.state.excludeWords = it
                FilterEngine.saveToPrefs(); FilterEngine.reEvaluateCapturedPool()
            })
            kwCard.addView(etExc, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(6) })

            val wantRow = LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(6), 0, dp(8))
            }
            val etWMin = EditText(activity).apply {
                hint = "想要数 >="
                inputType = InputType.TYPE_CLASS_NUMBER
                setText(FilterEngine.state.wantMin)
                textSize = 12f
                background = roundedRect(Color.parseColor("#F8FAFC"), dp(6), BORDER_GRAY, dp(1))
                setPadding(dp(8), dp(5), dp(8), dp(5))
            }
            val etWMax = EditText(activity).apply {
                hint = "想要数 <="
                inputType = InputType.TYPE_CLASS_NUMBER
                setText(FilterEngine.state.wantMax)
                textSize = 12f
                background = roundedRect(Color.parseColor("#F8FAFC"), dp(6), BORDER_GRAY, dp(1))
                setPadding(dp(8), dp(5), dp(8), dp(5))
            }
            etWMin.addTextChangedListener(simpleWatcher {
                FilterEngine.state.wantMin = it; FilterEngine.saveToPrefs(); FilterEngine.reEvaluateCapturedPool()
            })
            etWMax.addTextChangedListener(simpleWatcher {
                FilterEngine.state.wantMax = it; FilterEngine.saveToPrefs(); FilterEngine.reEvaluateCapturedPool()
            })
            wantRow.addView(etWMin, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            wantRow.addView(TextView(activity).apply { text = "  -  "; setTextColor(TEXT_MUTED) })
            wantRow.addView(etWMax, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            kwCard.addView(wantRow)

            val sortChips = SortOption.values().map { opt ->
                makeChip(opt.label, active = FilterEngine.state.sortOption == opt) {
                    FilterEngine.state.sortOption = opt
                    FilterEngine.saveToPrefs()
                    FilterEngine.reEvaluateCapturedPool()
                    renderAll()
                }
            }
            kwCard.addView(makeChipRow(sortChips))
            contentHost.addView(kwCard)
        }

        fun renderResultsTab() {
            val matched = FilterEngine.getSortedMatchedItems()
            val dropped = FilterEngine.getDroppedItems()
            val showingDropped = resultsSubMode == 1
            val displayList = if (showingDropped) dropped else matched

            val toolbar = makeCard()
            val modeChips = listOf(
                makeChip("已放行 (${matched.size})", active = !showingDropped) {
                    resultsSubMode = 0
                    renderAll()
                },
                makeChip("被过滤明细 (${dropped.size})", active = showingDropped, dangerStyle = true) {
                    resultsSubMode = 1
                    renderAll()
                },
                makeChip("载入演示样本", active = false) {
                    FilterEngine.loadDemoSamples()
                    renderAll()
                },
                makeChip("清空缓存", active = false) {
                    FilterEngine.capturedItems.clear()
                    FilterEngine.lastReasonSummary = ""
                    FilterEngine.onDataChanged?.invoke()
                    renderAll()
                }
            )
            toolbar.addView(makeChipRow(modeChips))
            toolbar.addView(TextView(activity).apply {
                text = if (showingDropped) {
                    "以下商品被当前条件过滤掉，每张卡片红底标签就是被屏蔽的真实原因："
                } else {
                    "当前池共捕获 ${FilterEngine.capturedItems.size} 件，符合条件 ${matched.size} 件："
                }
                textSize = 11f
                setTextColor(TEXT_MUTED)
                setPadding(0, dp(6), 0, 0)
            })
            contentHost.addView(toolbar)
            addCardSpace()

            if (displayList.isEmpty()) {
                val empty = makeCard()
                empty.addView(TextView(activity).apply {
                    text = if (showingDropped) {
                        "目前没有被过滤的商品。"
                    } else {
                        val reasonHint = if (FilterEngine.lastReasonSummary.isNotBlank()) "\n过滤原因：${FilterEngine.lastReasonSummary}" else ""
                        "暂无匹配商品（当前池 ${FilterEngine.capturedItems.size} 件，生效条件 ${FilterEngine.countActiveConditions()} 项）。$reasonHint\n可点击上方「被过滤明细」查看原因，或点左下角「清空条件」。"
                    }
                    textSize = 12.5f
                    setTextColor(TEXT_MUTED)
                    gravity = Gravity.CENTER
                    setPadding(dp(12), dp(22), dp(12), dp(22))
                })
                contentHost.addView(empty)
                return
            }

            displayList.forEach { item ->
                val card = makeCard()
                card.addView(TextView(activity).apply {
                    text = item.title
                    textSize = 13f
                    typeface = Typeface.DEFAULT_BOLD
                    setTextColor(TEXT_DARK)
                    maxLines = 2
                    ellipsize = TextUtils.TruncateAt.END
                })

                val metaRow = LinearLayout(activity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(0, dp(4), 0, dp(4))
                }
                metaRow.addView(TextView(activity).apply {
                    text = if (item.price != null) {
                        if (item.price % 1.0 == 0.0) "¥${item.price.toInt()}" else "¥${item.price}"
                    } else "价格未知"
                    textSize = 15f
                    typeface = Typeface.DEFAULT_BOLD
                    setTextColor(Color.parseColor("#E11D48"))
                })
                metaRow.addView(TextView(activity).apply {
                    val parts = mutableListOf<String>()
                    item.wantCount?.let { parts.add("${it}人想要") }
                    if (item.area.isNotBlank()) parts.add(item.area)
                    if (item.sellerNick.isNotBlank()) parts.add(item.sellerNick)
                    text = "   " + parts.joinToString(" · ")
                    textSize = 11.5f
                    setTextColor(TEXT_MUTED)
                })
                card.addView(metaRow)

                val badges = mutableListOf<View>()
                if (!item.matched && !item.dropReason.isNullOrBlank()) {
                    badges.add(TextView(activity).apply {
                        text = "被过滤原因: ${item.dropReason}"
                        textSize = 10.5f
                        typeface = Typeface.DEFAULT_BOLD
                        setTextColor(DANGER_RED)
                        setPadding(dp(6), dp(2), dp(6), dp(2))
                        background = roundedRect(DANGER_BG, dp(4), Color.parseColor("#FF7875"), dp(1))
                    })
                }
                if (!item.primaryBrand.isNullOrBlank()) {
                    badges.add(TextView(activity).apply {
                        text = "品牌:${item.primaryBrand}"
                        textSize = 10.5f
                        setTextColor(Color.parseColor("#0958D9"))
                        setPadding(dp(6), dp(2), dp(6), dp(2))
                        background = roundedRect(Color.parseColor("#E6F4FF"), dp(4))
                    })
                }
                if (!item.matchedModelName.isNullOrBlank()) {
                    badges.add(TextView(activity).apply {
                        text = "ZOL补全: ${item.matchedModelName}"
                        textSize = 10.5f
                        setTextColor(Color.parseColor("#1D39C4"))
                        setPadding(dp(6), dp(2), dp(6), dp(2))
                        background = roundedRect(Color.parseColor("#F0F5FF"), dp(4))
                    })
                }
                if (item.freeShip) {
                    badges.add(TextView(activity).apply {
                        text = "包邮"
                        textSize = 10.5f
                        setTextColor(ZOL_BLUE)
                        setPadding(dp(6), dp(2), dp(6), dp(2))
                        background = roundedRect(ZOL_BLUE_BG, dp(4))
                    })
                }
                if (item.isAd) {
                    badges.add(TextView(activity).apply {
                        text = "推广广告(AD)"
                        textSize = 10.5f
                        setTextColor(DANGER_RED)
                        setPadding(dp(6), dp(2), dp(6), dp(2))
                        background = roundedRect(DANGER_BG, dp(4))
                    })
                }
                if (item.proSeller) {
                    badges.add(TextView(activity).apply {
                        text = "商家/鱼小铺/集市" + (if (item.sellerSignals.isNotBlank()) " (${item.sellerSignals.take(18)})" else "")
                        textSize = 10.5f
                        setTextColor(Color.parseColor("#D46B08"))
                        setPadding(dp(6), dp(2), dp(6), dp(2))
                        background = roundedRect(Color.parseColor("#FFF7E6"), dp(4))
                    })
                } else if (item.isExplicitPersonal) {
                    badges.add(TextView(activity).apply {
                        text = "含个人闲置标"
                        textSize = 10.5f
                        setTextColor(Color.parseColor("#237804"))
                        setPadding(dp(6), dp(2), dp(6), dp(2))
                        background = roundedRect(Color.parseColor("#F6FFED"), dp(4))
                    })
                }
                if (item.hasMarketPrice) {
                    badges.add(TextView(activity).apply {
                        text = "含市场价标"
                        textSize = 10.5f
                        setTextColor(Color.parseColor("#AD4E00"))
                        setPadding(dp(6), dp(2), dp(6), dp(2))
                        background = roundedRect(Color.parseColor("#FFFBE6"), dp(4))
                    })
                }
                if (badges.isNotEmpty()) card.addView(makeChipRow(badges))

                val acts = LinearLayout(activity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.END
                    setPadding(0, dp(6), 0, 0)
                }
                if (item.rawMetaSnapshot.isNotBlank()) {
                    acts.addView(makeChip("复制标签JSON", active = false) {
                        copyToClipboard(activity, "xy_zol_item_meta", "id=${item.itemId}\ntitle=${item.title}\nsig=${item.sellerSignals}\nmeta=${item.rawMetaSnapshot}")
                        Toast.makeText(activity, "已复制该商品原始标签 JSON，若漏拦可直接粘贴反馈", Toast.LENGTH_LONG).show()
                    }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { rightMargin = dp(8) })
                }

                acts.addView(makeChip("拉黑卖家", active = false, dangerStyle = true) {
                    val key = item.sellerId.ifBlank { item.sellerNick }
                    if (key.isBlank()) {
                        Toast.makeText(activity, "未识别到卖家标识", Toast.LENGTH_SHORT).show()
                    } else {
                        FilterEngine.state.blockedSellers[key] = item.sellerNick.ifBlank { key }
                        FilterEngine.saveToPrefs()
                        FilterEngine.reEvaluateCapturedPool()
                        Toast.makeText(activity, "已拉黑卖家: ${item.sellerNick.ifBlank { key }}", Toast.LENGTH_SHORT).show()
                        renderAll()
                    }
                }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { rightMargin = dp(8) })

                acts.addView(makeChip("去详情页", active = true) {
                    val numericId = Regex("\\d{6,}").find(item.itemId)?.value
                    if (numericId != null) {
                        runCatching {
                            activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("fleamarket://item?id=$numericId")))
                            dialog.dismiss()
                        }.onFailure {
                            Toast.makeText(activity, "打开失败: ${it.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                })
                card.addView(acts)
                contentHost.addView(card)
                addCardSpace()
            }
        }

        fun renderDiagTab() {
            // Backup / Restore & Settings card
            val cfgCard = makeCard()
            cfgCard.addView(TextView(activity).apply {
                text = "模块设置与备份（剪贴板 JSON）"
                textSize = 12.5f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(TEXT_DARK)
            }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(6) })

            val onlySearchSwitch = Switch(activity).apply {
                text = "仅在搜索/Flutter/主界面显示悬浮球"
                textSize = 12f
                isChecked = FilterEngine.state.floatOnlySearchPage
                setOnCheckedChangeListener { _, checked ->
                    FilterEngine.state.floatOnlySearchPage = checked
                    FilterEngine.saveToPrefs()
                    attachOrUpdatePill(activity)
                }
            }
            cfgCard.addView(onlySearchSwitch)
            cfgCard.addView(TextView(activity).apply {
                text = "桌面图标隐藏开关：请前往 LSPosed 管理器 → 本模块 →「设置」中关闭「在桌面显示模块图标」。"
                textSize = 11f
                setTextColor(TEXT_MUTED)
                setPadding(0, dp(4), 0, 0)
            })

            val cfgChips = listOf(
                makeChip("复制配置JSON", active = false) {
                    copyToClipboard(activity, "xy_zol_config", FilterEngine.exportConfigJson())
                    Toast.makeText(activity, "配置 JSON 已复制到剪贴板", Toast.LENGTH_SHORT).show()
                },
                makeChip("从剪贴板导入JSON", active = false) {
                    val clip = readClipboard(activity)
                    if (clip.isBlank()) {
                        Toast.makeText(activity, "剪贴板为空", Toast.LENGTH_SHORT).show()
                    } else {
                        FilterEngine.importConfigJson(clip)
                            .onSuccess {
                                Toast.makeText(activity, "配置导入成功！", Toast.LENGTH_SHORT).show()
                                renderAll()
                            }
                            .onFailure {
                                Toast.makeText(activity, "导入失败: ${it.message}", Toast.LENGTH_LONG).show()
                            }
                    }
                },
                makeChip("编辑自定义规则", active = false) {
                    showCustomRuleEditor(activity) { renderAll() }
                }
            )
            cfgCard.addView(View(activity), LinearLayout.LayoutParams(1, dp(8)))
            cfgCard.addView(makeChipRow(cfgChips))
            contentHost.addView(cfgCard)
            addCardSpace()

            // Blacklist card
            val blCard = makeCard()
            blCard.addView(TextView(activity).apply {
                text = "已拉黑卖家（${FilterEngine.state.blockedSellers.size}）"
                textSize = 12.5f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(TEXT_DARK)
            }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(6) })

            val addBlRow = LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            val etBl = EditText(activity).apply {
                hint = "手动输入卖家昵称或ID"
                textSize = 12f
                background = roundedRect(Color.parseColor("#F8FAFC"), dp(6), BORDER_GRAY, dp(1))
                setPadding(dp(8), dp(5), dp(8), dp(5))
            }
            addBlRow.addView(etBl, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { rightMargin = dp(6) })
            addBlRow.addView(makeChip("添加拉黑", active = true) {
                val key = etBl.text.toString().trim()
                if (key.isNotEmpty()) {
                    FilterEngine.state.blockedSellers[key] = key
                    FilterEngine.saveToPrefs()
                    FilterEngine.reEvaluateCapturedPool()
                    renderAll()
                }
            })
            blCard.addView(addBlRow)

            if (FilterEngine.state.blockedSellers.isNotEmpty()) {
                val blChips = FilterEngine.state.blockedSellers.entries.map { (k, name) ->
                    makeChip("$name ×", active = true, dangerStyle = true) {
                        FilterEngine.state.blockedSellers.remove(k)
                        FilterEngine.saveToPrefs()
                        FilterEngine.reEvaluateCapturedPool()
                        renderAll()
                    }
                }
                blCard.addView(View(activity), LinearLayout.LayoutParams(1, dp(6)))
                blCard.addView(makeChipRow(blChips))
            }
            contentHost.addView(blCard)
            addCardSpace()

            // Hook Diagnostics card
            val diagCard = makeCard()
            val diagHeader = LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            diagHeader.addView(TextView(activity).apply {
                text = "Hook 运行诊断（${FilterEngine.mtopHookStatus}）"
                textSize = 12f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(TEXT_DARK)
            }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            diagHeader.addView(makeChip("复制日志", active = false) {
                copyToClipboard(activity, "xy_zol_diag", FilterEngine.diagLogs.joinToString("\n"))
                Toast.makeText(activity, "诊断日志已复制", Toast.LENGTH_SHORT).show()
            })
            diagCard.addView(diagHeader)

            diagCard.addView(TextView(activity).apply {
                text = if (FilterEngine.diagLogs.isEmpty()) "暂无日志" else FilterEngine.diagLogs.take(40).joinToString("\n")
                textSize = 10.5f
                typeface = Typeface.MONOSPACE
                setTextColor(Color.parseColor("#374151"))
                setPadding(dp(8), dp(8), dp(8), dp(8))
                background = roundedRect(Color.parseColor("#F8FAFC"), dp(6), Color.parseColor("#E5E8EF"), dp(1))
            }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(6) })
            contentHost.addView(diagCard)
        }

        renderAll = {
            tabViews.forEachIndexed { i, tv ->
                val isSel = i == currentTab
                tv.setTextColor(if (isSel) Color.WHITE else TEXT_DARK)
                tv.typeface = if (isSel) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                tv.background = roundedRect(
                    if (isSel) ZOL_BLUE else Color.parseColor("#F2F3F5"),
                    dp(8)
                )
            }
            val totalCnt = FilterEngine.capturedItems.size
            val matchedCnt = FilterEngine.capturedItems.count { it.matched }
            val droppedCnt = totalCnt - matchedCnt
            val activeCondCnt = FilterEngine.countActiveConditions()
            tabViews[1].text = "结果 ($matchedCnt/$droppedCnt)"

            val lbText = if (FilterEngine.lastBatchBefore > 0) "本页命中 ${FilterEngine.lastBatchAfter}/${FilterEngine.lastBatchBefore}（删${FilterEngine.lastBatchHardDropped}/后${FilterEngine.lastBatchSoftDemoted}） · " else ""
            pinnedStatsTv.text = "${lbText}池 $matchedCnt/$totalCnt · 条件 $activeCondCnt 项"
            pinnedClearPriceBtn.visibility = if (FilterEngine.state.priceMin.isNotBlank() || FilterEngine.state.priceMax.isNotBlank()) View.VISIBLE else View.GONE
            pinnedStatsTv.setTextColor(if (matchedCnt == 0 && totalCnt > 0) DANGER_RED else TEXT_DARK)
            pinnedDroppedBtn.text = "看被过滤($droppedCnt)"
            pinnedDroppedBtn.visibility = if (droppedCnt > 0) View.VISIBLE else View.GONE

            val reasonSum = FilterEngine.lastReasonSummary
            if (reasonSum.isNotBlank() && droppedCnt > 0) {
                val pageTip = if (FilterEngine.lastBatchBefore >= 6 && FilterEngine.lastBatchAfter <= 2) "（本页条件较严，建议搜具体机型或上滑加载更多）" else ""
                pinnedReasonTv.text = "累计原因: $reasonSum$pageTip"
                pinnedReasonTv.visibility = View.VISIBLE
            } else {
                pinnedReasonTv.visibility = View.GONE
            }

            val condSum = FilterEngine.activeConditionsSummary()
            if (condSum.isNotBlank()) {
                pinnedCondTv.text = "当前条件: $condSum"
                pinnedCondTv.visibility = View.VISIBLE
            } else {
                pinnedCondTv.text = "当前条件: 仅基础防坑净化（未勾选价格/成色/参数）"
                pinnedCondTv.visibility = View.VISIBLE
            }

            val savedScrollY = contentScroll.scrollY
            contentHost.removeAllViews()
            when (currentTab) {
                0 -> renderMatrixTab()
                1 -> renderResultsTab()
                else -> renderDiagTab()
            }
            contentScroll.post { contentScroll.scrollTo(0, savedScrollY) }
            updatePillText(activity)
        }

        renderAll()

        dialog.setContentView(root)
        dialog.window?.apply {
            setLayout(WindowManager.LayoutParams.MATCH_PARENT, (dm.heightPixels * 0.88f).toInt())
            setGravity(Gravity.BOTTOM)
        }
        dialog.show()
    }

    private fun showCustomRuleEditor(activity: Activity, onSaved: () -> Unit) {
        val preset = FilterEngine.getActivePreset()
        val edit = EditText(activity).apply {
            setText(PresetCatalog.dimensionsToJson(preset.dimensions))
            textSize = 11f
            typeface = Typeface.MONOSPACE
            gravity = Gravity.TOP or Gravity.START
            minLines = 10
            maxLines = 18
        }
        val scroll = ScrollView(activity).apply { addView(edit) }
        AlertDialog.Builder(activity)
            .setTitle("自定义「${preset.name}」参数规则 JSON")
            .setView(scroll)
            .setNeutralButton("恢复默认") { _, _ ->
                FilterEngine.state.customDimJsonMap.remove(preset.id)
                FilterEngine.state.dimSelections.clear()
                FilterEngine.saveToPrefs()
                FilterEngine.reEvaluateCapturedPool()
                onSaved()
            }
            .setNegativeButton("取消", null)
            .setPositiveButton("保存") { _, _ ->
                val raw = edit.text.toString().trim()
                runCatching {
                    if (raw.isEmpty()) FilterEngine.state.customDimJsonMap.remove(preset.id)
                    else {
                        PresetCatalog.dimensionsFromJson(raw)
                        FilterEngine.state.customDimJsonMap[preset.id] = raw
                    }
                    FilterEngine.state.dimSelections.clear()
                    FilterEngine.saveToPrefs()
                    FilterEngine.reEvaluateCapturedPool()
                }.onSuccess {
                    Toast.makeText(activity, "规则已更新", Toast.LENGTH_SHORT).show()
                    onSaved()
                }.onFailure {
                    Toast.makeText(activity, "JSON格式错误: ${it.message}", Toast.LENGTH_LONG).show()
                }
            }
            .show()
    }

    private fun roundedRect(fill: Int, radiusPx: Int, strokeColor: Int = 0, strokeWidthPx: Int = 0): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(fill)
            cornerRadius = radiusPx.toFloat()
            if (strokeWidthPx > 0) setStroke(strokeWidthPx, strokeColor)
        }
    }

    private fun simpleWatcher(onChanged: (String) -> Unit): TextWatcher = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        override fun afterTextChanged(s: Editable?) {
            onChanged(s?.toString().orEmpty())
        }
    }

    private fun copyToClipboard(context: Context, label: String, text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    private fun readClipboard(context: Context): String {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return ""
        return cm.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
    }
}
