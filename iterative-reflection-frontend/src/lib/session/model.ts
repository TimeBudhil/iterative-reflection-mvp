/** Pure session rules: role -> home, role prefix guard, sidebar items. No React, no fetching. */

export type Role = "STUDENT" | "COUNSELOR" | "ADMIN";

const PREFIX: Record<Role, string> = { STUDENT: "/student", COUNSELOR: "/counselor", ADMIN: "/admin" };
const HOME: Record<Role, string> = {
  STUDENT: "/student/explore",
  COUNSELOR: "/counselor/students",
  ADMIN: "/admin/metrics",
};

export const roleHome = (role: Role): string => HOME[role];
/** The student's home (R14.1, D47): Explore, or the feed once the explore deck is exhausted. */
export const studentHomePath = (exhausted: boolean): string => (exhausted ? "/student/feed" : "/student/explore");
export const rolePrefix = (role: Role): string => PREFIX[role];

export type GuardDecision = { allow: true } | { allow: false; redirectTo: string };

export const CHANGE_PASSWORD_PATH = "/change-password";

/** Where a freshly known user lands: the forced password change, else their role home. */
export const landingFor = (me: { role: Role; mustChangePassword: boolean }): string =>
  me.mustChangePassword ? CHANGE_PASSWORD_PATH : HOME[me.role];

/** Is `pathname` the `prefix` itself or somewhere beneath it? (`/admin` and `/admin/x` yes, `/administrator` no.) */
export const underPrefix = (pathname: string, prefix: string): boolean =>
  pathname === prefix || pathname.startsWith(`${prefix}/`);

/** Pages that need a session: the role prefixes and the forced password change. Everything else (404, /terms) is open. */
export const isProtectedPath = (pathname: string): boolean =>
  pathname === CHANGE_PASSWORD_PATH ||
  Object.values(PREFIX).some((prefix) => underPrefix(pathname, prefix));

/**
 * Whether the user may view `pathname`; otherwise where to send them. While `mustChangePassword`, only
 * `/change-password` is allowed (sign-out is an action, not a route). Otherwise `role` must own the route prefix.
 */
export function guardDecision(role: Role, pathname: string, mustChangePassword = false): GuardDecision {
  if (mustChangePassword) {
    return pathname === CHANGE_PASSWORD_PATH ? { allow: true } : { allow: false, redirectTo: CHANGE_PASSWORD_PATH };
  }
  return underPrefix(pathname, PREFIX[role]) ? { allow: true } : { allow: false, redirectTo: HOME[role] };
}

/**
 * Where to go after sign-in. `next` is kept only if it's a plain same-site path under the role's own prefix;
 * anything else (other roles, absolute/protocol-relative URLs, backslashes, `..`, `//`) returns the role home.
 */
export function safeReturnPath(role: Role, next: string | null | undefined): string {
  if (!next || !next.startsWith("/") || next.includes("\\")) return HOME[role];
  const path = next.split(/[?#]/)[0];
  const segments = path.split("/");
  if (path.includes("//") || segments.includes("..") || segments.includes(".")) return HOME[role];
  return underPrefix(path, PREFIX[role]) ? next : HOME[role];
}

/** Post-sign-in destination: a forced password change always wins over `next`; otherwise a safe `next`, else home. */
export function postSignInPath(me: { role: Role; mustChangePassword: boolean }, next: string | null | undefined): string {
  return me.mustChangePassword ? CHANGE_PASSWORD_PATH : safeReturnPath(me.role, next);
}

/** The sign-in URL for a 401 at `currentPath` (path + query): carries `next` and the expiry notice flag. */
export function signInHref(currentPath: string): string {
  if (currentPath === "/" || currentPath === "") return "/signin";
  return `/signin?next=${encodeURIComponent(currentPath)}&expired=1`;
}

/** After an unexpected 403 and an /api/me refetch: did who the user is change (so the guards should redirect)? */
export function identityChanged(
  before: { role: Role; mustChangePassword: boolean } | undefined,
  after: { role: Role; mustChangePassword: boolean },
): boolean {
  return !before || before.role !== after.role || before.mustChangePassword !== after.mustChangePassword;
}

export type NavItem = { label: string; href: string };

const NAV: Record<Role, NavItem[]> = {
  STUDENT: [
    { label: "Explore", href: "/student/explore" },
    { label: "Feed", href: "/student/feed" },
    { label: "My Journey", href: "/student/journey" },
    { label: "Guides", href: "/student/guides" },
    { label: "Settings", href: "/student/settings" },
  ],
  COUNSELOR: [
    { label: "Students", href: "/counselor/students" },
    { label: "Settings", href: "/counselor/settings" },
  ],
  ADMIN: [
    { label: "Metrics", href: "/admin/metrics" },
    { label: "Counselors", href: "/admin/counselors" },
    { label: "Students", href: "/admin/students" },
    { label: "Audit log", href: "/admin/audit" },
    { label: "Settings", href: "/admin/settings" },
  ],
};

export const navFor = (role: Role): NavItem[] => NAV[role];
export const settingsHref = (role: Role): string => `${PREFIX[role]}/settings`;
