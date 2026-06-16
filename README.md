# SkeletonLayout

A lightweight Android library for displaying shimmer skeleton loading screens — zero dependencies, pure Canvas drawing.

> Show a beautiful animated placeholder while your data loads, then reveal the real content with one line of code.

---

## Preview

| Loading (Skeleton) | Loaded (Content) |
|---|---|
| *(shimmer animation running)* | *(real content revealed)* |

---

## Installation

### Step 1 — Add JitPack to your `settings.gradle.kts`

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}
```

### Step 2 — Add the dependency

```kotlin
dependencies {
    implementation("com.github.Galyaishh:SkeletonLayout:1.0.0")
}
```

---

## Usage

### 1. Wrap your content in `SkeletonLayout`

`SkeletonLayout` requires exactly **2 children**:
- `child[0]` — your real content layout
- `child[1]` — your skeleton layout (built from `SkeletonView` elements)

```xml
<com.skeletonlayout.SkeletonLayout
    android:id="@+id/skeletonCard"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    app:sl_showOnStart="true">

    <!-- Child 0: Real content -->
    <include layout="@layout/content_card" />

    <!-- Child 1: Skeleton placeholders -->
    <include layout="@layout/skeleton_card" />

</com.skeletonlayout.SkeletonLayout>
```

### 2. Control state from code

```kotlin
// Show shimmer skeleton (loading state)
binding.skeletonCard.showSkeleton()

// Reveal real content (data loaded)
binding.skeletonCard.showContent()

// Toggle between states
binding.skeletonCard.toggle()

// Check current state
if (binding.skeletonCard.isSkeleton()) { ... }
```

### 3. Build your skeleton layout

Mirror your content layout with `SkeletonView` elements of matching sizes:

```xml
<!-- content_card.xml -->
<LinearLayout ...>
    <ImageView
        android:layout_width="match_parent"
        android:layout_height="180dp" />
    <TextView
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Article title here" />
</LinearLayout>

<!-- skeleton_card.xml -->
<LinearLayout ...>
    <com.skeletonlayout.SkeletonView
        android:layout_width="match_parent"
        android:layout_height="180dp"
        app:sv_cornerRadius="8dp" />
    <com.skeletonlayout.SkeletonView
        android:layout_width="match_parent"
        android:layout_height="20dp"
        android:layout_marginTop="12dp"
        app:sv_cornerRadius="4dp" />
</LinearLayout>
```

---

## Attributes

### `SkeletonView`

| Attribute | Type | Default | Description |
|---|---|---|---|
| `app:sv_cornerRadius` | dimension | `8dp` | Rounded corner radius |
| `app:sv_baseColor` | color | `#E2E8EE` | Background grey color |

### `SkeletonLayout`

| Attribute | Type | Default | Description |
|---|---|---|---|
| `app:sl_showOnStart` | boolean | `true` | Show skeleton immediately on inflate |
| `app:sl_shimmerColor` | color | `#F8FAFB` | Shimmer highlight color |
| `app:sl_shimmerWidth` | float | `0.6` | Shimmer band width (0.1–1.0) |
| `app:sl_duration` | integer | `1500` | Animation loop duration (ms) |
| `app:sl_animationStyle` | enum | `shimmer` | `shimmer` or `pulse` |

---

## Tips

- **Circle skeleton** (e.g. avatar): set `sv_cornerRadius` = half the view's size
- **Pulse mode**: use `app:sl_animationStyle="pulse"` for a fade in/out effect instead of shimmer
- **Custom colors**: match your app's background color for seamless blending

---

## License

MIT License — see [LICENSE](LICENSE)
