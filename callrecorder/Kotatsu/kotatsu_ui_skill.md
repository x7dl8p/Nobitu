# Kotatsu UI & Theme Replication Skill Guide

This skill guide provides a comprehensive blueprint to replicate the complete UI design system, styling, colors, animations, components, and library configurations of the **Kotatsu** app in another Android project.

---

## 🛠️ Core UI Stack & Libraries

Kotatsu is built on a modern **Material Design 3 (M3)** XML-based architecture utilizing the following core libraries:

| Component Type | Library / Dependency | Version Reference | Notes / Usage |
| :--- | :--- | :--- | :--- |
| **Material Components** | `com.google.android.material:material` | M3 / `libs.material` | Core buttons, text fields, chips, bottom sheets, sliders, dialogs, progress bars. |
| **App Architecture** | `androidx.appcompat`, `androidx.constraintlayout` | Modern AndroidX | Main layout grouping and view binding. |
| **List Views** | `androidx.recyclerview`, `androidx.viewpager2` | Standard | High-performance lists and page layouts. |
| **Preferences/Settings** | `androidx.preference:preference` | Standard | Custom settings screens, switches, dialogs, sliders. |
| **Adapter Pattern** | `com.hannesdorfmann:adapterdelegates4` | `libs.adapterdelegates` | Delegate pattern for clean, type-safe RecyclerView layout adapters. |
| **Image Loading** | `io.coil-kt.coil3:coil` | `libs.coil` | Network images, gifs, SVGs, and AVIF decoding. |
| **Markdown Rendering** | `io.noties.markwon:core` | `libs.markwon` | Rich text formatted rendering in views. |

---

## 🎨 Color Palette & Theming (M3 Theme Builder)

Kotatsu implements a highly custom theme system built using **Material Theme Builder** with custom schemes supporting standard Day/Night modes, AMOLED dark mode, Monet dynamic colors, and multiple character-themed palettes.

### 1. Common Utility Colors (`colors.xml`)
* **Error**: `#BA1B1B` (`errorContainer`: `#FFDAD4`, `onError`: `#FFFFFF`, `onErrorContainer`: `#410001`)
* **AMOLED Dark**: `surface_amoled` (`#080808`), `background_amoled` (`#000000`)
* **Utility**: `blue_primary` (`#1976D2`), `grey` (`#424242`), `warning` (`#E65100`), `common_green` (`#388E3C`), `common_red` (`#D32F2F`), `common_yellow` (`#FBC02D`)
* **Dim overlays**: `dim` (`#99000000`), `dim2` (`#C8FFFFFF`), `dim_lite` (`#66000000`)

### 2. Default Theme Palette (`colors_kotatsu.xml`)
The base palette uses a clean violet-blue and lilac-purple styling:
* **Primary**: `#0059C8` (On Primary: `#FFFFFF`, Container: `#D9E2FF`, On Container: `#001944`)
* **Secondary**: `#575E71` (On Secondary: `#FFFFFF`, Container: `#DBE2F9`, On Secondary Container: `#141B2C`)
* **Tertiary**: `#725573` (On Tertiary: `#FFFFFF`, Container: `#FDD7FB`, On Tertiary Container: `#2A132C`)
* **Surface**: `#FBF8FD` (Dim: `#DBD9DD`, Bright: `#FBF8FD`, Container Low: `#F5F3F7`, Container: `#EFEDF1`, Container High: `#E9E7EC`, Container Highest: `#E3E2E6`, Variant: `#E1E2EC`)
* **On Surface**: `#1B1B1F` (Variant: `#44464F`, Inverse: `#303034`, Inverse On Surface: `#F2F0F4`)
* **Background**: `#FEFBFF`
* **Outline**: `#757780`

### 3. Styled / Character Themes (`colors_themed.xml`)
Below are the primary colors mapping for custom user-selectable themes:

| Theme Name | Primary | Primary Container | On Primary Container | Background / Surface |
| :--- | :--- | :--- | :--- | :--- |
| **Totoro** (Slate Blue) | `#3C6090` | `#D4E3FF` | `#224876` | `#F9F9FF` |
| **Asuka** (Warm Red/Brown) | `#904A40` | `#FFDAD5` | `#73342B` | `#FFF8F6` |
| **Itsuka** (Autumn Orange) | `#974800` | `#FE9245` | `#6B3100` | `#FFF8F5` |
| **Kanade** (Monochrome Gray) | `#353543` | `#6C6C7B` | `#FFFFFF` | `#FCF8F9` |
| **Mamimi** (Indigo Violet) | `#465D91` | `#D9E2FF` | `#2D4578` | `#FAF8FF` |
| **Miku** (Teal Mint) | `#00696D` | `#50C1C6` | `#004C4F` | `#F5FAFA` |
| **Mion** (Moss Green) | `#3B693A` | `#BCF0B4` | `#235024` | `#F7FBF1` |
| **Rikka** (Grape Purple) | `#68548D` | `#EBDCFF` | `#503C74` | `#FEF7FF` |
| **Sakura** (Rose Pink) | `#8C4A60` | `#FFD9E2` | `#703348` | `#FFF8F8` |

---

## 💎 UI Elements & Custom Component Configuration

Kotatsu leverages Material Design 3 attributes with key modifications to layout dimensions, corner shapes, and elevation models.

### 📐 Corners, Margins & Dimensions (`dimens.xml`)
* **Standard Corners**: Cards use `12dp` (`m3_card_corner`), App widgets use `20dp` (inner) and `28dp` (outer background).
* **Cover Images**: Custom `18:13` aspect ratio (`aspectRationHeight=18`, `aspectRationWidth=13`) with rounded corners (`12dp` large, `8dp` medium, `4dp` small).
* **List Selector Corners**: `12dp` for rounded list highlights.
* **Margins**: Standard margin is `16dp` (`margin_normal`), small is `8dp` (`margin_small`).
* **Grids**: Explorer/Manga grid width defaults to `120dp`. Chapter grid is `80dp`.

### 🎛️ Input Fields, Buttons, & Toggles (`styles.xml`)
* **Input Fields (Search View)**: Inherits from `@style/Widget.AppCompat.SearchView`. Custom styling clears the default background (`queryBackground` & `searchIcon` set to `@null`), disables default iconification (`iconifiedByDefault` is `false`), and sets text size to `18sp` with text color `?attr/colorOnSurfaceVariant`.
* **Standard Buttons**: Inherit M3 attributes. Custom explore buttons use `@style/Widget.Material3.Button.ElevatedButton.Icon` with:
  - `minHeight`: `56dp`
  - `shapeAppearance`: `?shapeAppearanceCornerExtraLarge` (Very rounded pill shape)
  - `backgroundTint`: `?attr/colorSurfaceContainerHigh`
  - `elevation`: `24dp` with `outlineProvider` set to `none` (prevents shadows on AMOLED screens).
* **Toggles (Vertical Outlined Buttons)**:
  - Custom toggle buttons inherit from `Widget.Material3.Button.OutlinedButton`.
  - Configured with `android:checkable="true"`, `android:textAlignment="textStart"`, `iconPadding="16dp"`.
  - Vertical layout option uses `iconGravity="top"`, top padding `12dp`, bottom padding `10dp`, and medium corner shape.
* **Sliders**: Wide-track custom slider (`Widget.Kotatsu.Slider.Wide`) inherits from `Widget.Material3.Slider` with `thumbHeight="48dp"`, `trackCornerSize="12dp"`, and `trackHeight="40dp"` (thick, pill-like track).

### 🏷️ Badges & Progress Indicators
* **Badges**: Pill-shaped custom badges (`Widget.Kotatsu.BadgeView`) use standard M3 Badge style with a min-size of `@dimen/m3_badge_with_text_size`, center gravity, single line, and red error background tint (`?attr/colorError`).
* **Progress Indicators**: Standard `Widget.Kotatsu.CircularProgressIndicator` and `Widget.Kotatsu.LinearProgressIndicator` are styled with custom fully rounded track corner radius (`@dimen/mtrl_progress_indicator_full_rounded_corner_radius`).

---

## 🎬 Animations

Kotatsu defines standard transitions for bottom sheets and popup interactions:

### Slide In Animation (`anim/bottom_sheet_slide_in.xml`)
Slides a view vertically from bottom off-screen to its original position.
```xml
<?xml version="1.0" encoding="utf-8"?>
<set xmlns:android="http://schemas.android.com/apk/res/android"
	android:duration="@integer/config_defaultAnimTime"
	android:interpolator="@android:interpolator/fast_out_slow_in">
	<translate
		android:fromYDelta="100%p"
		android:toYDelta="0" />
</set>
```

### Slide Out Animation (`anim/bottom_sheet_slide_out.xml`)
Slides a view vertically from its position off-screen to the bottom.
```xml
<?xml version="1.0" encoding="utf-8"?>
<set xmlns:android="http://schemas.android.com/apk/res/android"
	android:duration="@integer/config_defaultAnimTime"
	android:interpolator="@android:interpolator/fast_out_slow_in">
	<translate
		android:fromYDelta="0"
		android:toYDelta="100%p" />
</set>
```

---

## 📱 Launcher Icon Configuration

Adaptive launcher icon setup supporting monochrome Material You theme (Android 13+ / API 33+):

### Manifest Definition (`AndroidManifest.xml`)
```xml
<application
	android:icon="@mipmap/ic_launcher"
	android:roundIcon="@mipmap/ic_launcher_round"
	... />
```

### Adaptive Launcher Vector Config (`mipmap-anydpi-v26/ic_launcher.xml` & `ic_launcher_round.xml`)
```xml
<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
	<background android:drawable="@color/launcher_background" /> <!-- White (#FFFFFF) by default -->
	<foreground android:drawable="@mipmap/ic_launcher_foreground" />
	<monochrome android:drawable="@mipmap/ic_launcher_foreground" /> <!-- Dynamic theme adaptive support -->
</adaptive-icon>
```

---

## 🚀 Reusable Setup Checklist for New App Re-creation

1. **Gradle Setup**: Ensure `com.google.android.material:material` is added to your app's `build.gradle` (using Material 3 themes).
2. **Launch Theme**: Configure `themes.xml` to inherit from `Theme.Material3.DayNight.NoActionBar` (or with Action Bar if desired) and map your color attributes to the target palette variables (e.g. `colorPrimary`, `colorSurfaceContainer`, etc.).
3. **Dynamic / Custom Colors**: Create your color tables in `colors.xml` referencing the color values above (Kotatsu default, Totoro, Asuka, etc.). Use context wrapping to switch themes dynamically at runtime.
4. **Copy Custom Shapes**: Add shape configurations for standard Cover Images (`18:13` aspect ratio), `12dp` card corner sizes, and custom thick sliders (`40dp` track, `48dp` thumb height).
5. **Animation Bindings**: Link bottom sheet dialogs to the slide-in/slide-out animations in style declarations under `themes.xml`.
