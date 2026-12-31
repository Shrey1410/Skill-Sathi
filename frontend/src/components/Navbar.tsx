/**
 * Navabar Component
 */
import { useState } from "react";
import { Link } from "react-router-dom";
import { MenuIcon, SkillSathiMark } from "./icons";
import { logoutUser } from "../store/authSlice";
import { useAppDispatch, useAppSelector } from "../store/hooks";

const links : Array<{label: string, href: string}> = [
  { label: "Platform", href: "#platform" },
  { label: "AI interviews", href: "#interviews" },
  { label: "Sathi Credits", href: "#platform" },
];

const ProfileAvatarLink = ({
  firstName,
  lastName,
  profileAvatar,
  className,
}: {
  firstName: string;
  lastName: string;
  profileAvatar: string | null;
  className: string;
}) => (
  <Link
    to="/profile"
    aria-label="View your profile"
    title="View your profile"
    className={`grid shrink-0 place-items-center overflow-hidden rounded-full bg-[#f0efe9] font-semibold text-[#20231e] transition hover:ring-2 hover:ring-[#20231e]/30 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black ${className}`}
  >
    {profileAvatar ? (
      <img
        src={profileAvatar}
        alt=""
        className="size-full object-cover"
      />
    ) : (
      `${firstName.charAt(0)}${lastName.charAt(0)}`.toUpperCase()
    )}
  </Link>
);

const Navbar = () => {
  const [menuOpen, setMenuOpen] = useState(false);
  const dispatch = useAppDispatch();
  const auth = useAppSelector((state) => state.auth);
  const isAuthenticated = auth.status === "authenticated";

  const handleLogout = () => {
    void dispatch(logoutUser());
    setMenuOpen(false);
  };

  return (
    <header className="relative z-20 border-b border-black/10 bg-white">
      <nav
        aria-label="Main navigation"
        className="mx-auto flex min-h-19 max-w-7xl items-center justify-between px-5 sm:px-8 lg:px-12"
      >
        <Link
          to="/"
          aria-label="SkillSathi home"
          className="flex items-center gap-2.5 text-lg font-bold tracking-tight"
        >
          <span
            className="grid size-9 place-items-center rounded-xl bg-[#20231e] text-white"
            aria-hidden="true"
          >
            <SkillSathiMark />
          </span>
          SkillSathi
        </Link>

        <div className="hidden items-center gap-9 md:flex">
          {links.map((link) => (
            <a
              key={link.href}
              href={link.href}
              className="text-sm font-medium text-black/65 transition hover:text-black focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-black"
            >
              {link.label}
            </a>
          ))}
        </div>

        <div className="hidden items-center gap-5 md:flex">
          {isAuthenticated ? (
            <>
              {auth.user && (
                <ProfileAvatarLink
                  firstName={auth.user.firstName}
                  lastName={auth.user.lastName}
                  profileAvatar={auth.user.profileAvatar}
                  className="size-11 text-sm"
                />
              )}
              <button
                type="button"
                onClick={handleLogout}
                className="rounded-md px-2 py-2 text-sm font-semibold transition hover:underline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black"
              >
                Log out
              </button>
            </>
          ) : auth.status === "loading" || auth.status === "loggingOut" ? (
            <span className="text-sm text-black/50">
              {auth.status === "loggingOut"
                ? "Logging out…"
                : "Checking session…"}
            </span>
          ) : (
            <>
              <Link
                to="/login"
                className="rounded-md px-2 py-2 text-sm font-semibold transition hover:underline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black"
              >
                Log in
              </Link>
              <Link
                to="/register"
                className="rounded-full bg-[#20231e] px-5 py-3 text-sm font-semibold text-white transition hover:bg-[#383c32] focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black"
              >
                Get started
              </Link>
            </>
          )}
        </div>

        <button
          type="button"
          aria-label={
            menuOpen ? "Close navigation menu" : "Open navigation menu"
          }
          aria-expanded={menuOpen}
          aria-controls="mobile-navigation"
          onClick={() => setMenuOpen((open) => !open)}
          className="grid size-11 place-items-center rounded-full border border-black/15 md:hidden focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black"
        >
          <MenuIcon open={menuOpen} />
        </button>
      </nav>

      {auth.error && (
        <p role="alert" className="px-5 pb-3 text-right text-sm text-red-600">
          {auth.error}
        </p>
      )}

      {menuOpen && (
        <div
          id="mobile-navigation"
          className="border-t border-black/10 bg-white px-5 pb-5 pt-2 md:hidden"
        >
          <div className="mx-auto flex max-w-7xl flex-col">
            {links.map((link) => (
              <a
                key={link.href}
                href={link.href}
                onClick={() => setMenuOpen(false)}
                className="rounded-lg px-3 py-3 text-sm font-medium hover:bg-black/5 focus-visible:outline-2 focus-visible:outline-black"
              >
                {link.label}
              </a>
            ))}
            <div className="mt-2 flex gap-3 border-t border-black/10 pt-4">
              {isAuthenticated ? (
                <>
                  {auth.user && (
                    <ProfileAvatarLink
                      firstName={auth.user.firstName}
                      lastName={auth.user.lastName}
                      profileAvatar={auth.user.profileAvatar}
                      className="size-12"
                    />
                  )}
                  <button
                    type="button"
                    onClick={handleLogout}
                    className="flex-1 rounded-full bg-[#20231e] px-4 py-3 text-center text-sm font-semibold text-white"
                  >
                    Log out
                  </button>
                </>
              ) : auth.status === "loading" || auth.status === "loggingOut" ? (
                <span className="flex-1 py-3 text-center text-sm text-black/50">
                  {auth.status === "loggingOut"
                    ? "Logging out…"
                    : "Checking session…"}
                </span>
              ) : (
                <>
                  <Link
                    to="/login"
                    onClick={() => setMenuOpen(false)}
                    className="flex-1 rounded-full border border-black px-4 py-3 text-center text-sm font-semibold"
                  >
                    Log in
                  </Link>
                  <Link
                    to="/register"
                    onClick={() => setMenuOpen(false)}
                    className="flex-1 rounded-full bg-[#20231e] px-4 py-3 text-center text-sm font-semibold text-white"
                  >
                    Get started
                  </Link>
                </>
              )}
            </div>
          </div>
        </div>
      )}
    </header>
  );
};

export default Navbar;


