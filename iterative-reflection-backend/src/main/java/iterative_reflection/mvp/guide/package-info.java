/**
 * Guide: read-only career-prep guides (LinkedIn basics, talking to a professional, informational interviews) with
 * ordered pages of typed content blocks, seeded only by Flyway migrations (R39.1, D106). Exposes {@code GET /api/guides}
 * and {@code GET /api/guides/{slug}} to students, not gated by the Explore unlock (R39.2). Block rules come from
 * career's public {@link iterative_reflection.mvp.career.ContentBlockRules}; the module's own after-migrate check adds
 * the slug, title, summary and page rules. Depends on career only.
 */
package iterative_reflection.mvp.guide;
