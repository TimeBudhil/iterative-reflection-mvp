# Iterative Reflection: Visual identity

_Last updated: 2026-12-25_

Covers the mobile app (React Native, student portal only) and the web app (all portals). Lines without a platform apply to both.

## Principles

- Mobile uses the platform's own look first: on iOS, glass only where the system adds it (tab bar, toolbars, sheets), never on content; on Android, Material conventions and no glass at all.
- Content is plain and opaque on a flat background, with no gradients. Mobile joins white rows into inset groups; web uses few boxes and separates sections with hairlines.
- Web shows one thing at a time: a large title, then one column to read or act on.
- One filled primary button per screen, the rest quiet. Color carries meaning, not decoration. Yes, maybe and no always have an icon or label too.
- Explore cards leave with "Fade & shrink". Other animations are undecided; respect the system's reduced-motion setting.

## Tokens

- **Colour (light, Pearl):** background `#F3F1EE`, surface `#FFFFFF`, surface-alt `#E8E5E1`, primary `#2B2F3A`, on-primary `#FFFFFF`, text `#17181C`, text-muted `#575A63`, border `#17181C` at 12%, highlight `#E8D9B5` (fill only), highlight-text `#5F4900`, yes `#1B7347`, maybe `#855600`, no `#B3261E`
- **Colour (dark, Graphite):** background `#0F1012`, surface `#1B1C20`, surface-alt `#26282D`, primary `#E8E9EE`, on-primary `#111216`, text `#F2F3F5`, text-muted `#A6A9B2`, border `#FFFFFF` at 14%, highlight `#8E96FF` (fill only), highlight-text `#BBC0FF`, yes `#6EE7A0`, maybe `#FFC857`, no `#FF8A80`
- **Type (web):** Geist; page title `44px` bold, question `30px` bold, item title `24px` semibold, section title and lead text `20px`, body `16px`, small `14px`
- **Type (mobile):** the system font, not rounded; the system's text styles (large title, headline, body, footnote, caption), so text follows the user's size setting
- **Spacing (web):** base `4px`; page padding `24px`, title to content `40px`, sections `32px` above and below; Explore card radius `16px`
- **Spacing (mobile):** radius at most `16` (groups `16`, smaller blocks about half their size in the prototype); capsules for chips and pickers
- **Android differences:** chip radius `8`, sheet top corners `28`, bottom bar height `80`, touch targets at least `48`

## Layout

- Mobile: tab bar with five tabs: Explore, Feed, Journey, Guides, Me.
- Mobile: each tab opens with a large title, then one scrolling column.
- Mobile: lists are inset groups of white rows with hairline separators.
- Mobile: reading an experience and reflecting are full-screen flows with their own close button.
- Android bars: opaque tonal bottom bar with icon, label and a pill behind the selected icon; opaque top bar with a left-aligned title and a back arrow.
- Android surfaces: opaque bottom sheets with a drag handle, pill buttons, tonal pressed states, snackbar messages, and the 1–10 scale as two rows of five.
- Web shell: sticky top bar (max `1024px`) with the name, centred text links with the current one underlined, and Sign out; no sidebar. Made for `1280px` and up, usable at `768px`.
- Web column: `640px` for students, `768px` for staff pages and Compare, `448px` for sign-in.
- Web pages: Explore is one centred card with the unlock progress above and the swipe buttons below; reflecting is one question per step, then the verdict; lists are large text links split by hairlines.

## How it was picked

- Mobile: prototype `iterative-reflection-mobile-frontend/prototypes/visual-identity/`, variant P3 "Pearl Native" (D123); student portal only (D124); React Native (D125).
- Android: same prototype, variant P3A "Android Material" (D126).
- Web: prototype `iterative-reflection-frontend/src/prototypes/web-identity/`, variant W3 "Pearl Reader" (D127).
