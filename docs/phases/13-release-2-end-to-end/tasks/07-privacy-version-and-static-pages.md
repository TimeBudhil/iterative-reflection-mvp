# 07: Privacy version, static pages and footer

**What to build:** Signup records the accepted privacy-policy version next to the terms version and rejects a signup without it (D95). The signup form has one checkbox for Terms and Privacy and sends the version from build-time config (D50). A static, versioned `/privacy` page (draft placeholder until O4) and a `/contact` page with a `mailto:` link are added, and every portal and public page gets footer links to Terms, Privacy and Contact.

**Blocked by:** None (can start immediately)

**Covers:** R25.14, R22.1, R22.2, R22.3, R22.4

**Status:** `🟡` in progress (branch `phase/13-release-2-end-to-end-t07`)

- [ ] HTTP test: a signup without `acceptedPrivacyVersion` returns 400; with it, the version and a UTC timestamp are stored next to the terms version; an existing user still signs in (R25.14)
- [ ] The generated API schema is regenerated and committed
- [ ] R22.3's criterion holds by hand: one checkbox reading "I agree to the Terms and Privacy Policy" with both links, and the payload carries the privacy version
- [ ] R22.1 and R22.2's criteria hold by hand: `/privacy` shows its version and the draft marking; `/contact` shows the email as a `mailto:` link and no form
- [ ] R22.4's criterion holds by hand: the footer links appear on sign-in, terms, privacy, contact and every portal
- [ ] Backend tests, Vitest, typecheck and lint pass
