/**
 * Store for All SVGs in Frontend
 * Reviewed by : Shrey Chamoli
 */
import type { FC } from "react";
import { InterviewIconType } from "../constants/constants";

export const SkillSathiMark: FC = () => (
  <svg
    viewBox="0 0 24 24"
    fill="none"
    className="size-5"
    stroke="currentColor"
    strokeWidth="1.8"
    aria-hidden="true"
  >
    <path d="M12 3v18M3 12h18M5.64 5.64l12.72 12.72m0-12.72L5.64 18.36" />
  </svg>
);

export const MenuIcon: FC<{ open: boolean }> = ({ open }) => (
  <svg
    viewBox="0 0 24 24"
    fill="none"
    stroke="currentColor"
    strokeWidth="1.8"
    strokeLinecap="round"
    className="size-5"
    aria-hidden="true"
  >
    {open ? (
      <path d="m6 6 12 12M18 6 6 18" />
    ) : (
      <path d="M4 7h16M4 12h16M4 17h16" />
    )}
  </svg>
);

export const GoogleIcon: FC = () => (
  <svg viewBox="0 0 48 48" aria-hidden="true" className="size-4.5">
    <path
      fill="#4285F4"
      d="M43.6 24.5c0-1.4-.1-2.8-.4-4.1H24v7.8h11a9.4 9.4 0 0 1-4.1 6.2v5.1h6.6c3.9-3.6 6.1-8.8 6.1-15Z"
    />
    <path
      fill="#34A853"
      d="M24 44c5.5 0 10.1-1.8 13.5-4.9l-6.6-5.1c-1.8 1.2-4.1 2-6.9 2-5.3 0-9.8-3.6-11.4-8.4H5.8v5.3A20 20 0 0 0 24 44Z"
    />
    <path
      fill="#FBBC05"
      d="M12.6 27.6a12 12 0 0 1 0-7.2v-5.3H5.8a20 20 0 0 0 0 17.8l6.8-5.3Z"
    />
    <path
      fill="#EA4335"
      d="M24 12c3 0 5.7 1 7.8 3.1l5.8-5.8A19.4 19.4 0 0 0 24 4 20 20 0 0 0 5.8 15.1l6.8 5.3C14.2 15.6 18.7 12 24 12Z"
    />
  </svg>
);

export const InterviewIcon: FC<{ kind: InterviewIconType }> = ({ kind }) => (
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
    {kind === InterviewIconType.TECHNICAL && (
      <>
        <rect x="3.5" y="4" width="17" height="13" rx="2" />
        <path d="M8 21h8m-4-4v4m-3-11 2-2-2-2m6 0-2 2 2 2" />
      </>
    )}
    {kind === InterviewIconType.BEHAVIOURAL && (
      <>
        <path d="M4 5.5A2.5 2.5 0 0 1 6.5 3h9A2.5 2.5 0 0 1 18 5.5v5a2.5 2.5 0 0 1-2.5 2.5H10l-4 3v-3.2a2.5 2.5 0 0 1-2-2.3v-5Z" />
        <path d="M9 17h5.5a2.5 2.5 0 0 0 2.5-2.5V14m-8-5h.01M12 9h.01M15 9h.01" />
      </>
    )}
    {kind === InterviewIconType.MANAGEMENT && (
      <>
        <rect x="9" y="3" width="6" height="5" rx="1.5" />
        <rect x="3" y="16" width="6" height="5" rx="1.5" />
        <rect x="15" y="16" width="6" height="5" rx="1.5" />
        <path d="M12 8v4m-6 4v-2h12v2m-6-4H6v4m6-4h6v4" />
      </>
    )}
  </svg>
);

export const FlowArrowsIcon: FC = () => (
  <svg
    viewBox="0 0 100 100"
    fill="none"
    className="size-[48%]"
    aria-hidden="true"
  >
    <path
      d="M19 39h51l-11-11m11 11L59 50M81 61H30l11 11m-11-11 11-11"
      stroke="currentColor"
      strokeWidth="5"
      strokeLinecap="round"
      strokeLinejoin="round"
    />
  </svg>
);

export const ArrowUpRightIcon: FC = () => (
  <svg
    viewBox="0 0 20 20"
    fill="none"
    className="size-4"
    stroke="currentColor"
    strokeWidth="1.5"
    strokeLinecap="round"
    strokeLinejoin="round"
    aria-hidden="true"
  >
    <path d="M5 15 15 5M6 5h9v9" />
  </svg>
);
