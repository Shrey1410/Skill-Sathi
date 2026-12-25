/**
 * Home Page
 */
import type { FC } from "react";
import Navbar from "../components/Navbar";
import { Link } from "react-router-dom";

/**
 * Platform Feature List - Section 2
 */
const platformAreas : Array<{title: string, label: string, description: string}> = [
  {
    title: "Connect",
    label: "Professional discovery",
    description: "Discover and connect with professionals through focused conversations.",
  },
  {
    title: "Guidance",
    label: "Human conversation, with optional AI",
    description: "Discuss professional questions with people and bring in AI assistance when useful.",
  },
  {
    title: "Skill Assessments",
    label: "Assess your skills",
    description: "Assess your skills and earn credits through eligible successful assessments.",
  },
  {
    title: "AI Interviews",
    label: "Dedicated AI practice",
    description: "Practice technical, behavioural, and management interviews with AI-driven questions and feedback.",
  },
];

/**
 * Enum Representing Interview Modes
 */
enum InterviewModeIconType{ TECHNICAL, BEHAVIOURAL, MANAGEMENT}

/**
 * Platform Interview Mode List - Section 3
 */
const interviewModes : Array<{title: string, description: string, icon: InterviewModeIconType}> = [
  {
    title: "Technical",
    description: "Explore technical knowledge, software engineering, coding concepts, system design, and related professional skills.",
    icon: InterviewModeIconType.TECHNICAL,
  },
  {
    title: "Behavioural",
    description: "Practice questions about communication, teamwork, ownership, adaptability, and professional situations.",
    icon: InterviewModeIconType.BEHAVIOURAL,
  },
  {
    title: "Management",
    description: "Prepare for leadership, decision-making, stakeholder management, and project scenarios.",
    icon: InterviewModeIconType.MANAGEMENT,
  },
];


/**
 * Icons corresponding to the Interview Modes
 * @param type of Interview Mode
 * @returns 
 */
const InterviewModeIcon = ({ type }: { type: InterviewModeIconType }) => { return (
  <svg
    viewBox="0 0 24 24"
    fill="none"
    stroke="currentColor"
    strokeWidth="1.6"
    strokeLinecap="round"
    strokeLinejoin="round"
    className="size-5"
    aria-hidden="true"
  >
    {type === InterviewModeIconType.TECHNICAL && (
      <>
        <rect x="3.5" y="4" width="17" height="13" rx="2" />
        <path d="M8 21h8m-4-4v4m-3-11 2-2-2-2m6 0-2 2 2 2" />
      </>
    )}
    {type === InterviewModeIconType.BEHAVIOURAL && (
      <>
        <path d="M4 5.5A2.5 2.5 0 0 1 6.5 3h9A2.5 2.5 0 0 1 18 5.5v5a2.5 2.5 0 0 1-2.5 2.5H10l-4 3v-3.2a2.5 2.5 0 0 1-2-2.3v-5Z" />
        <path d="M9 17h5.5a2.5 2.5 0 0 0 2.5-2.5V14m-8-5h.01M12 9h.01M15 9h.01" />
      </>
    )}
    {type === InterviewModeIconType.MANAGEMENT && (
      <>
        <rect x="9" y="3" width="6" height="5" rx="1.5" />
        <rect x="3" y="16" width="6" height="5" rx="1.5" />
        <rect x="15" y="16" width="6" height="5" rx="1.5" />
        <path d="M12 8v4m-6 4v-2h12v2m-6-4H6v4m6-4h6v4" />
      </>
    )}
  </svg>
) }

/**
 * Main Home Page component
 * @returns 
 */
const HomePage : FC = () => {
  return (
    <div className="min-h-screen bg-[#fbfaf7] text-[#20231e]">

      {/* Navbar Section */}
      <Navbar />

      {/* Main Page Content */}
      <main>
        <section className="relative isolate overflow-hidden" id="home">
          <div
            aria-hidden="true"
            className="pointer-events-none absolute -right-40 top-10 -z-10 size-125 rounded-full border border-black/6 sm:-right-32 sm:size-155"
          />
          <div
            aria-hidden="true"
            className="pointer-events-none absolute -right-24 top-28 -z-10 size-125 rounded-full border border-black/6 sm:-right-8 sm:size-115"
          />
          <div className="mx-auto grid max-w-7xl items-center gap-10 px-5 pb-20 pt-16 sm:px-8 sm:pb-24 sm:pt-20 lg:grid-cols-[1.05fr_0.95fr] lg:gap-16 lg:px-12 lg:pb-28 lg:pt-24">
            <div className="max-w-xl lg:py-4">
              <h1 className="max-w-[11ch] text-[clamp(2.75rem,5.5vw,4.75rem)] font-semibold leading-[0.98] tracking-[-0.065em]">
                Grow with people. <span className="text-[#92958b]">Get ready for what&apos;s next.</span>
              </h1>
              <p className="mt-6 max-w-md text-base leading-7 text-[#686b63] sm:text-lg sm:leading-8">
                Validate your skills, exchange professional guidance, and
                prepare for interviews with AI.
              </p>
              <div className="mt-8 flex flex-col gap-3 min-[420px]:flex-row">
                <a
                  href="#platform"
                  className="inline-flex min-h-12 items-center justify-center gap-3 rounded-full bg-[#20231e] px-6 py-3 text-sm font-semibold text-white shadow-lg shadow-black/10 transition hover:-translate-y-0.5 hover:bg-[#383c32] focus-visible:outline-2 focus-visible:outline-offset-3 focus-visible:outline-black"
                >
                  Explore SkillSathi
                </a>
                <Link
                  to="/register"
                  className="inline-flex min-h-12 items-center justify-center gap-3 rounded-full border border-[#20231e]/20 bg-white/70 px-6 py-3 text-sm font-semibold transition hover:-translate-y-0.5 hover:bg-white focus-visible:outline-2 focus-visible:outline-offset-3 focus-visible:outline-black"
                >
                  Create an account
                </Link>
              </div>
              <div className="mt-10 max-w-md border-t border-[#20231e]/10 pt-5">
                <p className="text-xs font-semibold uppercase tracking-[0.16em] text-[#85887f]">
                  Human connection and AI practice
                </p>
                <p className="mt-2 max-w-md text-sm leading-6 text-[#686b63]">
                  Connect and Guidance are people-to-people experiences. The AI
                  Interview Platform is a separate practice experience.
                </p>
              </div>
            </div>

            <div className="relative mx-auto w-full max-w-125 lg:ml-auto">
              <div className="relative aspect-[1.08/1] overflow-hidden rounded-4xl border border-[#20231e]/[0.06] bg-[#f0efe9] shadow-[0_30px_90px_rgba(48,50,40,0.12)] sm:rounded-[2.5rem]">
                <div
                  aria-hidden="true"
                  className="absolute inset-0 opacity-50"
                  style={{
                    backgroundImage:
                      "radial-gradient(#66695e 0.7px, transparent 0.7px)",
                    backgroundSize: "15px 15px",
                  }}
                />
                <div
                  aria-hidden="true"
                  className="absolute left-1/2 top-1/2 h-[68%] w-[68%] -translate-x-1/2 -translate-y-1/2 rounded-full border border-black/10"
                />
                <div
                  aria-hidden="true"
                  className="absolute left-1/2 top-1/2 h-[47%] w-[47%] -translate-x-1/2 -translate-y-1/2 rounded-full border border-black/10"
                />
                <div
                  aria-hidden="true"
                  className="absolute left-1/2 top-1/2 grid size-[34%] -translate-x-1/2 -translate-y-1/2 place-items-center rounded-full bg-[#20231e] text-white shadow-2xl shadow-black/20"
                >
                  <svg viewBox="0 0 100 100" fill="none" className="size-[48%]">
                    <path
                      d="M19 39h51l-11-11m11 11L59 50M81 61H30l11 11m-11-11 11-11"
                      stroke="currentColor"
                      strokeWidth="5"
                      strokeLinecap="round"
                      strokeLinejoin="round"
                    />
                  </svg>
                </div>
                <div className="absolute left-[6%] top-[25%] flex items-center gap-3 rounded-2xl border border-black/10 bg-white p-3.5 shadow-[0_12px_40px_rgba(0,0,0,0.08)] sm:left-[8%] sm:p-4">
                  <span className="grid size-10 place-items-center rounded-xl bg-black text-xs font-bold text-white">
                    01
                  </span>
                  <span>
                    <span className="block text-[10px] uppercase tracking-widest text-black/50">
                      Discover
                    </span>
                    <span className="mt-0.5 block text-sm font-semibold">
                      Connect
                    </span>
                  </span>
                </div>
                <div className="absolute bottom-[31%] right-[5%] flex items-center gap-3 rounded-2xl border border-black/10 bg-white p-3.5 shadow-[0_12px_40px_rgba(0,0,0,0.08)] sm:right-[8%] sm:p-4">
                  <span className="grid size-10 place-items-center rounded-xl border border-black/10 text-xs font-bold">
                    02
                  </span>
                  <span>
                    <span className="block text-[10px] uppercase tracking-widest text-black/50">
                      Discuss
                    </span>
                    <span className="mt-0.5 block text-sm font-semibold">
                      Guidance
                    </span>
                  </span>
                </div>
                <div className="absolute bottom-[10%] left-[12%] rounded-full bg-black px-3 py-2 text-[10px] font-medium text-white sm:text-xs">
                  Professional connection + AI practice
                </div>
                <div className="absolute right-[9%] top-[9%] rounded-full border border-black/15 bg-white/80 px-3 py-2 text-[10px] font-semibold uppercase tracking-[0.15em] sm:text-xs">
                  SkillSathi
                </div>
              </div>
              <p className="mt-3 text-center text-xs text-black/45">
                Discover, discuss, assess, and practice.
              </p>
            </div>
          </div>
        </section>

        {/* 
        Section 2: Platform Core Features Description
        */}

        <section
          id="platform"
          className="scroll-mt-10 border-y border-[#20231e]/10 bg-[#f1f0eb]"
        >
          <div className="mx-auto max-w-7xl px-5 py-16 sm:px-8 sm:py-20 lg:px-12">
            <div className="mb-12 flex flex-col gap-5 sm:mb-14 sm:flex-row sm:items-end sm:justify-between">
              <div>
                <p className="text-xs font-semibold uppercase tracking-[0.18em] text-[#85887f]">One platform, more possibility</p>
                <h2 className="mt-4 max-w-xl text-3xl font-semibold tracking-[-0.055em] sm:text-4xl">
                  Find your next step forward.
                </h2>
              </div>
            </div>
            <div className="grid gap-px overflow-hidden rounded-3xl border border-black/10 bg-black/10 sm:grid-cols-2">
              {platformAreas.map((area, index) => (
                <article
                  key={index}
                  className="group bg-[#fbfaf7] p-6 transition-colors hover:bg-white sm:p-8 lg:p-9"
                >
                  <div className="flex items-center justify-between">
                    <p className="text-[11px] font-semibold tracking-[0.13em] text-[#85887f]">
                      0{index + 1} <span className="mx-1.5 text-[#c7c8c0]">/</span> {area.label}
                    </p>
                    <span className="grid size-9 place-items-center rounded-full border border-[#20231e]/10 bg-white transition-transform group-hover:translate-x-1" aria-hidden="true">
                      <svg viewBox="0 0 20 20" fill="none" className="size-4" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
                        <path d="M5 15 15 5M6 5h9v9" />
                      </svg>
                    </span>
                  </div>
                  <h3 className="mt-7 text-xl font-semibold tracking-tight">
                    {area.title}
                  </h3>
                  <p className="mt-3 max-w-sm text-sm leading-6 text-black/60">
                    {area.description}
                  </p>
                </article>
              ))}
            </div>
          </div>
        </section>

        {/* 
        Section 3: About Interview Mode Feature
        */}

        <section id="interviews" className="scroll-mt-10">
          <div className="mx-auto max-w-7xl px-5 py-16 sm:px-8 sm:py-20 lg:px-12">
            <div className="max-w-2xl">
              <h2 className="mt-4 text-3xl font-semibold tracking-[-0.055em] sm:text-4xl">
                Practice across three interview modes.
              </h2>
              <p className="mt-4 text-sm leading-6 text-black/60">
                Use Sathi Credits to access AI interview practice with questions
                and feedback. Credit costs depend on configured options.
              </p>
            </div>
            <div className="mt-10 grid gap-3 md:grid-cols-3">
              {interviewModes.map((mode) => (
                <article
                  key={mode.title}
                  className="group rounded-2xl border border-[#20231e]/10 bg-white p-5 transition duration-200 hover:-translate-y-1 hover:border-[#20231e]/20 hover:shadow-[0_18px_45px_rgba(48,50,40,0.08)] sm:p-6"
                >
                  <span
                    className="grid size-11 place-items-center rounded-xl bg-[#20231e] text-white transition-transform group-hover:rotate-[-5deg]"
                  >
                    <InterviewModeIcon type={mode.icon} />
                  </span>
                  <h3 className="mt-7 text-lg font-semibold">{mode.title}</h3>
                  <p className="mt-2 text-sm leading-6 text-black/60">
                    {mode.description}
                  </p>
                </article>
              ))}
            </div>
          </div>
        </section>

      </main>

      {/* Footer Section */}
      <footer className="border-t border-black/10">
        <div className="mx-auto flex max-w-7xl flex-col gap-4 px-5 py-6 text-xs text-black/50 sm:flex-row sm:items-center sm:justify-between sm:px-8 lg:px-12">
          <Link to="/" className="font-semibold tracking-tight text-black">
            SkillSathi
          </Link>
          <p>
            Connect with professionals. Validate your skills. Prepare for
            interviews.
          </p>
          <p>{new Date().getFullYear()} SkillSathi</p>
        </div>
      </footer>
    </div>
  );
};

export default HomePage;


