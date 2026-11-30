# NotePad 记事本应用（移动软件开发期中实验）

> 项目仓库：<https://github.com/beaver10086/Notepad>

本项目基于 Android 官方 NotePad 示例源码（`github.com/fjnu-cse/NotePad`）进行功能扩展，是《移动软件开发》课程的期中实验成果。项目使用 Java + 原生 Android SDK 开发，所有新增功能均在原项目结构上修改完成，没有重写原有的笔记存储与 ContentProvider 机制。

> 在原示例「只能写纯文本笔记」的基础上，增加了时间戳显示、标题/正文搜索两项必做功能，以及界面美化与深浅主题切换、笔记分类、笔记排序三项扩展功能，并对数据库做了向后兼容的升级。

---

## 一、实验要求与完成情况

根据课程要求，本项目完成了：

| 类别   | 要求                      | 完成情况                                |
| ---- | ----------------------- | ----------------------------------- |
| 必做 1 | NoteList 界面中笔记条目增加时间戳显示 | 每条笔记显示修改时间                          |
| 必做 2 | 添加笔记查询功能（根据标题或内容查询）     | 顶部搜索框，实时按标题/正文模糊匹配                  |
| 附加 1 | UI 美化                   | 卡片式列表、分类标签、独立标题输入、深浅主题切换（持久化）、空状态提示 |
| 附加 2 | 笔记分类                    | 4 个预置分类（默认/工作/学习/生活），编辑页可选，列表可按分类筛选 |
| 附加 3 | 笔记排序                    | 按修改时间升序/降序、按标题排序                    |

课程要求附加功能至少 2 项，本项目实现了 3 项。

---

## 二、界面预览

> 以下 14 张截图均为 Android 模拟器（Pixel_10_Pro / Android 16）上的真实运行画面，统一保存在 `docs/screenshots/`，覆盖浅色/深色主题、搜索、分类、排序、空状态与长按菜单等全部功能。

### 1. 浅色主题：首页列表与编辑页

| 笔记列表（浅色） | 编辑页（独立标题 + 分类框 + 正文） |
| --- | --- |
| <img src="docs/screenshots/01-note-list.png" width="300" alt="笔记列表-浅色主题"> | <img src="docs/screenshots/02-note-editor.png" width="300" alt="编辑页"> |

每条笔记以圆角卡片展示 **标题**、**分类标签**（工作 / 默认）与 **修改于 yyyy-MM-dd HH:mm**，时间戳精确到分钟。编辑页第一行是独立标题输入框，第二行是带边框的分类选择区（「分类」标签字号大于下拉项），下方为正文。

### 2. 搜索结果与空状态

| 搜索命中（关键字 `xixi`） | 无匹配结果时的空状态 |
| --- | --- |
| <img src="docs/screenshots/03-search.png" width="300" alt="搜索结果"> | <img src="docs/screenshots/12-empty-state.png" width="300" alt="搜索空状态"> |

搜索框输入关键字后实时过滤（匹配标题或正文）；没有结果时列表区显示「暂无笔记，或没有匹配的搜索/筛选结果」。

### 3. 笔记分类：标签、选择与筛选

| 编辑页分类下拉框（默认 / 工作 / 学习 / 生活） | 更多菜单 → 分类筛选 |
| --- | --- |
| <img src="docs/screenshots/14-category-spinner.png" width="300" alt="分类下拉框"> | <img src="docs/screenshots/08-category-filter-menu.png" width="300" alt="分类筛选菜单"> |

| 筛选结果：仅显示「工作」分类笔记 |
| --- |
| <img src="docs/screenshots/09-category-filtered-work.png" width="300" alt="按工作分类筛选结果"> |

列表卡片上直接显示彩色分类标签；编辑页用 Spinner 选择分类，列表菜单可按「全部分类 / 默认 / 工作 / 学习 / 生活」筛选，筛选可与搜索叠加。

### 4. 笔记排序：菜单与效果

| 更多菜单 → 排序方式（三种排序） | 按标题（A-Z）排序后的列表 |
| --- | --- |
| <img src="docs/screenshots/10-sort-menu.png" width="300" alt="排序菜单"> | <img src="docs/screenshots/11-sort-by-title.png" width="300" alt="按标题排序结果"> |

提供「修改时间（最新优先 / 最早优先）」与「标题（A-Z，不区分大小写）」三种排序，选择后列表顺序立即变化。

### 5. 深色主题：列表、编辑页与菜单

| 首页列表 | 编辑页 |
| --- | --- |
| <img src="docs/screenshots/05-dark-theme-list.png" width="280" alt="深色主题列表"> | <img src="docs/screenshots/06-dark-theme-editor.png" width="280" alt="深色主题编辑页"> |

| 深色主题下的更多菜单（可切回浅色） |
| --- |
| <img src="docs/screenshots/07-dark-theme-more-menu.png" width="300" alt="深色主题更多菜单"> |

深浅主题通过菜单一键切换，标题栏、卡片、标签、编辑页文字颜色全部同步变化；选择会被保存，重启应用后仍保持。

### 6. 更多菜单与原有功能

| 浅色主题更多菜单 | 长按列表项的上下文菜单 |
| --- | --- |
| <img src="docs/screenshots/04-more-menu.png" width="300" alt="更多菜单"> | <img src="docs/screenshots/13-context-menu.png" width="300" alt="长按上下文菜单"> |

更多菜单集中了排序、分类筛选、主题切换与粘贴；长按笔记可打开、复制、删除或编辑标题，原有交互完整保留。

---

## 三、功能说明

### 1. 时间戳显示

- 列表项的第三行显示 `修改于 yyyy-MM-dd HH:mm`。
- 时间取自数据库的 `modified` 字段，每次编辑笔记自动更新。
- 使用 `SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())` 格式化。

### 2. 笔记搜索

- 点击标题栏的搜索图标展开 `SearchView`。
- 输入关键字后实时过滤，匹配规则为 `title LIKE %关键字% OR note LIKE %关键字%`。
- 搜索与分类筛选可以叠加；清空搜索框恢复全部笔记。
- 没有结果时列表区域显示友好的空状态提示。

### 3. UI 美化与主题切换

- 定义两套主题：`@style/AppTheme`（浅色，Material Light）与 `@style/AppThemeDark`（深色，Material），靛蓝主色。
- 列表项改为圆角卡片，标题加粗，分类以彩色 chip 呈现；编辑页的分类区用边框框起，「分类」标签字号更大。
- **主题切换**：列表页菜单「切换主题」可在深色/浅色之间切换，选择通过 `SharedPreferences` 持久化，重启应用仍保持；标题栏、卡片、标签、编辑页颜色全部跟随主题（通过 `attrs.xml` 自定义属性 + `?attr/` 引用实现）。
- 笔记有独立的标题输入框（第一行），正文去掉多余横线，界面更清爽。

### 4. 笔记分类

- 预置分类：默认、工作、学习、生活。
- 新建或编辑笔记时通过 Spinner 选择分类。
- 列表菜单「分类筛选」中可按分类查看笔记，也可切回「全部分类」。

### 5. 笔记排序

- 列表菜单「排序方式」提供三种排序：
  - 修改时间（最新优先，默认）
  - 修改时间（最早优先）
  - 标题（A-Z，不区分大小写）

### 6. 原有功能保留

- 新建、编辑、保存、撤销修改、删除、复制/粘贴笔记。
- 长按列表项的上下文菜单（打开、复制、删除）。
- ContentProvider 数据共享、Live Folder 支持。

---

## 四、本人完成的工作（在原示例基础上的改造明细）

为便于核对实际工作量，下面按文件列出在原 `fjnu-cse/NotePad` 源码基础上的具体改动：

| 文件                      | 改动类型 | 具体工作                                                                                                                                                                                        |
| ----------------------- | ---- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `NotePad.java`          | 修改   | 新增 `COLUMN_NAME_CATEGORY`（分类字段）与 `DEFAULT_CATEGORY` 常量，作为数据库与界面之间的字段契约                                                                                                                      |
| `NotePadProvider.java`  | 修改   | 数据库版本 2→3；`onCreate` 建表增加 `category` 列；`onUpgrade` 改用 `ALTER TABLE ADD COLUMN` 保留旧数据（原示例为删表重建）；projection map 注册新列；insert 时补默认分类                                                            |
| `NotesList.java`        | 重写   | 列表查询由 `managedQuery` 改为 `LoaderManager + CursorLoader`；实现 `SearchView.OnQueryTextListener`；新增搜索关键字、分类筛选、排序状态变量并拼接到查询/排序参数；`ViewBinder` 格式化时间戳并为「无标题笔记」提供占位；新增主题切换菜单处理与 `recreate()`；空状态视图绑定 |
| `NoteEditor.java`       | 修改   | 新增独立标题输入框的读写逻辑（读取、保存、撤销、粘贴、删除全链路兼容标题）；新增分类 Spinner 的回填与保存；编辑页在 `onCreate` 前套用主题；正文 `LinedEditText` 去掉横线绘制                                                                                   |
| `ThemeUtils.java`       | 新增   | 封装 `SharedPreferences` 主题偏好读写与 `applyTheme()`，供列表页和编辑页复用                                                                                                                                    |
| `attrs.xml`             | 新增   | 声明 11 个主题颜色属性，使布局可通过 `?attr/` 引用主题色                                                                                                                                                         |
| `styles.xml`            | 重写   | 定义浅色/深色两套主题及各自的 ActionBar 样式；退出 Android 15 强制 edge-to-edge 以修复内容被状态栏遮挡                                                                                                                      |
| `note_editor.xml`       | 重写   | 改为「标题输入框 + 带边框分类区 + 正文」三段式布局，颜色全部用 `?attr/` 引用                                                                                                                                              |
| `noteslist_item.xml`    | 重写   | 改为圆角卡片布局，标题/分类 chip/时间戳分层显示                                                                                                                                                                 |
| `noteslist.xml`         | 修改   | 增加空状态视图并设置 `fitsSystemWindows`                                                                                                                                                              |
| `list_options_menu.xml` | 修改   | 新增「排序方式」「分类筛选」「切换主题」菜单项                                                                                                                                                                     |
| `strings.xml`           | 修改   | 新增中文本地化文案与 4 项分类数组                                                                                                                                                                          |
| `drawable/*.xml`        | 新增   | 卡片、分类 chip、分类框的浅色/深色 `<shape>` 背景共 6 个                                                                                                                                                      |
| `build.gradle.kts` 等    | 修改   | 构建脚本由旧 Groovy 迁移到 Kotlin DSL，升级 AGP/Gradle/SDK 版本以适配当前 Android Studio                                                                                                                       |
| `README.md`             | 编写   | 编写本文档，含功能说明、运行截图、技术实现与构建指南                                                                                                                                                                  |

此外，还完成了工程整理（移除旧版不兼容的测试目录与构建文件）、编译验证、模拟器部署与逐项功能截图。

---

## 五、运行环境与构建

| 项目                     | 版本                  |
| ---------------------- | ------------------- |
| Android Studio         | 支持 AGP 9.x 的版本      |
| Android Gradle Plugin  | 9.3.0               |
| Gradle                 | 9.5.0（wrapper 自动下载） |
| JDK                    | 17+                 |
| compileSdk / targetSdk | 37                  |
| minSdk                 | 21（Android 5.0）     |
| 语言                     | Java 17             |

### 使用 Android Studio

1. 打开 Android Studio，选择 `Open`，选中本项目根目录 `Notepad`。
2. 等待 Gradle Sync 完成（首次需要下载依赖）。
3. 连接真机或启动模拟器，点击运行按钮。

### 命令行构建

```bash
cd Notepad
./gradlew assembleDebug
```

生成的 APK 位于：

```
app/build/outputs/apk/debug/app-debug.apk
```

---

## 六、项目结构

```
Notepad/
├── app/
│   ├── build.gradle.kts                  # 模块级 Gradle 配置
│   └── src/main/
│       ├── AndroidManifest.xml           # 组件声明、主题、导出配置
│       ├── java/com/example/android/notepad/
│       │   ├── NotePad.java              # 数据契约：表名、URI、字段名（新增 category）
│       │   ├── NotePadProvider.java      # SQLite + ContentProvider（DB 升到 v3，保留旧数据）
│       │   ├── NotesList.java            # 笔记列表：时间戳、搜索、分类、排序（LoaderManager）
│       │   ├── NoteEditor.java           # 编辑器：独立标题、分类选择、保存
│       │   ├── ThemeUtils.java           # 深浅主题切换与持久化
│       │   ├── TitleEditor.java          # 标题编辑（原样保留）
│       │   └── NotesLiveFolder.java      # Live Folder（原样保留）
│       └── res/
│           ├── layout/
│           │   ├── noteslist.xml         # 列表 + 空状态视图
│           │   ├── noteslist_item.xml    # 标题 / 分类 / 修改时间
│           │   └── note_editor.xml       # 标题框 + 分类框 + 记事编辑框
│           ├── menu/
│           │   ├── list_options_menu.xml # 新建 / 搜索 / 排序 / 分类 / 主题 / 粘贴
│           │   ├── list_context_menu.xml
│           │   └── editor_options_menu.xml
│           ├── drawable/
│           │   ├── note_item_bg.xml / note_item_bg_dark.xml
│           │   ├── category_chip_bg.xml / category_chip_bg_dark.xml
│           │   └── category_box_bg.xml / category_box_bg_dark.xml
│           └── values/
│               ├── attrs.xml             # 主题颜色属性
│               ├── strings.xml           # 中文文案与分类数组
│               └── styles.xml            # AppTheme / AppThemeDark
├── docs/screenshots/                     # 本文档使用的运行截图
├── build.gradle.kts                      # 根 Gradle 配置（AGP 9.3.0）
├── settings.gradle.kts
├── gradle.properties
└── README.md
```

---

## 七、核心实现说明

### 1. 时间戳

在 `NotePad.Notes` 中已有 `modified` 字段，改造点为：

- `NotesList.PROJECTION` 增加 `COLUMN_NAME_MODIFICATION_DATE`。
- `SimpleCursorAdapter.ViewBinder` 拦截 `R.id.note_date`，把 long 型时间戳格式化为字符串：
  ```java
  if (view.getId() == R.id.note_date) {
      long modified = cursor.getLong(cursor.getColumnIndex(
              NotePad.Notes.COLUMN_NAME_MODIFICATION_DATE));
      ((TextView) view).setText(new SimpleDateFormat(
              "yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date(modified)));
      return true;
  }
  ```
- `NoteEditor.updateNote()` 每次保存都写入当前时间，因此时间随编辑更新。

### 2. 搜索

`NotesList` 实现 `SearchView.OnQueryTextListener`：

- `onQueryTextChange()` / `onQueryTextSubmit()` 更新 `mSearchQuery` 并调用 `restartLoader()`。
- `onCreateLoader()` 根据关键字构造：
  ```sql
  (title LIKE ? OR note LIKE ?)
  ```
  参数为 `%关键字%`，使用 `?` 占位符避免 SQL 注入问题。
- 查询通过 `CursorLoader` 在后台线程执行，结果自动替换 Adapter 的 Cursor，因此输入时列表实时刷新。

### 3. 分类与数据库升级

- `NotePad.Notes` 新增 `COLUMN_NAME_CATEGORY = "category"` 和 `DEFAULT_CATEGORY = "默认"`。
- 数据库版本从 2 升到 3。`onUpgrade()` 使用：
  ```sql
  ALTER TABLE notes ADD COLUMN category TEXT DEFAULT '默认'
  ```
  这样升级安装时**不会删除用户已有笔记**（原示例是直接删表重建），旧笔记的分类被设为「默认」。
- `NotePadProvider` 的 projection map 注册了 `category` 列。
- `NoteEditor` 的 Spinner 在 `onResume()` 中回填已有分类，在 `updateNote()` 中写回数据库。
- `NotesList` 通过 `mCategoryFilter` 拼接 `category = ?` 条件实现筛选，可与搜索条件叠加。


### 4. 排序

`mSortOrder` 作为 `CursorLoader` 的 sortOrder 参数传给 Provider：

- `modified DESC` / `modified ASC`
- `title COLLATE NOCASE ASC`

### 5. UI 美化与主题切换

- `styles.xml` 定义浅色 `AppTheme` 与深色 `AppThemeDark` 两套主题，`attrs.xml` 声明主题颜色属性，布局用 `?attr/xxx` 引用，切换主题时所有颜色自动跟随。
- `ThemeUtils.applyTheme()` 在 Activity 的 `onCreate()` 之前（super 之前）调用 `setTheme()`；点击菜单切换后写入 `SharedPreferences` 并 `recreate()` 重建界面。
- `note_item_bg.xml` 等 `<shape>` 资源实现圆角卡片、分类 chip、分类框，各配一份深色版本。
- 使用 `FrameLayout` + `@android:id/empty` 实现无结果时的提示视图，并通过 `setEmptyView()` 显式绑定。
- 针对 targetSdk 37 下 Android 15 强制 edge-to-edge 导致列表被状态栏遮挡的问题，在主题中加入 `windowOptOutEdgeToEdgeEnforcement` 并在布局根节点设置 `fitsSystemWindows`。

---

## 八、测试与验证

在 Android 模拟器（Pixel_10_Pro，Android 16）上逐项验证：

| 验证项   | 操作                        | 结果                                 |
| ----- | ------------------------- | ---------------------------------- |
| 编译    | `./gradlew assembleDebug` | BUILD SUCCESSFUL，APK 正常生成          |
| 时间戳   | 新建/编辑笔记后返回首页              | 卡片显示「修改于 yyyy-MM-dd HH:mm」，编辑后时间更新 |
| 搜索    | 输入标题关键字、正文关键字             | 命中对应笔记；清空后恢复全部；无结果显示空状态            |
| 分类    | 编辑页选择分类后保存，首页按分类筛选        | 分类标签正确，筛选只显示该分类笔记                  |
| 排序    | 菜单切换三种排序                  | 列表顺序按所选规则变化                        |
| 主题切换  | 菜单切换深色/浅色，杀进程重启           | 界面即时换肤，重启后保持上次选择                   |
| 数据库升级 | 从旧版本数据启动                  | 旧笔记未丢失，分类默认为「默认」                   |
| 原有功能  | 长按菜单、复制、粘贴、撤销、删除          | 均正常工作                              |

---

## 九、已知限制

- 时间戳采用**修改时间**，不单独显示创建时间。
- 搜索为本地 SQL 模糊匹配，不支持语音搜索、OCR、云备份等扩展。
- 分类为预置的 4 类，暂不支持用户自定义分类名称。
- 排序与筛选状态在 Activity 重建后会恢复为默认值（不写入 SharedPreferences）；主题选择则会持久化。
- 本实验未包含独立实验报告文档，仅提交源码与 README（按老师要求）。

---

## 十、GitHub 仓库

项目源码与本文档已发布至：**<https://github.com/beaver10086/Notepad>**

仓库中已包含完整的 Android Studio 工程、运行截图（`docs/screenshots/`）和本 README。构建产物（`build/`）、本地 SDK 配置（`local.properties`）、机器相关的 Gradle 配置等已通过 `.gitignore` 排除，克隆后可直接用 Android Studio 打开并构建。

从零克隆并运行：

```bash
git clone https://github.com/beaver10086/Notepad.git
cd Notepad
# 用 Android Studio 打开项目根目录，等待 Gradle Sync 后点击运行
```

---

## 十一、参考资料

- NotePad 源码：<https://github.com/fjnu-cse/NotePad>
- 源码解析：<https://blog.csdn.net/llfjfz/article/details/67638499>
- Android 数据存储：<https://developer.android.google.cn/guide/topics/data/data-storage>
- SQLite 数据存储：<https://developer.android.google.cn/training/data-storage/sqlite>
- ContentProvider：<https://developer.android.google.cn/guide/topics/providers/content-provider-basics>
- 印象笔记：<https://www.yinxiang.com/product/main/>
- 有道云笔记：<https://note.youdao.com/>

---

## 十二、作者

- 课程：移动软件开发（基于 Android 技术）
- 实验：期中实验 — NotePad 记事本应用
- 作者：*徐诗涵 121052024020*
