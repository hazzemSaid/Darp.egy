# Darb Design System

> **Source of truth:** the Darb UI prototype (`darb` HTML prototype, RTL Arabic, iPhone shell).
> **Applies to:** the Darb Android app (`com.example.darp`) and any future client.
> **Status:** v1.0 — foundations and component catalog extracted from the prototype.

Darb is a Cairo community app for running and cycling sessions. The design
language is warm, paper-like and friendly: cream backgrounds, heavy black ink,
one high-energy lime accent, chunky rounded shapes, and bold Cairo typography.
The UI is Arabic-first and right-to-left, with a full English / LTR mirror.

---

## 1. Design principles

1. **Arabic-first, RTL-native.** Every layout is built with logical properties
   (`inset-inline`, `padding-inline`, `margin-inline`). LTR is a mirror, not a
   separate design.
2. **Warm paper, one loud accent.** The canvas is cream (`--bg`), content sits on
   white cards, and lime (`--lime`) is reserved for primary actions, active
   states and "live" energy.
3. **Heavy type, friendly voice.** Cairo at 800–900 for titles; plain, warm
   Egyptian Arabic copy. Numbers are always isolated LTR.
4. **Thick outlines over shadows.** A signature 1.5px border on every card,
   chip and input. Shadows are used only for the primary CTA (hard offset) and
   floating overlays.
5. **Big targets.** Nothing interactive is smaller than 44×44.
6. **State is colour-coded and explicit.** Live = lime, rest = amber,
   emergency = red, success = olive-green. Never rely on colour alone; pair with
   text and icons.
7. **Motion is short and physical.** 150–300ms transitions, springy sheet
   entrance, pulsing live dot; everything respects reduced motion.

---

## 2. Foundations

### 2.1 Color

All colours are theme tokens. Every token below has a light and a dark value.

#### Core palette

| Token | Light | Dark | Usage |
| --- | --- | --- | --- |
| `--bg` | `#FAF3E3` | `#15130E` | App / screen background |
| `--surface` | `#FFFFFF` | `#1D1A14` | Cards, sheets on cards, nav bar |
| `--ink` | `#171310` | `#F4EFE2` | Primary text, active borders |
| `--muted` | `#5F5747` | `#B7AE9B` | Secondary text, captions |
| `--border` | `#E4D8BE` | `#3A342B` | 1.5px hairlines and outlines |
| `--lime` | `#C8F04A` | `#C8F04A` | Brand accent, primary CTA, live |
| `--lime-soft` | `#EDF8D2` | `#2B321F` | Soft accent surfaces, badges |
| `--field` | `#FDFAF1` | `#242019` | Input backgrounds |
| `--error` | `#B3261E` | `#FF9B90` | Validation errors, destructive text |
| `--red` | `#D92D20` | `#FF6B5E` | Notification badges |
| `--on-dark-muted` | `#DCD4BF` | `#CFC7B4` | Secondary text on dark surfaces |

#### Inverse surfaces (dark cards even in light theme)

| Token | Light | Dark | Usage |
| --- | --- | --- | --- |
| `--inverse-bg` | `#171310` | `#0C0A07` | Featured card, toast, streak card |
| `--inverse-fg` | `#FFFFFF` | `#FBF7EC` | Text on inverse |
| `--inverse-muted` | `#DCD4BF` | `#CFC7B4` | Secondary text on inverse |
| `--inverse-track` | `#3A352C` | `#2A251D` | Progress track on inverse |
| `--on-ink` | `#FFFFFF` | `#171310` | Text on `--ink` filled chips |
| `--on-ink-muted` | `#DCD4BF` | `#4F4738` | Secondary text on ink |
| `--accent-ink` | `#171310` | `#171310` | Text/icons on lime |
| `--accent-strong` | `#0E7A5F` | `#7FD9B6` | Small accent text and icons |

#### Utility surfaces

| Token | Light | Dark | Usage |
| --- | --- | --- | --- |
| `--track` | `#EFE3C6` | `#332E25` | Progress / switch tracks |
| `--field-alt` | `#F4ECD4` | `#2A251D` | Phone prefix, alternate fields |
| `--placeholder` | `#968B74` | `#8E8472` | Input placeholders |
| `--err-soft` | `#FFF0EC` | `#3A211D` | Error summary background |
| `--err-field` | `#FFF6F3` | `#2E1D1A` | Invalid input background |
| `--ok-bg` | `#DFF5C8` | `#26351B` | Success pill background |
| `--ok-fg` | `#2E4A12` | `#CDEFAF` | Success pill text |
| `--ok-border` | `#B9DD8E` | `#48652D` | Success pill border |
| `--grab` | `#CBBE9E` | `#4A4437` | Sheet grab handle |
| `--media-ph` | `#EDE3CB` | `#262119` | Image placeholder |
| `--tag-muted-bg` | `#EFE9D8` | `#2A251D` | Neutral tag background |
| `--nav-bg` | `rgba(255,255,255,.97)` | `rgba(21,19,14,.97)` | Bottom navigation |
| `--stage-glow` | `rgba(255,255,255,.92)` | `rgba(255,255,255,.05)` | Device-stage radial glow |

#### Map palette

Maps are drawn as inline SVG, never a real map provider in the prototype.

| Token | Light | Dark |
| --- | --- | --- |
| `--map-ground` | `#F1E9D2` | `#211D15` |
| `--map-water` | `#BFE0E8` | `#173038` |
| `--map-road` | `#FFFFFF` | `#3D372C` |
| `--map-minor` | `#E3D5B4` | `#2B261E` |
| `--map-label` | `#5F5747` | `#B7AE9B` |
| `--map-route` | `#171310` | `#E8E1CF` |
| `--map-pin-ring` | `#171310` | `#0C0A07` |
| `--illus-ink` | `#171310` | `#E6DFCF` |

#### Session-state palette

Used across the session-day hero, live view, banners and state pills.

| Token | Light | Dark | Meaning |
| --- | --- | --- | --- |
| `--rest-bg` | `#FFF4E0` | `#332611` | Rest stop background |
| `--rest-fg` | `#7A4A00` | `#FFD9A0` | Rest stop text |
| `--rest-border` | `#F0C77A` | `#6B4E1F` | Rest stop border |
| `--rest-solid` | `#B45309` | `#F0B35A` | Rest stop filled action |
| `--rest-ring` | `rgba(180,83,9,.22)` | `rgba(240,179,90,.25)` | Rest glow |
| `--sos-bg` | `#FFF0EC` | `#3A1D1A` | Emergency background |
| `--sos-fg` | `#A31B12` | `#FFB4A8` | Emergency text |
| `--sos-border` | `#F3B4AC` | `#7A3831` | Emergency border |
| `--sos-solid` | `#C0392B` | `#FF6B5E` | Emergency filled action |
| `--sos-ring` | `rgba(192,57,43,.22)` | `rgba(255,107,94,.25)` | Emergency glow |
| `--live-ring` | `rgba(200,240,74,.45)` | `rgba(200,240,74,.25)` | Live pulse ring |

#### Status and avatar colours

Status dots (roster, people strip):

| Status | Colour |
| --- | --- |
| Arrived | `#2FA36B` |
| On the way | `#D99A2B` |
| Not yet | `#9B917F` |
| Self | `--lime` with `--accent-ink` border |

Avatar tones (`data-tone="0…4"`), light → dark:

| Tone | Light | Dark |
| --- | --- | --- |
| 0 | `#F6E7C8` | `#3B3222` |
| 1 | `#DFF5C8` | `#2C3A22` |
| 2 | `#FFE3D3` | `#3E2A22` |
| 3 | `#E3E7FF` | `#272C42` |
| 4 | `#FBE3EC` | `#3B2630` |

Avatar initials always use `--accent-ink` on light tones and `--ink` on dark tones.

#### Colour rules

- **Lime is an accent, never body text on cream.** It is used for: primary
  buttons, active pills/segments, brand mark, live dot, success check icons on
  dark, and progress fills.
- **Ink is for text and "selected" fills.** When a chip/option card is selected
  it flips to `--ink` background with `--on-ink` text.
- **Rest / SOS / live always come as a set** (`-bg`, `-fg`, `-border`, `-solid`,
  `-ring`). Never hand-pick a subset.
- **Dark theme keeps lime identical** and swaps everything else; switches invert
  (lime track, ink knob).

### 2.2 Typography

**Families**

| Language | Family | Weights loaded |
| --- | --- | --- |
| Arabic (default) | **Cairo** | 400, 500, 600, 700, 800, 900 |
| English | **Manrope** | 500, 600, 700, 800 |

Fallback stack: `-apple-system, system-ui, "Segoe UI", "Helvetica Neue", Arial, sans-serif`.

**Scale**

| Role | Size | Weight | Line-height | Notes |
| --- | --- | --- | --- | --- |
| Title XL | 34px | 900 | 1.3 | Screen `h1`, letter-spacing −0.5px |
| Title LG | 26px | 900 | 1.35 | Section/page titles |
| Title MD | 20px | 800 | 1.4 | Card headings |
| Brand | 23px | 900 | 1.2 | Logo wordmark |
| Top-bar title | 21px | 900 | 1.3 | |
| Lede | 16.5px | 600 | 1.75 | Muted intro paragraphs |
| Body | 15–17px | 700–800 | 1.5–1.7 | Cards, lists |
| Small | 14px | 600–800 | 1.65 | Meta, captions |
| Kicker | 14px | 800 | 1.5 | Muted, preceded by a 22×3px ink dash |
| Hint | 13.5px | 600 | 1.65 | Field helper text |
| Error | 14px | 800 | 1.6 | `--error` |
| Button (primary) | 18px | 900 | 1 | |
| Button (dark) | 17px | 900 | 1 | |
| Button (ghost) | 16.5px | 800 | 1 | |
| Pill / chip | 15px | 800 | 1 | |
| Input | 17px | 700 | 1.4 | Placeholder weight 600 |
| Field label | 16px | 800 | 1.4 | |

**Numerals**

- All numbers use `.num`: `direction: ltr; unicode-bidi: isolate; font-weight: 800`.
- Arabic UI renders Arabic-Indic digits (`٠١٢٣٤٥٦٧٨٩`) via `arNum()`;
  English renders Western digits.
- Use `<bdi class="num" dir="ltr">` inside RTL sentences so phone numbers,
  paces and distances never reorder.
- Clock/pace displays use `font-variant-numeric: tabular-nums`.

### 2.3 Spacing and layout primitives

**Screen rhythm**

| Property | Value |
| --- | --- |
| Screen padding | `10px 20px 44px` |
| Screen with bottom nav | `padding-bottom: 128px` |
| Section gap | 14–18px |
| Card padding | 20px (compact 14–18px) |
| Gap scale | 2, 3, 4, 6, 8, 9, 10, 12, 14, 16, 18, 20, 22, 24, 26 |

**Layout primitives (`OD-LAYOUT-PRIMITIVES v1`)**

Structure-only utility classes; product styles always win over them.

| Class | Purpose |
| --- | --- |
| `.od-stack` | Vertical flex, `--od-gap` |
| `.od-row` / `.od-row-top` | Horizontal flex, centered / top-aligned |
| `.od-cluster` | Wrapping flex row |
| `.od-fill` / `.od-fixed` | `flex: 1 1 0` / `flex: none` |
| `.od-grid` | Grid, `--od-cols` (default 3) |
| `.od-stat`, `.od-field`, `.od-cell` | Tiny stacked label/value groups |
| `.od-tile` | Auto rows then fill |
| `.od-media` | Block media with `--od-ratio` |
| `.od-icon` | Inline SVG sized by `--od-icon-size` |
| `.od-truncate`, `.od-clamp-2/3`, `.od-lines-2` | Text overflow |
| `.od-nowrap`, `.od-keep` | Wrapping control |
| `.od-screen` | 3-row screen: header / scroll / footer |
| `.od-scroll` | Contained vertical scroll |
| `.od-rail` | Horizontal snap rail with edge padding |
| `.od-spacer` | Invisible flex spacer |
| `.od-touch` | Minimum 44×44 target |

Defaults: `--od-gap: 8px` (grid 12px), `--od-rail-pad: 16px`.

### 2.4 Shape, borders and elevation

| Token | Value | Applied to |
| --- | --- | --- |
| `--r-card` | 24px | Cards, media frames |
| `--r-control` | 16px | Inputs, selects |
| `--r-sheet` | 28px | Bottom sheets (top corners) |
| Button radius | 18px | Primary / dark / ghost buttons |
| Option card | 20px | Selectable rows |
| Dark feature card | 28px | Featured session |
| Pill / chip / badge | 999px | All pills |
| Phone shell | 60px outer / 48px screen | Prototype device frame |
| Icon mark | 11px | Logo tile (34×34) |

**Borders:** 1.5px is the default hairline (`--border`). Dashed 1.5px for an
unset route picker; solid when set.

**Focus ring:** `outline: 3px solid var(--ink); outline-offset: 2px; border-radius: 8px`.

**Elevation**

| Element | Shadow |
| --- | --- |
| Primary button | Hard offset `0 2px 0 rgba(23,19,16,.85)` (pressed: 1px inset) |
| Toast | `0 14px 32px rgba(23,19,16,.35)` |
| Sheet | Scrim `rgba(23,19,16,.48)` + top border |
| Device frame (prototype only) | Layered inset + drop shadows |

No soft drop shadows on cards. Separation comes from borders and background.

### 2.5 Iconography

- Inline SVG only, `viewBox="0 0 24 24"`.
- Stroke icons: width 1.9 default, 2.2–2.4 for emphasis arrows/checks, round caps
  and joins.
- Filled icons for flame, pause, play, share/status glyphs (status bar).
- Size is controlled by `--od-icon-size` (12–30px; 17–21px typical).
- Directional icons (back/forward arrows) carry `.dir-flip` and mirror
  horizontally in LTR (`transform: scaleX(-1)`).
- Icon-only buttons are always 44×44 with an `aria-label`.
- No icon fonts, no emoji as iconography.

### 2.6 Imagery

- Stock photography for sessions (running / cycling), always `object-fit: cover`.
- Aspect ratios: onboarding 4/3.4, featured dark card 16/9, list card 16/8.5,
  details hero 16/10, confirmation card 16/8.2, map frame 4/3.1, inline map 16/7.5.
- Media overlays use a bottom gradient (`rgba(10,8,6,.88) → transparent`) for
  captions and a lime tag chip at the top-inline-start corner.
- Avatars are circular, 1.5px border, initials on a tone background.
- Empty states use hand-drawn-look inline SVG illustrations in
  `--illus-ink` + lime fills.

---

## 3. Theming

- Three modes: **light**, **dark**, **auto** (`data-theme-mode`), resolved into
  `data-theme="light|dark"`.
- Auto follows `prefers-color-scheme` and updates on system change.
- Persistence: `darb-theme` (mode) and `darb-lang` in `localStorage`
  (with in-memory fallback).
- Language drives `lang`, `dir` (`rtl` / `ltr`) and `data-lang`.
- Use `color-scheme: light|dark` so native controls match.
- In the Android app this maps to `values/` + `values-night/` resources and
  `AppCompatDelegate.setDefaultNightMode(...)`.

---

## 4. Components

Class names in parentheses are the prototype reference for traceability.

### 4.1 Phone shell (prototype only)

iPhone frame (`393×852` screen, 12px bezel, dynamic island, status bar, home
indicator, hardware buttons). Not part of the product UI; it exists only for
previewing.

### 4.2 Top bar and brand (`.topbar`, `.brand`, `.logo-mark`, `.btn-pill`)

- Row, space-between, min-height 48, gap 12.
- Logo mark: 34×34 lime tile, radius 11, 1.5px ink border, bold "د".
- Wordmark: 23px/900.
- Top-bar title: 21px/900, centered when used alone.
- Right/left actions: pill button or icon-only pill.

### 4.3 Buttons

| Variant (`.btn-primary`, `.btn-dark`, `.btn-ghost`, `.btn-pill`, `.link-btn`) | Background | Text | Height | Radius |
| --- | --- | --- | --- | --- |
| Primary | `--lime` | `--accent-ink`, 18/900 | 58 | 18 |
| Dark | `--inverse-bg` | `--lime`, 17/900 | 58 | 18 |
| Ghost | `--surface` + 1.5 border | `--ink`, 16.5/800 | 56 | 18 |
| Pill | `--surface` + 1.5 border | `--ink`, 15/800 | 44 | 999 |
| Pill icon-only | same | same | 44×44 | 999 |
| Link | transparent | `--muted`, underlined | 44 | — |

**States:** default, pressed (`scale(.97)` / `translateY(1px)`), disabled
(opacity .55, no shadow), loading (inline spinner replaces label, button
disabled), active toggle (chip flips to ink).

Pill count badge: `--inverse-bg` background, lime text, 22px tall, 12/900.

### 4.4 Form fields

- `.field`: grid with 8px gap; label 16/800; hint 13.5/600 muted; error 14/800.
- `.input`: 54px min-height, radius 16, field background, 1.5px border, 17/700.
  - Focus: ink border + 3px lime ring `rgba(200,240,74,.65)`.
  - Invalid: `--error` border, `--err-field` background, `aria-invalid="true"`.
- `.phone-row`: prefix tile (68px min-width, `--field-alt`, 17/900, LTR) + tel
  input.
- `.pass-wrap` + `.eye-btn`: 44×44 toggle, input padded on the inline-end.
- `select.input`: custom 18px chevron, inline-start padding 44, position flips in
  LTR.
- `.otp-row`: 4 boxes, LTR row, 64px tall, centered 26/900 digits.
- `.err-summary`: soft error card with a list of anchor links to invalid fields.
- `.pw-checks`: live password rules with check circles that turn lime when met.

**Validation model:** validate on blur and on submit; never only on submit.
Show field errors inline and a summary above the form when multiple fields fail.

### 4.5 Segmented control (`.segmented`)

Pill container (surface, border, 5px padding, 4px gap). Buttons are 48px tall,
radius 999, 15.5/800 muted. Active: lime fill, ink text, inset 1.5px ink ring.
A compact variant (`.view-seg`: 38px tall, 14px) is used in the home header.

### 4.6 Chips (`.chip`)

46px min-height (42 in dense groups), radius 999, 1.5px border, 15/800.
Active: `--ink` background, `--on-ink` text. Removable chips append a 20px
circular "×" (`.chip-x`). Quick-pick chips wrap.

### 4.7 Option card (`.option-card`)

Full-width selectable row, 64px min-height, radius 20, padding 14/18.
Title 17/900 + sub 13.5/600 muted. Trailing 28px check circle (transparent until
active). Active: ink background, on-ink text, lime check circle.

### 4.8 Switch, stepper, progress

- **Switch (`.switch`)**: 56×34, track `--track`, 26px knob. Checked: ink track,
  lime knob (dark theme inverts: lime track, ink knob). Thumb translates toward
  the inline-end.
- **Seats stepper**: 48×48 square buttons (radius 14) around a 19/900 value.
- **Seats progress (`.progress`)**: 8px track, lime fill with a thin ink inset,
  `role="progressbar"` with `aria-valuenow/max`.
- **Step bar (`.stepbar`)**: 8px, ink fill, used for signup progress.
- **Signup stepper (`.stepper`)**: 4 equal step items, 32px dot + 11.5/800 label;
  current = lime dot, done = ink dot with check.

### 4.9 Cards and media

- **`.card`**: surface, 1.5px border, radius 24, padding 20.
- **`.session-card`**: media 16/8.5 + body (title 20/900, meta row, organizer,
  seats progress). Entire card is a button.
- **`.card-dark`**: inverse background, radius 28, media 16/9, lime CTA inside.
- **`.media-frame`**: rounded media container with 1.5px border; optional
  `.media-tag` (top-inline-start) and `.media-foot` (gradient caption bar).
- **`.tag-chip`**: lime 30px pill, 13/900. `.tag-soft` variant uses lime-soft
  with border.
- **`.organizer-row`**: avatar 32–34px + name, 14.5/700.
- **`.avatar` / `.avatar-stack`**: overlapping −10px, tone backgrounds, optional
  `.status-dot`.
- **`.stat-strip`**: two stats separated by a 1.5px vertical rule.

### 4.10 Navigation

- **Bottom nav (`.bottom-nav`)**: absolute bottom, 4 items (Home, My sessions,
  Host, Account), border-top, safe-area padding. Item: icon pill 58×31 + 13/800
  label. Active: lime pill with inset ink ring and ink text. Badge: red 20px
  pill with 2px nav-background ring.
- **Sticky CTA (`.sticky-cta`)**: bottom action bar with meta row (seats left)
  and a primary button; fades into the background with a gradient.
- **Back navigation**: a 44×44 pill with a chevron; a stack keeps history and
  falls back to a screen-specific parent.

### 4.11 Overlays

- **Sheet (`.sheet-panel` + `.scrim`)**: bottom sheet, radius 28 top, max-height
  88%, grab handle 44×5, slide-up entrance, scroll contained. Focus moves in on
  open and returns on close; Escape and scrim click close; Tab is trapped.
- **Toast (`.toast`)**: inverse card, radius 16, lime check icon, 15/800,
  bottom offset above the nav, auto-dismiss ~3.4s, `role="status"`.
- **Map picker (`.map-picker`)**: full-screen overlay with header, SVG map,
  road list, optional note, sticky confirm.

### 4.12 Maps

Inline SVG maps using the map palette: ground, water (Nile), major roads (11–13px
white strokes), minor roads (5–6px), labels in Cairo 14–15/800, dashed route
lines, lime start pin with ink ring, and lime live dot with a pulsing ring.
Map pins are 44×44 hit areas containing a 34px teardrop (`border-radius:
50% 50% 50% 4px`, rotated −45°).

### 4.12.1 Route picker (`.route-box`)

Dashed 1.5px box (solid when a route is set), 82px min-height, 88×66 mini-map
thumbnail, route name 16/900, meta 13/700 muted, lime CTA pill.

### 4.13 Session-day surfaces

- **Day hero (`.day-hero`)**: radius 30, padding 22, inverse by default.
  Variants:
  - `is-rest`: amber card (rest triad), amber primary button.
  - `is-sos`: red card (SOS triad), red primary button.
  - `is-cancel`: muted neutral card.
  - Contains kicker (with live dot), big count (44/900 lime; countdown or
    elapsed clock with tabular numerals), 25/900 title, 14.5/700 sub, action
    stack.
- **Live banner (`.live-banner`)**: compact inverse banner with pulsing dot,
  kicker, title, sub and a 40px lime go button. `rest` / `sos` variants.
- **Live hero (`.live-hero`)**: inverse card with lime 58/900 elapsed clock,
  three stat tiles (distance / pace / stops) on translucent surfaces.
- **Banner card (`.banner-card`)**: rest / SOS / calm variants with icon tile,
  title, body and pill actions.
- **People strip (`.people-strip`)**: horizontal avatar rail with status dots,
  62px items.
- **Hold-to-SOS (`.hold-btn`)**: 62px tall, SOS triad; a fill layer expands over
  1.4s (transform-origin follows direction); keyboard Enter opens the SOS sheet
  directly.
- **State pills (`.ms-state`)**: dark (host), live (lime + dot), check-in,
  rest, SOS, ended, cancelled.
- **Roster rows (`.roster-row`)**: avatar + name/sub + trailing status chip
  (ok / onway / neutral).
- **Host panel (`.org-panel`)**: host badge, quick chips, action stack,
  destructive links.

### 4.14 Summary surfaces

- **Summary hero**: 84px circular mark (lime for complete, lime-soft for
  partial/past, inverse for host) with 10px halo ring, kicker, 32/900 title,
  lede.
- **Stats trio**: three bordered tiles with 22/900 numbers.
- **Streak bump**: inverse card with flame icon, bold streak line, week dots.
- **Rate chips**: tags that turn lime when selected.
- **Finale animation**: confetti burst + springy mark + sequential rise of the
  content (see Motion).

### 4.15 Feedback and state components

- **Success pill (`.pill-ok`)**: olive-green pill with check, 13.5/900.
- **Empty / offline cards**: illustration + title + lede + primary and ghost
  actions.
- **Auth gate banner (`.auth-gate`)**: lime-soft info card explaining why
  sign-in is required, with the pending action resumed after login.
- **Guest hint (`.guest-hint`)**: dismissible info row for guest browsing.
- **Error summary**: see 4.4.
- **Spinner (`.spinner`)**: 20px, 3px ring, ink top segment, 0.7s linear.

---

## 5. Patterns

### 5.1 Navigation model

- Single-page stack navigation with named screens. Back pops the stack and
  falls back to a screen-specific parent (details → home, profile steps →
  previous step, day → my sessions, etc.).
- Bottom nav tabs: **Home**, **My sessions**, **Host**, **Account**.
  Settings and publishing results map back to their parent tabs.
- Sheets and full-screen pickers are overlays, not stack entries; they trap
  focus and restore it on close.

### 5.2 Auth gating

- Guests can browse sessions, filters and the map.
- Viewing details, booking, opening a session day, going live, publishing,
  my-sessions and profile require sign-in.
- The gate stores the pending intent, resumes it automatically after sign-in,
  and shows a banner explaining the pending action.

### 5.3 Session lifecycle

Phases computed from the demo clock:

```
upcoming ──(T-2h)──► soon ──(T-30m)──► checkin ──(T)──► live ──(T+60m)──► ended
                                                    │
                                     rest (paused) ◄┘► resumed
                                     sos (open) ──► resolved
```

- `upcoming`: > 2h before start. Countdown only within 6h.
- `soon`: T−2h to T−30m.
- `checkin`: T−30m to T. Check-in, "I'm here", "running late", cancel.
- `live`: T to T+60m. Live clock, distance, pace, stops, roster, SOS/rest.
- `ended`: after 60 minutes or when the host closes → summary.
- `cancelled` and `left early` short-circuit to the summary.
- Rest pauses the clock; SOS is a separate overlay state that must be resolved.

### 5.4 Forms

- Labels always visible (no placeholder-only fields).
- Validate on blur; on submit mark all invalid fields and focus the first.
- Error text is actionable and in the user's language.
- Buttons show a spinner while submitting and restore their label after.

### 5.5 Feedback

- Every mutation (book, cancel, filter apply, route saved, report sent) ends
  with a toast.
- Toasts are single-line status messages, never the only indication of an
  error (errors stay inline).
- Loading is shown inside the triggering button, not as a global overlay.

### 5.6 Empty & offline states

Each has an illustration, a friendly title, an explanatory lede, and one
primary + one ghost action. Offline hides live content and offers retry and
"my sessions".

---

## 6. Motion

| Name | Duration / easing | Used for |
| --- | --- | --- |
| `screenIn` | .28s ease-out (fade + 10px up) | Screen transitions, toast |
| `sheetIn` | .3s ease-out (48px up + fade) | Bottom sheets, map picker |
| `spin` | .7s linear infinite | Loading spinner |
| `livePulse` | 1.9s ease-out infinite | Live dot ring |
| `mapPing` | 2s ease-out infinite | Live map position ping |
| `vsPop` | .4s ease-out | Verification success mark |
| Hold fill | 1.4s linear | Hold-to-SOS |
| Summary finale (`sumBurst`, `sumMark`, `sumRing`, `sumTick`, `sumRise`, `sumStat`) | .45–1.25s staggered | End-of-session celebratory summary |
| Micro transitions | .15–.2s | Press scale, background/colour changes |

**Reduced motion:** when `prefers-reduced-motion: reduce`, all animations and
transitions are disabled; content appears in its final state.

---

## 7. Accessibility

- **Touch targets:** ≥ 44×44 (`.od-touch`, pill buttons, icon buttons, OTP
  boxes, switch container spacing).
- **Focus:** visible 3px ink ring with 2px offset on every interactive element;
  `:focus-visible` only, never removed.
- **Semantics:**
  - `role="switch"` + `aria-checked` for toggles.
  - `aria-pressed` for toggle chips / option cards.
  - `role="tab"` + `aria-selected` for segmented controls.
  - `aria-modal="true"` + labelled dialogs for sheets; focus trap + restore.
  - `aria-invalid` + `aria-describedby`-style inline errors on inputs.
  - `aria-live="polite"` for dynamic lists (session list).
  - `role="progressbar"` with `aria-valuenow` / `aria-valuemin` / `aria-valuemax`.
  - Icon-only controls always carry `aria-label`.
- **Colour contrast:** ink on cream and ink on lime pass AA for body/large text;
  never put lime text on white for reading.
- **State never colour-only:** pair with label, icon or dot pattern.
- **Text scaling:** layouts are flexible grids; long Arabic labels wrap
  (`overflow-wrap: anywhere`) instead of truncating critical text.

---

## 8. Internationalization & RTL

- **Arabic (default, RTL)** and **English (LTR)**. Direction is set on `<html>`
  and propagates via logical properties.
- Use `inset-inline-start/end`, `padding-inline`, `margin-inline` instead of
  left/right.
- Directional icons mirror with `.dir-flip` in LTR.
- Numbers, phone numbers, paces and clock strings are isolated LTR
  (`bdi.num`); Arabic digits are used in Arabic copy.
- Arabic uses Cairo; English switches the family to Manrope.
- Strings live in one lookup table (`STATIC_EN` in the prototype) mapping
  Arabic source strings to English, plus per-session `en` objects for content.
- Never concatenate sentences from translated fragments if the language can
  reorder them; provide full string templates with placeholders.

---

## 9. Android implementation mapping

When porting the prototype to `com.example.darp`:

### 9.1 Resources

```
res/values/colors.xml          → light tokens (darb_* names)
res/values-night/colors.xml    → dark tokens
res/values/dimens.xml          → radii, spacing, touch targets
res/values/styles.xml         → component styles / Material overlay
res/font/                     → Cairo, Manrope
```

Suggested colour names:

| Prototype | Android |
| --- | --- |
| `--bg` | `darb_bg` |
| `--surface` | `darb_surface` |
| `--ink` | `darb_ink` |
| `--muted` | `darb_muted` |
| `--border` | `darb_border` |
| `--lime` | `darb_lime` |
| `--lime-soft` | `darb_lime_soft` |
| `--field` | `darb_field` |
| `--error` | `darb_error` |
| `--red` | `darb_red` |
| `--inverse-bg` / `--inverse-fg` | `darb_inverse_bg` / `darb_inverse_fg` |
| `--accent-ink` / `--accent-strong` | `darb_accent_ink` / `darb_accent_strong` |
| `--rest-*` | `darb_rest_bg/fg/border/solid` |
| `--sos-*` | `darb_sos_bg/fg/border/solid` |

Suggested dimens: `darb_corner_card 24dp`, `darb_corner_control 16dp`,
`darb_corner_sheet 28dp`, `darb_touch_min 44dp`, `darb_screen_padding 20dp`,
`darb_control_height 54dp`, `darb_button_height 58dp`.

### 9.2 Unit conversion

The prototype is authored in px inside a 393px-wide shell. Treat 1px ≈ 1dp at
baseline and convert text sizes to `sp`; large titles (34) should use
`autoSizeText` or a max/min range so they survive large font scales.

### 9.3 Component mapping

| Prototype | Material / Android |
| --- | --- |
| `.btn-primary` | `MaterialButton` with custom background + text appearance |
| `.btn-pill` | `MaterialButton` (outlined, radius 999) |
| `.input` | `TextInputLayout` (boxed/outlined) + `TextInputEditText` |
| `.chip` | `Chip` (filter/choice) |
| `.segmented` | `MaterialButtonToggleGroup` or custom |
| `.switch` | `SwitchMaterial` |
| `.card` | `MaterialCardView` |
| `.bottom-nav` | `BottomNavigationView` |
| `.sheet-panel` | `BottomSheetDialogFragment` |
| `.toast` | Custom view (Snackbar is a fallback) |
| `.option-card` | Custom selectable constraint layout |
| `.progress` | `LinearProgressIndicator` |
| Maps | `MapView` (Google Maps) with route polyline + custom pins |

If/when the app migrates to Jetpack Compose, these become `MaterialTheme` colour
schemes, `Typography`, `Shapes`, and composables (`DarbButton`, `DarbChip`,
`DarbSessionCard`, …) that mirror the same token names.

---

## 10. Do and don't

| Do | Don't |
| --- | --- |
| Keep lime for one primary action per view | Paint large text or backgrounds lime |
| Use 1.5px ink/cream borders for structure | Add soft shadows to cards |
| Isolate numbers LTR inside Arabic | Let RTL reorder phone numbers or paces |
| Pair state colour with a label/icon | Communicate SOS/rest/live by colour alone |
| Use logical CSS properties | Use `left`/`right` in RTL layouts |
| Keep 44×44 minimum targets | Shrink icon buttons below 44 |
| Validate on blur and submit | Only show errors after submit |
| Flip selected chips to ink | Use lime for selected chips |
| Respect reduced motion | Animate essential content in |
