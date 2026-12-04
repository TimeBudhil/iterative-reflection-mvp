# 09: Security headers, origins and config

**What to build:** Verify the security and config bars: the CSP header on every page holds the five required directives with a `frame-src` matching the backend's embed hosts and no `script-src` (D16); the existing embed assertion (iframe `sandbox`, `rel="noopener noreferrer"`) passes; public and per-role pages load no third-party scripts, fonts or styles; the only env reads are the build-time terms version and the dev-only backend URL, and the standalone production server starts with no env vars set (D12); and a review confirms guards are UX only. Fix the owning code where a check fails.

**Blocked by:** 02

**Covers:** N2.3, N2.4, N2.6, N6.4

**Status:** `🟡` in progress (branch `phase/frontend-01-shell-auth-and-routing-t09`)

- [x] N2.4's criterion holds: the CSP header on public and portal pages has `frame-src` limited to the backend's 8 embed hosts, `object-src 'none'`, `base-uri 'self'`, `form-action 'self'`, `frame-ancestors 'none'`, and no `script-src`.
- [x] N2.4: the experience-viewer flow's iframe `sandbox` and external-link `rel="noopener noreferrer"` assertions pass.
- [x] N2.6's criterion holds: public and per-role pages load no scripts, fonts or styles from third-party origins.
- [x] N6.4's criterion holds: the only env reads are `NEXT_PUBLIC_TERMS_VERSION` (inlined at build) and `BACKEND_URL` (dev rewrite only), and the standalone server starts with no env vars set.
- [x] N2.3's criterion holds by review: no page hides data it received, and no portal requests endpoints outside its role.

Gaps: N2.3 has no automated check; the phase doc makes it a review, so the reviewer's note is its evidence. The embed assertion runs in the experience viewer, which phase 02 owns (phase doc, Further Notes); if that flow is broken for phase-02 reasons, record it rather than building viewer work here.

Evidence:

- N2.4 CSP: `e2e/security-headers.spec.ts` (new) checks the five directives, no `script-src`, and a `frame-src` equal to the 8 hosts parsed from the backend's `career.embed-hosts` in `application.properties`, on public pages and on student, counselor and admin pages. `e2e/skeleton.spec.ts` still passes. The embed hosts list in `next.config.ts` matches the backend.
- N2.4 embed: `e2e/experience-viewer.spec.ts` (iframe `sandbox`, `rel="noopener noreferrer"`) passes, 6 of 6. The viewer flow is not broken.
- N2.6: `e2e/third-party.spec.ts` passes for public, student, counselor and admin pages.
- N6.4: `src/lib/config-env.test.ts` (new) asserts the only `process.env` reads in `src/` and `next.config.ts` are `NEXT_PUBLIC_TERMS_VERSION` and `BACKEND_URL`. After `pnpm build`, `env -i PATH=... PORT=5219 node .next/standalone/server.js` started, served `/signin` with the CSP header, and served `/terms` with the build's terms version.
- N2.3 review: I read every `/api/...` path used under `src/` (grep for `"/api/`). `src/app/student/**` imports no `lib/admin` or `lib/counselor` code. Counselor pages use only `src/lib/counselor/portal.ts` (`/api/counselor/*`) and admin pages only `src/lib/admin/*` and `admin-theme.ts` (`/api/admin/*`). The shared modules (`session`, `settings`, `theme`) call `/api/me` and `/api/settings/theme`, which every role may call. Hiding in the UI is limited to responsive layout classes (`hidden xl:flex` in `src/components/portal/portal-shell.tsx`); I found no code that fetches data and then hides it by role. I did not test whether the backend rejects cross-role requests, because that belongs to the backend.
