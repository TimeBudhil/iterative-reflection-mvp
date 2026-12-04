# 09: Security headers, origins and config

**What to build:** Verify the security and config bars: the CSP header on every page holds the five required directives with a `frame-src` matching the backend's embed hosts and no `script-src` (D16); the existing embed assertion (iframe `sandbox`, `rel="noopener noreferrer"`) passes; public and per-role pages load no third-party scripts, fonts or styles; the only env reads are the build-time terms version and the dev-only backend URL, and the standalone production server starts with no env vars set (D12); and a review confirms guards are UX only. Fix the owning code where a check fails.

**Blocked by:** 02

**Covers:** N2.3, N2.4, N2.6, N6.4

**Status:** `🟡` in progress (branch `phase/frontend-01-shell-auth-and-routing-t09`)

- [ ] N2.4's criterion holds: the CSP header on public and portal pages has `frame-src` limited to the backend's 8 embed hosts, `object-src 'none'`, `base-uri 'self'`, `form-action 'self'`, `frame-ancestors 'none'`, and no `script-src`.
- [ ] N2.4: the experience-viewer flow's iframe `sandbox` and external-link `rel="noopener noreferrer"` assertions pass.
- [ ] N2.6's criterion holds: public and per-role pages load no scripts, fonts or styles from third-party origins.
- [ ] N6.4's criterion holds: the only env reads are `NEXT_PUBLIC_TERMS_VERSION` (inlined at build) and `BACKEND_URL` (dev rewrite only), and the standalone server starts with no env vars set.
- [ ] N2.3's criterion holds by review: no page hides data it received, and no portal requests endpoints outside its role.

Gaps: N2.3 has no automated check; the phase doc makes it a review, so the reviewer's note is its evidence. The embed assertion runs in the experience viewer, which phase 02 owns (phase doc, Further Notes); if that flow is broken for phase-02 reasons, record it rather than building viewer work here.
