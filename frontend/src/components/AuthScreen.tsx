import { useState, type ReactNode, type SubmitEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { signInWithGoogle } from "../lib/firebase";
import { GoogleIcon } from "./icons";

type AuthMode = "login" | "register";
type Screen = "form" | "verify" | "forgot" | "reset";

const passwordPattern =
  "^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[@$!%*?&#])[A-Za-z\\d@$!%*?&#]{8,}$";
const usernamePattern = "^[a-zA-Z].{2,}$";

const TextField = ({
  id,
  label,
  type = "text",
  autoComplete,
  placeholder,
  required = true,
  minLength,
  pattern,
  title,
  hint,
  inputMode,
}: {
  id: string;
  label: string;
  type?: string;
  autoComplete?: string;
  placeholder?: string;
  required?: boolean;
  minLength?: number;
  pattern?: string;
  title?: string;
  hint?: string;
  inputMode?: "text" | "numeric" | "email";
}) => {
  return (
    <div className="space-y-2">
      <label htmlFor={id} className="block text-sm font-semibold">
        {label}
      </label>
      <input
        id={id}
        name={id}
        type={type}
        inputMode={inputMode}
        autoComplete={autoComplete}
        placeholder={placeholder}
        required={required}
        minLength={minLength}
        pattern={pattern}
        title={title}
        className="min-h-12 w-full rounded-xl border border-black/15 bg-white px-4 text-sm text-black outline-none placeholder:text-black/35 hover:border-black/30 focus:border-black focus:ring-2 focus:ring-black/10"
      />
      {hint && <p className="text-xs leading-5 text-black/50">{hint}</p>}
    </div>
  );
};

const PasswordField = ({
  id,
  label = "Password",
  autoComplete,
  hint,
}: {
  id: string;
  label?: string;
  autoComplete?: string;
  hint?: string;
}) => {
  const [visible, setVisible] = useState(false);
  return (
    <div className="space-y-2">
      <label htmlFor={id} className="block text-sm font-semibold">
        {label}
      </label>
      <div className="relative">
        <input
          id={id}
          name={id}
          type={visible ? "text" : "password"}
          autoComplete={autoComplete}
          required
          minLength={8}
          pattern={passwordPattern}
          title="Use at least 8 characters with uppercase and lowercase letters, a number, and one of @$!%*?&#."
          className="min-h-12 w-full rounded-xl border border-black/15 bg-white px-4 pr-16 text-sm text-black outline-none placeholder:text-black/35 hover:border-black/30 focus:border-black focus:ring-2 focus:ring-black/10"
        />
        <button
          type="button"
          onClick={() => setVisible((value) => !value)}
          className="absolute inset-y-0 right-3 rounded-md px-2 text-xs font-semibold text-black/60 hover:text-black focus-visible:outline-2 focus-visible:outline-black"
          aria-label={visible ? "Hide password" : "Show password"}
        >
          {visible ? "Hide" : "Show"}
        </button>
      </div>
      {hint && <p className="text-xs leading-5 text-black/50">{hint}</p>}
    </div>
  );
};

const GoogleButton = ({ onClick, busy }: { onClick: () => void; busy: boolean }) => {
  return (
    <button
      type="button"
      onClick={onClick}
      disabled={busy}
      aria-busy={busy}
      className="flex min-h-11 w-full items-center justify-center gap-3 rounded border border-[#747775] bg-white px-4 text-sm font-medium text-[#1f1f1f] transition hover:bg-[#f8f9fa] focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black"
    >
      <GoogleIcon />
      {busy ? "Connecting to Google…" : "Continue with Google"}
    </button>
  );
};

const Divider = () => (
  <div className="my-6 flex items-center gap-4 text-[11px] font-medium uppercase tracking-[0.12em] text-black/35">
    <span className="h-px flex-1 bg-black/10" />
    or continue with email
    <span className="h-px flex-1 bg-black/10" />
  </div>
);

const AuthShell = ({
  mode,
  children,
}: {
  mode: AuthMode;
  children: ReactNode;
}) => {
  return (
    <main className="min-h-screen bg-white text-black">
      <div className="mx-auto grid min-h-screen max-w-[1440px] lg:grid-cols-[0.9fr_1.1fr]">
        <aside className="relative hidden overflow-hidden bg-black p-12 text-white lg:flex lg:flex-col lg:justify-between xl:p-16">
          <div
            aria-hidden="true"
            className="pointer-events-none absolute -right-36 top-1/4 size-[580px] rounded-full border border-white/10"
          />
          <div
            aria-hidden="true"
            className="pointer-events-none absolute -right-20 top-[32%] size-[420px] rounded-full border border-white/10"
          />
          <div className="relative max-w-lg py-16">
            <h1 className="mt-6 text-6xl font-semibold leading-[0.98] tracking-[-0.07em]">
              Connect with
              <br />
              professionals.
              <br />
              <span className="text-white/45">Prepare for interviews.</span>
            </h1>
            <p className="mt-6 max-w-sm text-base leading-7 text-white/65">
              Validate your skills, exchange professional guidance, and prepare
              for interviews with AI.
            </p>
          </div>
          <p className="text-xs text-white/40">
            {mode === "login"
              ? "Welcome back to SkillSathi."
              : "Create your SkillSathi account."}
          </p>
        </aside>

        <section className="flex min-h-screen flex-col px-5 py-6 sm:px-10 lg:px-14 xl:px-20">
          <div className="flex items-center justify-between">
            <Link
              to="/"
              className="ml-auto rounded-md text-sm font-medium text-black/55 hover:text-black focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-black"
            >
              Back to home
            </Link>
          </div>
          <div className="mx-auto flex w-full max-w-[430px] flex-1 flex-col justify-center py-10">
            {children}
          </div>
        </section>
      </div>
    </main>
  );
};

const AuthScreen = ({ mode }: { mode: AuthMode }) => {
  const navigate = useNavigate();
  const [screen, setScreen] = useState<Screen>("form");
  const [notice, setNotice] = useState("");
  const [email, setEmail] = useState("");
  const [googleBusy, setGoogleBusy] = useState(false);

  const handleGoogleSignIn = async () => {
    setGoogleBusy(true);
    setNotice("");
    try {
      await signInWithGoogle();
      navigate("/");
    } catch (error) {
      const code = error instanceof Error && "code" in error ? String(error.code) : "";
      if (code === "auth/popup-closed-by-user" || code === "auth/cancelled-popup-request") {
        setNotice("Google sign-in was cancelled.");
      } else {
        setNotice(error instanceof Error ? error.message : "Google sign-in failed. Please try again.");
      }
    } finally {
      setGoogleBusy(false);
    }
  };
  const handleSubmit = (event: SubmitEvent, nextNotice: string) => {
    event.preventDefault();
    setNotice(nextNotice);
  };

  if (screen === "verify")
    return (
      <AuthShell mode="register">
        <div className="mb-8">
          <p className="text-xs font-semibold uppercase tracking-[0.18em] text-black/45">
            Step 2 of 2 · Email verification
          </p>
          <h2 className="mt-4 text-3xl font-semibold tracking-[-0.055em]">
            Check your inbox
          </h2>
          <p className="mt-3 text-sm leading-6 text-black/60">
            Enter the six digit code sent to{" "}
            <span className="font-semibold text-black">
              {email || "your email address"}
            </span>{" "}
            to verify your account.
          </p>
        </div>
        <form
          onSubmit={(event) =>
            handleSubmit(
              event,
              "Email verification is not connected yet. No code was sent or checked.",
            )
          }
          className="space-y-5"
        >
          <TextField
            id="otp"
            label="Verification code"
            type="text"
            inputMode="numeric"
            placeholder="000000"
            pattern="[0-9]{6}"
            title="Enter the 6-digit code"
            autoComplete="one-time-code"
          />
          <p className="-mt-2 text-xs text-black/50">
            The code expires after 5 minutes. You can request another code when
            verification is connected.
          </p>
          <button
            type="submit"
            className="min-h-12 w-full rounded-xl bg-black px-5 text-sm font-semibold text-white transition hover:bg-black/75 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black"
          >
            Verify email
          </button>
        </form>
        {notice && (
          <p
            role="status"
            className="mt-4 rounded-xl border border-black/15 bg-black/[0.03] p-3 text-sm leading-5"
          >
            {notice}
          </p>
        )}
        <button
          type="button"
          onClick={() => {
            setScreen("form");
            setNotice("");
          }}
          className="mt-6 w-full text-center text-sm font-semibold text-black/60 hover:text-black"
        >
          ← Back to registration
        </button>
      </AuthShell>
    );

  if (screen === "forgot" || screen === "reset")
    return (
      <AuthShell mode="login">
        <div className="mb-8">
          <p className="text-xs font-semibold uppercase tracking-[0.18em] text-black/45">
            Account recovery
          </p>
          <h2 className="mt-4 text-3xl font-semibold tracking-[-0.055em]">
            {screen === "forgot"
              ? "Reset your password"
              : "Choose a new password"}
          </h2>
          <p className="mt-3 text-sm leading-6 text-black/60">
            {screen === "forgot" ? (
              "Enter the email address on your account. A six digit verification code is used to reset your password."
            ) : (
              <>
                Enter the code for{" "}
                <span className="font-semibold text-black">{email}</span> and
                choose a new password.
              </>
            )}
          </p>
        </div>
        {screen === "forgot" ? (
          <form
            onSubmit={(event) => {
              event.preventDefault();
              const form = new FormData(event.currentTarget);
              setEmail(String(form.get("email") ?? ""));
              setScreen("reset");
              setNotice(
                "Preview only: no recovery code was sent. Password reset is not connected yet.",
              );
            }}
            className="space-y-5"
          >
            <TextField
              id="email"
              label="Email address"
              type="email"
              autoComplete="email"
              placeholder="you@example.com"
            />
            <button
              type="submit"
              className="min-h-12 w-full rounded-xl bg-black px-5 text-sm font-semibold text-white transition hover:bg-black/75 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black"
            >
              Continue
            </button>
          </form>
        ) : (
          <form
            onSubmit={(event) =>
              handleSubmit(
                event,
                "Password reset is not connected yet. No code was checked and no password was changed.",
              )
            }
            className="space-y-5"
          >
            <TextField
              id="otp"
              label="Six digit code"
              placeholder="000000"
              inputMode="numeric"
              pattern="[0-9]{6}"
              title="Enter the 6-digit code"
              autoComplete="one-time-code"
            />
            <PasswordField
              id="newPassword"
              label="New password"
              autoComplete="new-password"
              hint="At least 8 characters, with uppercase and lowercase letters, a number, and one of @$!%*?&#."
            />
            <button
              type="submit"
              className="min-h-12 w-full rounded-xl bg-black px-5 text-sm font-semibold text-white transition hover:bg-black/75 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black"
            >
              Save new password
            </button>
          </form>
        )}
        {notice && (
          <p
            role="status"
            className="mt-4 rounded-xl border border-black/15 bg-black/[0.03] p-3 text-sm leading-5"
          >
            {notice}
          </p>
        )}
        <button
          type="button"
          onClick={() => {
            setScreen("form");
            setNotice("");
          }}
          className="mt-6 w-full text-center text-sm font-semibold text-black/60 hover:text-black"
        >
          ← Back to login
        </button>
      </AuthShell>
    );

  return (
    <AuthShell mode={mode}>
      <div className="mb-7">
        <p className="text-xs font-semibold uppercase tracking-[0.18em] text-black/45">
          {mode === "login" ? "Welcome back" : "Join SkillSathi"}
        </p>
        <h2 className="mt-3 text-3xl font-semibold tracking-[-0.055em]">
          {mode === "login" ? "Log in to SkillSathi" : "Create your account"}
        </h2>
        <p className="mt-2 text-sm text-black/55">
          {mode === "login"
            ? "Continue your professional growth with SkillSathi."
            : "Connect with professionals and prepare for interviews."}
        </p>
      </div>
      <GoogleButton onClick={handleGoogleSignIn} busy={googleBusy} />
      <Divider />

      {mode === "login" ? (
        <form
          onSubmit={(event) =>
            handleSubmit(
              event,
              "Login is not connected yet. No credentials were sent.",
            )
          }
          className="space-y-5"
        >
          <TextField
            id="userNameOrEmailId"
            label="Username or email"
            autoComplete="username"
            placeholder="Enter your username or email"
          />
          <PasswordField id="password" autoComplete="current-password" />
          <div className="-mt-1 flex justify-end">
            <button
              type="button"
              onClick={() => {
                setScreen("forgot");
                setNotice("");
              }}
              className="text-sm font-semibold text-black/65 underline decoration-black/25 underline-offset-4 hover:text-black"
            >
              Forgot password?
            </button>
          </div>
          <button
            type="submit"
            className="min-h-12 w-full rounded-xl bg-black px-5 text-sm font-semibold text-white transition hover:bg-black/75 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black"
          >
            Log in
          </button>
        </form>
      ) : (
        <form
          onSubmit={(event) => {
            event.preventDefault();
            const form = new FormData(event.currentTarget);
            setEmail(String(form.get("emailId") ?? ""));
            setNotice(
              "Preview only: no account was created and no verification code was sent.",
            );
            setScreen("verify");
          }}
          className="space-y-4"
        >
          <div className="grid gap-4 sm:grid-cols-2">
            <TextField
              id="firstName"
              label="First name"
              autoComplete="given-name"
              placeholder="Your first name"
              minLength={3}
            />
            <TextField
              id="lastName"
              label="Last name"
              autoComplete="family-name"
              placeholder="Your last name"
              minLength={3}
            />
          </div>
          <TextField
            id="userName"
            label="Username"
            autoComplete="username"
            placeholder="Choose a username"
            minLength={3}
            pattern={usernamePattern}
            title="Must start with a letter and contain at least 3 characters."
            hint="At least 3 characters, starting with a letter."
          />
          <TextField
            id="emailId"
            label="Email address"
            type="email"
            autoComplete="email"
            placeholder="you@example.com"
          />
          <PasswordField
            id="password"
            autoComplete="new-password"
            hint="At least 8 characters, with uppercase and lowercase letters, a number, and one of @$!%*?&#."
          />
          <p className="text-xs leading-5 text-black/50">
            Your email must be verified before you can log in. We’ll show the
            email verification step after registration.
          </p>
          <button
            type="submit"
            className="min-h-12 w-full rounded-xl bg-black px-5 text-sm font-semibold text-white transition hover:bg-black/75 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black"
          >
            Create account
          </button>
        </form>
      )}

      {notice && (
        <p
          role="status"
          className="mt-4 rounded-xl border border-black/15 bg-black/[0.03] p-3 text-sm leading-5"
        >
          {notice}
        </p>
      )}
      <p className="mt-7 text-center text-sm text-black/60">
        {mode === "login" ? (
          <>
            New to SkillSathi?{" "}
            <Link
              to="/register"
              className="font-semibold text-black underline decoration-black/25 underline-offset-4"
            >
              Create an account
            </Link>
          </>
        ) : (
          <>
            Already have an account?{" "}
            <Link
              to="/login"
              className="font-semibold text-black underline decoration-black/25 underline-offset-4"
            >
              Log in
            </Link>
          </>
        )}
      </p>
    </AuthShell>
  );
};

export default AuthScreen;
