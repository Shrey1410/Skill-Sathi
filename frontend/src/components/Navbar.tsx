import { useState } from "react";
import { Link } from "react-router-dom";

const links : Array<{label: string, href: string}> = [
  { label: "Platform", href: "#platform" },
  { label: "AI interviews", href: "#interviews" },
  { label: "Sathi Credits", href: "#platform" },
];

const Navbar = () => {
  const [menuOpen, setMenuOpen] = useState(false);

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
            <svg
              viewBox="0 0 24 24"
              fill="none"
              className="size-5"
              stroke="currentColor"
              strokeWidth="1.8"
            >
              <path d="M12 3v18M3 12h18M5.64 5.64l12.72 12.72m0-12.72L5.64 18.36" />
            </svg>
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
          <svg
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            strokeWidth="1.8"
            strokeLinecap="round"
            className="size-5"
            aria-hidden="true"
          >
            {menuOpen ? (
              <path d="m6 6 12 12M18 6 6 18" />
            ) : (
              <path d="M4 7h16M4 12h16M4 17h16" />
            )}
          </svg>
        </button>
      </nav>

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
            </div>
          </div>
        </div>
      )}
    </header>
  );
};

export default Navbar;


