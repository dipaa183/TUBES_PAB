---
name: "Ikiloh! Es Teler Design System"
description: "Fresh, cool, playful Material Design 3 light-theme design system for the Ikiloh! Es Teler Indonesian mobile ordering and shop management app."
---

## Overview

**Ikiloh! Es Teler** is an Indonesian mobile app for ordering traditional *es teler* (avocado, jackfruit, shaved coconut, and ice cream) and fresh juices, supporting both **Customer** and **Admin** roles. All interface copy is written in friendly, natural Indonesian.

The visual direction blends **Material Design 3** clarity with a **fresh, cool, playful** tropical dessert personality: crisp white cards floating over a cool ice-tinted canvas (`#F7FAFC`), soft sky-blue surfaces (`#E8F4FD`), deep navy typography (`#1E3A7B` / `#14213D`), and vibrant action blue (`#2F8FDB`) pills, accented sparingly by jackfruit yellow (`#F5B82E`) and avocado green (`#8BC34A`). Subtle ice-sparkle and water-droplet motifs reinforce the chilled, refreshing feel without cluttering forms or actions.

## Colors

The palette pairs cool icy neutrals and deep navy authority with bright, appetizing tropical accents.

- **Primary (`#1E3A7B`)**: Deep navy for headings, wordmarks, and top app bars.
- **Action Blue (`#2F8FDB`)**: Primary interactive color for pill buttons, text links, and active navigation states.
- **Surface & Containers**: `#F7FAFC` cool ice-white app background, `#FFFFFF` elevated cards, and `#E8F4FD` light-blue surface highlights.
- **Text**: `#14213D` high-contrast navy-ink for body copy and `#626F84` muted slate-blue for subtitles, hints, and captions.
- **Tropical & Semantic Accents**: Jackfruit yellow (`#F5B82E`) and avocado green (`#8BC34A`) for brand flourishes and status tags; `#E5484D` for inline validation errors and destructive states.

```yaml
colors:
  action-blue: "#2F8FDB"
  action-blue-hover: "#1D6FB8"
  jackfruit-yellow: "#F5B82E"
  avocado-green: "#8BC34A"
  error: "#E5484D"
  on-error: "#181818"
  error-container: "#FFEDEA"
  on-error-container: "#93000A"
  light:
    primary: "#1E3A7B"
    on-primary: "#FFFFFF"
    primary-container: "#E8F4FD"
    on-primary-container: "#1E3A7B"
    surface: "#F7FAFC"
    surface-container-low: "#FFFFFF"
    surface-container: "#E8F4FD"
    surface-container-high: "#D0E4FF"
    on-surface: "#14213D"
    on-surface-variant: "#626F84"
    outline: "#CBD5E1"
    outline-variant: "#E2E8F0"
```

## Typography

**Fredoka** gives display titles and screen headings a rounded, friendly, appetizing character that echoes the "IKILOH!" wordmark. **Nunito** handles all body copy, form labels, helper text, and button labels with generous counters and clear legibility on Android screens.

```yaml
typography:
  display-lg:
    fontFamily: "Fredoka"
    fontSize: 40px
    fontWeight: 700
    lineHeight: 48px
    letterSpacing: -0.5px
  display-lg-mobile:
    fontFamily: "Fredoka"
    fontSize: 32px
    fontWeight: 700
    lineHeight: 38px
    letterSpacing: -0.25px
  headline-lg:
    fontFamily: "Fredoka"
    fontSize: 28px
    fontWeight: 600
    lineHeight: 34px
    letterSpacing: -0.25px
  headline-md:
    fontFamily: "Fredoka"
    fontSize: 24px
    fontWeight: 600
    lineHeight: 30px
    letterSpacing: 0px
  title-lg:
    fontFamily: "Nunito"
    fontSize: 18px
    fontWeight: 700
    lineHeight: 24px
    letterSpacing: 0px
  title-md:
    fontFamily: "Nunito"
    fontSize: 16px
    fontWeight: 700
    lineHeight: 22px
    letterSpacing: 0px
  body-lg:
    fontFamily: "Nunito"
    fontSize: 16px
    fontWeight: 500
    lineHeight: 24px
    letterSpacing: 0px
  body-md:
    fontFamily: "Nunito"
    fontSize: 14px
    fontWeight: 500
    lineHeight: 20px
    letterSpacing: 0px
  label-lg:
    fontFamily: "Nunito"
    fontSize: 16px
    fontWeight: 700
    lineHeight: 20px
    letterSpacing: 0.1px
  label-md:
    fontFamily: "Nunito"
    fontSize: 14px
    fontWeight: 700
    lineHeight: 18px
    letterSpacing: 0.1px
  label-sm:
    fontFamily: "Nunito"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 16px
    letterSpacing: 0.2px
```

## Layout & Spacing

Mobile-first Android layout targeting `390px` viewport width with consistent `16px` (`16dp`) horizontal screen padding and generous vertical breathing room. Interactive touch targets—especially primary pill buttons and text inputs—maintain a minimum height of `48px` (`48dp`).

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 12px
  screen-pad: 16px
  gutter-lg: 20px
  gutter-xl: 24px
  section: 32px
  touch-min: 48px
```

## Elevation & Depth

Soft, cool-tinted ambient shadows (`0 8px 24px -4px rgba(30, 58, 123, 0.08)`) lift white cards above the `#F7FAFC` background without harsh dark borders. Input fields use subtle `1px` outlines (`#CBD5E1`) on `#FFFFFF` that transition to `#2F8FDB` on focus or `#E5484D` when invalid.

## Shapes

Friendly, tactile rounded geometry defines every surface: `20px` (`20dp`) corners for cards and containers, `14px` for text input fields, and `9999px` full pill capsules for primary buttons, chips, and badges.

```yaml
rounded:
  sm: 8px
  DEFAULT: 14px
  input: 14px
  card: 20px
  xl: 24px
  full: 9999px
```

## Motion & Micro-interaction

Interactions feel crisp, buoyant, and refreshing. Button presses and input focus states respond quickly, while loading spinners rotate smoothly inside pill buttons without shifting layout geometry.

```yaml
motion:
  state-change:
    duration: 150ms
    delay: 0ms
    timingFunction: ease-out
  surface-enter:
    duration: 260ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
```

## Voice & Content Strategy

- **Bahasa Indonesia only**: Every visible label, title, subtitle, placeholder, helper text, and error message must be in natural, friendly Indonesian.
- **Tone**: Warm, appetizing, and direct—never stiff or overly formal (*"Masuk untuk mulai memesan"*, *"Segernya Bikin Nagih"*).
- **Action-oriented labels**: Use clear Indonesian verbs for buttons (*"Masuk"*, *"Daftar"*) and concise, helpful inline validation messages (*"Email atau password salah"*, *"Password minimal 6 karakter"*).

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Input Field** → `@components/input-field.html` — `input-field-text`, `input-field-icon`
- **Typography** → `@components/typography.html` — `typography-display`, `typography-body`, `typography-label`
