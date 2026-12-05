# Visual system

What the app uses today, written down so a change can be checked against it. Everything here
already exists in the code; nothing in this file introduces a new token except the motion steps
in `AppMotion`.

The tokens live in `composeApp/src/commonMain/kotlin/org/spotube/spotube`:

- colours, type scale and shapes: `core/ui/theming/AppTheme.kt`
- motion: `core/ui/motion/AppMotion.kt`
- per-component looks: `core/ui/theming/engine/AppSlots*.kt`

Themes can override most of this through the theme document (`tokens.*`). Use the token, not the
literal, so a theme change reaches the screen.

## Type

`AppDefaultTypography` defines thirteen styles. Sizes in `sp`, line height in `sp`.

| Style | Size | Line height | Weight |
| --- | --- | --- | --- |
| displaySmall | 36 | 44 | Normal |
| headlineLarge | 32 | 40 | Normal |
| headlineMedium | 28 | 36 | Normal |
| headlineSmall | 24 | 32 | Normal |
| titleLarge | 22 | 28 | Medium |
| titleMedium | 16 | 24 | Medium |
| titleSmall | 14 | 20 | Medium |
| bodyLarge | 16 | 24 | Normal |
| bodyMedium | 14 | 20 | Normal |
| bodySmall | 12 | 16 | Normal |
| labelLarge | 14 | 20 | Medium |
| labelMedium | 12 | 16 | Medium |
| labelSmall | 11 | 16 | Medium |

Rules:

- Reach for a style before writing a `TextStyle`. If a size is genuinely missing, add it to the
  scale so the next screen can use it too.
- The scale stops at Medium. Screens use `copy(fontWeight = FontWeight.SemiBold)` for emphasis
  (38 call sites) and `Bold` for a selected state (7). That is the de-facto rule: SemiBold is
  emphasis, Bold is selection.
- The font family comes from the theme (`PlatformFont.kt`), so do not set one. Two exceptions are
  deliberate: monospace for technical strings (paths, URLs, logs) and the script font on the
  welcome wordmark.

## Spacing

The working rhythm is a 4dp grid. Measured across the app, the steps in use are:

| Step | Where |
| --- | --- |
| 2, 4 | inside a control: icon to label, chip padding |
| 6, 8 | between items of the same group: list rows, icon buttons |
| 10, 12 | between groups inside a card or row |
| 16 | screen edge padding, section padding |
| 24, 32 | between sections, page-level breathing room |

4, 8, 12 and 16 carry most of the layout (34, 23, 32 and 32 call sites). 6, 10 and 14 are a second,
finer rhythm used inside rows; they are not a mistake, but they are also not a scale step, so
prefer 4/8/12/16 when you are not matching an existing neighbour.

## Corners

Three tokens, in `AppDefaultShapes`:

| Token | Radius | Use |
| --- | --- | --- |
| small | 8dp | chips, small tiles, inner boxes |
| medium | 12dp | panels, cards, dialogs |
| large | 16dp | full-width sheets and hero containers |

Beyond the tokens: a pill uses half its height (a 36dp field gets 18dp), and 4-6dp is allowed for
micro elements such as progress bars and badges. Anything else should be one of the three tokens.

Theme slot defaults (`AppSlots*.kt`) carry their own values (10, 14) because they define the
default look of slot-based components; they are intentionally not folded into the tokens.

## Elevation

Elevation is a theme property, not a design decision per screen: use
`millenniumSurface(...)`, `appPanelBrush()` and the slot backgrounds, which read the theme's
panel, bevel and border. `shadowElevation` appears only on floating surfaces (the music browser's
action stack, menus, sheets).

## Motion

`AppMotion` has three steps, all on Compose's default `FastOutSlowInEasing`:

| Step | Duration | Use |
| --- | --- | --- |
| fast | 140ms | a control answering a touch, a row appearing, a fade out |
| standard | 200ms | a panel, list or label changing because the user asked |
| emphasized | 300ms | screen-sized movement, lyric line hand-over |

Exceptions, all deliberate:

- card press and hover: driven by the theme (`MediaCardSurface`, `FeaturedCarousel`), so a theme
  can set its own timing;
- navigation: `NavTransitions` owns one set of constants for enter/exit/pop;
- loops: shimmer (1500ms), the loading spinner (800ms) and the now-playing equaliser (1100ms) are
  continuous and have their own rhythm.

## Colour

- Use `AppTheme.colors` (or `MillenniumTheme.colors` for surfaces) and `appBackground()`,
  `appPanelBrush()`, `appBevelBrush()`. Those follow the active theme.
- Hardcoded colours are allowed only where the colour is the content: brand marks, icon vector
  assets, and the per-plugin ability colours.
- No literal greys or whites for text; `onSurfaceVariant` and `muted` are the two levels.

## Icons

- Sizes in use: 12, 16, 20, 24dp, plus 14 and 18 for a few legacy spots. The intent is
  16dp inside a control, 20dp as a leading or trailing icon, 24dp for a primary action.
- Minimum touch target is 48dp; an icon smaller than that sits inside a 48dp button.
- The app draws from two families: Iconsax (filled, 183 files) and Feather (2px stroke, 25 files).
  They are visible side by side in a few screens. Unifying needs assets the repo does not have
  (there is no Iconsax chevron, copy or warning), so it stays open.
