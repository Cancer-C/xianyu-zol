package com.sable.xianyuzol.xposed

import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.util.Log
import com.sable.xianyuzol.xposed.core.FilterEngine
import com.sable.xianyuzol.xposed.core.MtopJsonFilter
import com.sable.xianyuzol.xposed.ui.FloatingController
import io.github.libxposed.api.XposedInterface
import io.github.libxposed.api.XposedModule
import io.github.libxposed.api.XposedModuleInterface
import org.json.JSONObject
import java.lang.reflect.Field
import java.lang.reflect.Modifier
import java.nio.charset.StandardCharsets
import java.util.Collections
import java.util.WeakHashMap

class XianyuZolHook : XposedModule() {

    companion object {
        private const val TARGET_PKG = "com.taobao.idlefish"
        private const val TAG = "XianyuZOL"

        private val reentrancyGuard = ThreadLocal<Boolean>()
        private val processedResponses: MutableMap<Any, Boolean> =
            Collections.synchronizedMap(WeakHashMap())
        private val hookedClassLoaders: MutableMap<ClassLoader, Boolean> =
            Collections.synchronizedMap(WeakHashMap())
        private val observedApis: MutableSet<String> = Collections.synchronizedSet(linkedSetOf())
        @Volatile private var appHookInstalled = false
        @Volatile private var lifecycleRegistered = false
        @Volatile private var mtopHooksInstalled = false
    }

    override fun onModuleLoaded(param: XposedModuleInterface.ModuleLoadedParam) {
        if (param.isSystemServer) return
        log(
            Log.INFO,
            TAG,
            "模块已加载: process=${param.processName}, framework=${getFrameworkName()} ${getFrameworkVersion()} (API ${getApiVersion()})"
        )
    }

    override fun onPackageReady(param: XposedModuleInterface.PackageReadyParam) {
        if (param.packageName != TARGET_PKG) return
        val cl = param.classLoader
        if (hookedClassLoaders.put(cl, true) != null) return

        log(Log.INFO, TAG, "目标包就绪: ${param.packageName}, isFirst=${param.isFirstPackage}")
        FilterEngine.mtopHookStatus = "API ${getApiVersion()} 初始化中"
        FilterEngine.logDiag("API 102 onPackageReady: ${param.packageName} (框架 ${getFrameworkName()} ${getFrameworkVersion()})")

        // 1. Hook Application.onCreate to init config and register floating pill lifecycle callbacks
        installApplicationLifecycleHook()

        // 2. Install MtopResponse hooks immediately using target app ClassLoader
        installMtopHooks(cl)
    }

    private fun installApplicationLifecycleHook() {
        if (appHookInstalled) return
        appHookInstalled = true
        runCatching {
            val onCreateMethod = Application::class.java.getDeclaredMethod("onCreate")
            hook(onCreateMethod)
                .setId("xy_zol_app_oncreate")
                .setPriority(XposedInterface.PRIORITY_DEFAULT)
                .setExceptionMode(XposedInterface.ExceptionMode.DEFAULT)
                .intercept { chain ->
                    val result = chain.proceed()
                    val app = chain.thisObject as? Application
                    if (app != null && !lifecycleRegistered) {
                        lifecycleRegistered = true
                        FilterEngine.init(app)
                        FilterEngine.logDiag("已挂载至 ${app.packageName} (${app.applicationInfo.processName})")
                        if (!mtopHooksInstalled) {
                            installMtopHooks(app.classLoader)
                        }
                        app.registerActivityLifecycleCallbacks(object : Application.ActivityLifecycleCallbacks {
                            override fun onActivityCreated(a: Activity, savedInstanceState: Bundle?) {}
                            override fun onActivityStarted(a: Activity) {}
                            override fun onActivityResumed(a: Activity) {
                                runCatching { FloatingController.onActivityResumed(a) }
                            }
                            override fun onActivityPaused(a: Activity) {
                                runCatching { FloatingController.onActivityPaused(a) }
                            }
                            override fun onActivityStopped(a: Activity) {}
                            override fun onActivitySaveInstanceState(a: Activity, outState: Bundle) {}
                            override fun onActivityDestroyed(a: Activity) {}
                        })
                    }
                    result
                }
        }.onFailure { t ->
            appHookInstalled = false
            log(Log.ERROR, TAG, "Hook Application.onCreate 失败", t)
            FilterEngine.logDiag("Hook Application.onCreate 失败: ${t.message}")
        }
    }

    private fun installMtopHooks(classLoader: ClassLoader) {
        val mtopRespClass = findClassOrNull("mtopsdk.mtop.domain.MtopResponse", classLoader)
        if (mtopRespClass == null) {
            FilterEngine.mtopHookStatus = "未找到 MtopResponse 类"
            FilterEngine.logDiag("ClassLoader 中未找到 mtopsdk.mtop.domain.MtopResponse（将在 Application.onCreate 后重试）")
            return
        }

        if (mtopHooksInstalled) return
        mtopHooksInstalled = true

        val methodNames = mtopRespClass.declaredMethods.map { it.name }.distinct().sorted()
        var hookedCount = 0

        // A. parseJsonByte() after
        hookedCount += hookAllByName(mtopRespClass, "parseJsonByte", "xy_zol_parse_json") { chain ->
            val res = chain.proceed()
            val resp = chain.thisObject
            if (resp != null) {
                safelyProcessResponse(resp, "parseJsonByte")
            }
            res
        }

        // B. getDataJsonObject() after
        hookedCount += hookAllByName(mtopRespClass, "getDataJsonObject", "xy_zol_get_json") { chain ->
            val res = chain.proceed()
            val resp = chain.thisObject
            val jsonObj = res as? JSONObject
            if (resp != null && jsonObj != null && reentrancyGuard.get() != true) {
                val api = readApiName(resp)
                if (!api.isNullOrBlank() && observedApis.add(api) && observedApis.size <= 30) {
                    FilterEngine.logDiag("看到 MTOP API: $api")
                }
                if (MtopJsonFilter.isTargetSearchApi(api) && !processedResponses.containsKey(resp)) {
                    runWithGuard {
                        processedResponses[resp] = true
                        val filterRes = MtopJsonFilter.processRootJson(api ?: "unknown", jsonObj)
                        if (filterRes.modified) {
                            writeFieldIfExists(resp, "dataJsonObject", jsonObj)
                            runCatching {
                                val bytes = jsonObj.toString().toByteArray(StandardCharsets.UTF_8)
                                writeFieldIfExists(resp, "bytedata", bytes)
                            }
                        }
                    }
                }
            }
            res
        }

        // C. getBytedata() after
        hookedCount += hookAllByName(mtopRespClass, "getBytedata", "xy_zol_get_bytes") { chain ->
            var res = chain.proceed()
            val resp = chain.thisObject
            val rawBytes = res as? ByteArray
            if (resp != null && rawBytes != null && rawBytes.isNotEmpty() && reentrancyGuard.get() != true) {
                val api = readApiName(resp)
                if (!api.isNullOrBlank() && observedApis.add(api) && observedApis.size <= 30) {
                    FilterEngine.logDiag("看到 MTOP API(bytes): $api")
                }
                if (MtopJsonFilter.isTargetSearchApi(api) && !processedResponses.containsKey(resp)) {
                    runWithGuard {
                        val text = String(rawBytes, StandardCharsets.UTF_8)
                        if (!text.contains("resultList")) return@runWithGuard
                        processedResponses[resp] = true
                        val root = JSONObject(text)
                        val filterRes = MtopJsonFilter.processRootJson(api ?: "unknown", root)
                        if (filterRes.modified && filterRes.filteredJson != null) {
                            val newBytes = filterRes.filteredJson.toString().toByteArray(StandardCharsets.UTF_8)
                            res = newBytes
                            writeFieldIfExists(resp, "bytedata", newBytes)
                            writeFieldIfExists(resp, "dataJsonObject", filterRes.filteredJson)
                        }
                    }
                }
            }
            res
        }

        // D. setBytedata(byte[]) before
        hookedCount += hookAllByName(mtopRespClass, "setBytedata", "xy_zol_set_bytes") { chain ->
            val argsList = chain.args
            val resp = chain.thisObject
            if (resp != null && argsList.isNotEmpty() && reentrancyGuard.get() != true) {
                val rawBytes = argsList[0] as? ByteArray
                if (rawBytes != null && rawBytes.isNotEmpty()) {
                    val api = readApiName(resp)
                    if (MtopJsonFilter.isTargetSearchApi(api) && !processedResponses.containsKey(resp)) {
                        var modifiedBytes: ByteArray? = null
                        runWithGuard {
                            val text = String(rawBytes, StandardCharsets.UTF_8)
                            if (!text.contains("resultList")) return@runWithGuard
                            processedResponses[resp] = true
                            val root = JSONObject(text)
                            val filterRes = MtopJsonFilter.processRootJson(api ?: "unknown", root)
                            if (filterRes.modified && filterRes.filteredJson != null) {
                                modifiedBytes = filterRes.filteredJson.toString().toByteArray(StandardCharsets.UTF_8)
                                writeFieldIfExists(resp, "dataJsonObject", filterRes.filteredJson)
                            }
                        }
                        val mb = modifiedBytes
                        if (mb != null) {
                            if (argsList.size == 1) {
                                return@hookAllByName chain.proceed(arrayOf<Any>(mb))
                            }
                            val newArgs = arrayOfNulls<Any>(argsList.size)
                            for (i in argsList.indices) {
                                newArgs[i] = if (i == 0) mb else argsList[i]
                            }
                            return@hookAllByName chain.proceed(newArgs)
                        }
                    }
                }
            }
            chain.proceed()
        }

        FilterEngine.mtopHookStatus = "API 102 已Hook MtopResponse ($hookedCount 个方法)"
        FilterEngine.logDiag("发现 MtopResponse，已挂钩 $hookedCount 个方法，类方法数: ${methodNames.size}，含: ${methodNames.take(18).joinToString(",")}")
        log(Log.INFO, TAG, "MtopResponse API 102 拦截器安装完成，count=$hookedCount")
    }

    private fun hookAllByName(
        clazz: Class<*>,
        methodName: String,
        idPrefix: String,
        hooker: XposedInterface.Hooker
    ): Int {
        var count = 0
        for (m in clazz.declaredMethods) {
            if (m.name != methodName) continue
            if (Modifier.isAbstract(m.modifiers) || Modifier.isNative(m.modifiers) || m.isBridge || m.isSynthetic) continue
            runCatching {
                runCatching { m.isAccessible = true }
                hook(m)
                    .setId("${idPrefix}_$count")
                    .setPriority(XposedInterface.PRIORITY_DEFAULT)
                    .setExceptionMode(XposedInterface.ExceptionMode.DEFAULT)
                    .intercept(hooker)
                count++
            }.onFailure { t ->
                log(Log.WARN, TAG, "Hook ${clazz.name}#$methodName 失败", t)
                FilterEngine.logDiag("Hook $methodName 失败: ${t.message}")
            }
        }
        return count
    }

    private fun findClassOrNull(name: String, classLoader: ClassLoader): Class<*>? {
        return try {
            Class.forName(name, false, classLoader)
        } catch (_: Throwable) {
            null
        }
    }

    private fun safelyProcessResponse(resp: Any, srcTag: String) {
        if (reentrancyGuard.get() == true) return
        val api = readApiName(resp)
        if (!api.isNullOrBlank() && observedApis.add(api) && observedApis.size <= 30) {
            FilterEngine.logDiag("看到 MTOP API($srcTag): $api")
        }
        if (!MtopJsonFilter.isTargetSearchApi(api)) return
        if (processedResponses.containsKey(resp)) return

        runWithGuard {
            val jsonObj = readFieldIfExists(resp, "dataJsonObject") as? JSONObject
            if (jsonObj != null) {
                processedResponses[resp] = true
                val res = MtopJsonFilter.processRootJson(api ?: "unknown", jsonObj)
                if (res.modified) {
                    writeFieldIfExists(resp, "dataJsonObject", jsonObj)
                    val bytes = jsonObj.toString().toByteArray(StandardCharsets.UTF_8)
                    writeFieldIfExists(resp, "bytedata", bytes)
                }
                return@runWithGuard
            }
            val rawBytes = readFieldIfExists(resp, "bytedata") as? ByteArray ?: return@runWithGuard
            val text = String(rawBytes, StandardCharsets.UTF_8)
            if (!text.contains("resultList")) return@runWithGuard
            processedResponses[resp] = true
            val root = JSONObject(text)
            val res = MtopJsonFilter.processRootJson(api ?: "unknown", root)
            if (res.modified && res.filteredJson != null) {
                val newBytes = res.filteredJson.toString().toByteArray(StandardCharsets.UTF_8)
                writeFieldIfExists(resp, "bytedata", newBytes)
                writeFieldIfExists(resp, "dataJsonObject", res.filteredJson)
            }
        }
    }

    private fun runWithGuard(block: () -> Unit) {
        reentrancyGuard.set(true)
        try {
            block()
        } catch (t: Throwable) {
            FilterEngine.logDiag("Hook 处理异常: ${t.javaClass.simpleName}: ${t.message}")
        } finally {
            reentrancyGuard.set(false)
        }
    }

    private fun readApiName(resp: Any): String? {
        return (readFieldIfExists(resp, "api") as? String)?.trim()
    }

    private fun findFieldRecursive(cls: Class<*>, name: String): Field? {
        var cur: Class<*>? = cls
        while (cur != null && cur != Any::class.java) {
            try {
                return cur.getDeclaredField(name).apply { isAccessible = true }
            } catch (_: NoSuchFieldException) {
                cur = cur.superclass
            }
        }
        return null
    }

    private fun readFieldIfExists(target: Any, name: String): Any? {
        return runCatching {
            findFieldRecursive(target.javaClass, name)?.get(target)
        }.getOrNull()
    }

    private fun writeFieldIfExists(target: Any, name: String, value: Any?) {
        runCatching {
            findFieldRecursive(target.javaClass, name)?.set(target, value)
        }
    }
}
