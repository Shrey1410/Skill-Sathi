import { Link } from 'react-router-dom'

export function HomePage() {
  return (
    <section className="w-full max-w-3xl rounded-3xl border border-emerald-950/10 bg-white p-8 shadow-[0_24px_80px_rgba(31,75,58,0.08)] sm:p-12 md:p-16">
      <p className="mb-4 text-xs font-bold uppercase tracking-[0.14em] text-emerald-700">Learn together</p>
      <h1 className="max-w-2xl text-4xl font-extrabold leading-tight tracking-tight text-[#18322d] sm:text-6xl">
        Build skills by sharing what you know.
      </h1>
      <p className="mb-8 mt-5 max-w-xl text-lg leading-relaxed text-slate-600">
        SkillSathi connects learners with people who can help them grow.
      </p>
      <Link className="inline-flex min-h-12 items-center rounded-full bg-emerald-800 px-5 font-bold text-white transition hover:-translate-y-0.5 hover:bg-emerald-900" to="/dashboard">
        Open dashboard
      </Link>
    </section>
  )
}
