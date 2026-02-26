# PocketUICore v1.9.0 — Improvement Recommendations

> Written after building the **Golden Grounds** mod (farming / mining / trading game)
> with PocketUICore as the sole UI dependency. These suggestions come from real
> integration pain-points encountered during development.

---

## 1. API Naming Consistency

| Current name | Expected / intuitive name | Class |
|---|---|---|
| `isActive()` | `isShaking()` | ScreenShakeHelper |
| `apply(ctx)` / `restore(ctx)` | `applyShake(ctx)` / `restoreShake(ctx)` | ScreenShakeHelper |
| `get01(id)` | `getProgress(id)` or `getNormalized(id)` | AnimationTicker |
| `cancel(id)` | `stop(id)` or `cancel(id)` ✓ | AnimationTicker |

**Recommendation:** Add aliases (`isShaking()`, `getProgress()`, `applyShake()`,
`restoreShake()`) that delegate to the current methods. This preserves backward
compatibility while making the API self-documenting. When a developer reads
`shakeHelper.isShaking()` the intent is instantly clear; `isActive()` could apply
to any helper.

---

## 2. `ProceduralRenderer.drawScaledText` — Implicit TextRenderer

The current signature is:

```java
drawScaledText(DrawContext ctx, TextRenderer tr, String text, int x, int y, int color, float scale)
```

Every single call site in every mod has to write
`MinecraftClient.getInstance().textRenderer` as the second argument. This is
verbose and error-prone.

**Recommendation:** Add an overload that resolves the text renderer automatically:

```java
public static void drawScaledText(DrawContext ctx, String text, int x, int y, int color, float scale) {
    drawScaledText(ctx, MinecraftClient.getInstance().textRenderer, text, x, y, color, scale);
}
```

This single 3-line method would eliminate the most common compilation error mods
hit when first integrating PocketUICore.

---

## 3. DarkPanel — Missing `renderTooltip` hook

`DarkPanel` (the primary root container) has no public `renderTooltip()` method.
Tooltips are rendered internally by each `UIComponent` during its own `render()`
pass. Problem: tooltips can get clipped by sibling components drawn later.

**Recommendation:** Add `DarkPanel.renderTooltipPass(DrawContext, int, int)` that
performs a second render pass **only** for tooltip layers, guaranteeing they draw
on top of all children. Usage:

```java
root.render(ctx, mouseX, mouseY, delta);
root.renderTooltipPass(ctx, mouseX, mouseY); // always last
```

---

## 4. MC 1.21.11 Input API Compatibility

MC 1.21.11 ("Mounts of Mayhem") replaced all `int`-based input method signatures:

| Old | New |
|---|---|
| `mouseClicked(double, double, int)` | `mouseClicked(Click, boolean)` |
| `mouseReleased(double, double, int)` | `mouseReleased(Click)` |
| `keyPressed(int, int, int)` | `keyPressed(KeyInput)` |

PocketUICore's `UIComponent` tree still uses the old `(double, double, int)`
delegate pattern internally (e.g. `root.mouseClicked(x, y, btn)`). This forces
every mod screen to manually decompose `Click` and `KeyInput` records before
passing values to the component tree.

**Recommendation:** Add overloads or update UIComponent to accept the new records
directly:

```java
// On UIComponent / DarkPanel
public boolean mouseClicked(Click click, boolean fromKeyboard) {
    return mouseClicked(click.x(), click.y(), click.button());
}
public boolean mouseReleased(Click click) {
    return mouseReleased(click.x(), click.y(), click.button());
}
public boolean keyPressed(KeyInput input) {
    return keyPressed(input.key(), 0, input.modifiers());
}
```

---

## 5. AnimationTicker — Chain / Sequence API

Building multi-step UI animations (open → tab switch → gold flash) requires
manually checking `isActive()` and scheduling `start()` calls from tick logic.

**Recommendation:** Add a fluent sequence builder:

```java
AnimationTicker.getInstance()
    .sequence("gg_anim")
    .then("open",  0f, 1f, 300, EasingType.EASE_OUT_CUBIC)
    .then("flash", 1f, 0f, 200, EasingType.LINEAR)
    .onComplete(() -> { /* ... */ })
    .start();
```

---

## 6. FocusManager — Push / Pop contexts with IDs

`FocusManager.pushContext()` and `popContext()` exist but are unnamed. If a modal
dialog pushes a context and then the user opens a sub-modal, popping the wrong
context is easy.

**Recommendation:** Named contexts:

```java
fm.pushContext("cropPicker");
// ...
fm.popContext("cropPicker"); // asserts the top is "cropPicker"
```

---

## 7. Economy Singleton — Event Bus / Listeners

`EconomySingleton.getInstance().getBalance()` is poll-based. Mods must check it
every tick. A listener/callback model would be more efficient:

```java
EconomySingleton.getInstance().onBalanceChanged((oldBal, newBal) -> {
    updateGoldDisplay();
});
```

---

## 8. ControllerHandler — Configurable Rumble Intensities

`rumbleTap()`, `rumbleLight()`, `rumbleMedium()`, `rumbleHeavy()` are fixed
intensities. Mods cannot specify custom durations or intensities.

**Recommendation:**

```java
ControllerHandler.getInstance().rumble(float intensity, int durationMs);
```

---

## 9. Documentation & Javadoc

PocketUICore ships with zero Javadoc. During development, every API signature had
to be reverse-engineered by decompiling the jar. Adding `@param` / `@return` /
`@since` tags to public methods would dramatically reduce integration time for new
mods.

**Priority classes for documentation:**
1. `AnimationTicker` — most confusing naming
2. `ProceduralRenderer` — many overloads
3. `FocusManager` — complex state machine
4. `UIComponent` — base class all mods extend
5. `ScreenShakeHelper` — ambiguous method names

---

## 10. Versioned Migration Guide

When PocketUICore updates (e.g. 1.8 → 1.9), there is no changelog or migration
guide. A `CHANGELOG.md` and `MIGRATION.md` per major version would help mod
developers update without guesswork.

---

## Summary Priority Matrix

| # | Improvement | Effort | Impact |
|---|---|---|---|
| 2 | `drawScaledText` overload | 5 min | ★★★★★ |
| 4 | MC 1.21.11 input overloads | 30 min | ★★★★★ |
| 1 | Method name aliases | 15 min | ★★★★ |
| 9 | Javadoc | 2-3 hours | ★★★★ |
| 3 | Tooltip render pass | 1 hour | ★★★ |
| 7 | Economy event bus | 1 hour | ★★★ |
| 6 | Named focus contexts | 30 min | ★★★ |
| 10 | Changelog / migration guide | 1 hour | ★★★ |
| 8 | Custom rumble | 15 min | ★★ |
| 5 | Animation sequencer | 2 hours | ★★ |
