import { NavLink, Outlet } from 'react-router-dom'

export function AppLayout() {
  return (
    <div className="min-h-screen bg-[#f3f7f4] text-[#18322d]">
      <header className="mx-auto flex max-w-6xl items-center justify-between px-5 py-6 sm:px-8">
        <NavLink className="text-2xl font-extrabold tracking-tight text-emerald-800" to="/" end>
          SkillSathi
        </NavLink>
        <nav aria-label="Main navigation" className="flex gap-5 text-sm font-semibold text-slate-600 sm:gap-7">
          <NavLink className={({ isActive }) => isActive ? 'text-emerald-800' : 'transition hover:text-emerald-800'} to="/" end>
            Home
          </NavLink>
          <NavLink className={({ isActive }) => isActive ? 'text-emerald-800' : 'transition hover:text-emerald-800'} to="/dashboard">
            Dashboard
          </NavLink>
        </nav>
      </header>
      <main className="mx-auto grid min-h-[calc(100vh-88px)] max-w-6xl place-items-center px-4 pb-24 pt-10 sm:px-6">
        <Outlet />
      </main>
    </div>
  )
}
