# 闲鱼 ZOL 高级筛选（libxposed API 102 模块 v2.1.1）

基于现代 **libxposed API 102**（`io.github.libxposed:api:102.0.0`）重写的 LSPosed 模块，使用 `META-INF/xposed/*` 标准元数据与 `XposedModule` 拦截器链 API，作用域固定为 **闲鱼（`com.taobao.idlefish`）**。

## 运行要求
- Android 8.0+（`minSdk = 26`）
- 支持 **libxposed API 102** 的框架（如 LSPosed 2.2+ 或 Vector 2.2+）

## v2.1.0（API 102）变更清单
- **移除旧版 Xposed API 82**：不再使用 `de.robv.android.xposed.*`、`assets/xposed_init`、`res/values/arrays.xml` 及 `AndroidManifest.xml` 中的旧 `xposed*` `<meta-data>`。
- **新增标准现代元数据**（`app/src/main/resources/META-INF/xposed/`）：
  - `java_init.list`：`com.sable.xianyuzol.xposed.XianyuZolHook`
  - `module.prop`：`minApiVersion=102`、`targetApiVersion=102`、`staticScope=true`、`exceptionMode=protective`、`autoHotReload=false`
  - `scope.list`：`com.taobao.idlefish`
- **入口与 Hook 层全面重写**：`XianyuZolHook` 继承 `io.github.libxposed.api.XposedModule`，通过 `onModuleLoaded` + `onPackageReady(param.classLoader)` + `hook(method).setId(...).setPriority(...).setExceptionMode(...).intercept { chain -> ... }` 挂载拦截器，日志使用 `log(Log.*, TAG, msg)`。
- **构建兼容处理**：Maven Central 发布的 `io.github.libxposed:api:102.0.0` AAR 元数据要求 `compileSdk 37`，因此构建脚本会自动从官方 AAR 解包纯编译期 `classes.jar` 到 `app/libs/libxposed-api-102.0.0.jar`（`compileOnly` 依赖，不打入 APK），可在 `compileSdk 34` + AGP `8.4.1` + JDK 17 下直接编译。
- **更新 R8/ProGuard 规则**：使用官方 `-adaptresourcefilecontents META-INF/xposed/java_init.list` 与 `XposedModule` keep 规则。
- **保留全部业务功能**：46 项手机参数矩阵、9 档「几几成新」成色、63 款主流手机 ZOL 参数自动补全字典、防坑净化、卖家黑名单、诊断日志。

## GitHub Actions 云端打包
1. 将解压后的全部文件（务必包含 `.github/workflows/build-apk.yml`、`app`、`gradle`）上传至 GitHub 仓库根目录并点击 `Commit changes`。
2. 打开 `Actions` → `Build LSPosed API 102 APK` → `Run workflow`，编译完成后在 `Artifacts` 下载 `xianyu-zol-lsposed-api102-apk` 并解压安装 `app-debug.apk`。
3. 在 LSPosed / Vector 管理器中启用 **闲鱼ZOL模块**，强行停止并重新打开闲鱼即可看到右侧蓝色「ZOL筛选」悬浮球。

## v2.1.1 编译修复
- 修复 `FloatingController.kt` 中未转义英文双引号导致的 Kotlin 语法报错（改为中文书名号 `「$q」`）。
- 修复 `XianyuZolHook.kt` 中 `modifiedBytes` 可空 `var` 在 lambda 外传参导致的 Kotlin 类型不匹配报错，并显式构建 `arrayOf<Any>(mb)` / `arrayOfNulls<Any>` 调用 `chain.proceed(...)`。
- `ExceptionMode` 改为 `DEFAULT`（跟随 `module.prop` 的 `exceptionMode=protective`），并在 `hookAllByName` 中额外跳过 `native`、`bridge`、`synthetic` 方法且提前 `isAccessible = true`。
- `app/build.gradle.kts` 显式导入 `java.io.File`，版本号升级为 `2.1.1-api102`（`versionCode = 3`）。
