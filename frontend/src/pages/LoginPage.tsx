/**
 * Login Page
 */
import axios from "axios";
import { useState, type SubmitEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { GoogleIcon } from "../components/icons";
import { signInWithGoogle } from "../lib/firebase";
import BrandingSideBar from "../components/BrandingSideBar";
import { GOOGLE_REGISTRATION_ID_TOKEN } from "../constants/constants";
import OtpInput from "../components/OtpInput";
import {
  fetchCurrentUser,
  getAuthErrorMessage,
} from "../store/authSlice";
import { useAppDispatch } from "../store/hooks";

const passwordPattern =
  "^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[@$!%*?&#])[A-Za-z\\d@$!%*?&#]{8,}$";

interface LoginFormState {
  userNameOrEmailId: string;
  password: string;
}

interface RecoveryFormState {
  email: string;
  otp: string;
  newPassword: string;
}

const LoginPage = () => {
  const navigate = useNavigate();
  const dispatch = useAppDispatch();

  // Email and Password Login Form
  const [formState, setFormState] = useState<LoginFormState>({
    userNameOrEmailId: "",
    password: "",
  });

  // Email Recovery Form State
  const [recoveryFormState, setRecoveryFormState] = useState<RecoveryFormState>(
    {
      email: "",
      otp: "",
      newPassword: "",
    },
  );

  // State to Track Recovery Page
  const [isRecovery, setIsRecovery] = useState(false);
  const [isEmailVerification, setIsEmailVerification] = useState(false);
  const [verificationEmail, setVerificationEmail] = useState("");

  const [verificationOtp, setVerificationOtp] = useState<string[]>(
    Array.from({ length: 6 }, () => ""),
  );

  const [verificationBusy, setVerificationBusy] = useState(false);
  const [verificationError, setVerificationError] = useState("");
  
  const [recoveryOtp, setRecoveryOtp] = useState<string[]>(
    Array.from({ length: 6 }, () => ""),
  );
  const [recoveryOtpBusy, setRecoveryOtpBusy] = useState(false);

  // Tracks the Password Visibility
  const [passwordVisible, setPasswordVisible] = useState(false);

  const [googleBusy, setGoogleBusy] = useState(false);
  const [googleError, setGoogleError] = useState("");

  const handleOnSubmit = async (e: React.SubmitEvent<HTMLFormElement>) => {
    e.preventDefault();
    setVerificationError("");
    try {
      await axios.post("http://localhost:8081/api/v1/auth/login", formState, {
        withCredentials: true,
      });
      await dispatch(fetchCurrentUser({ force: true })).unwrap();
      navigate("/");
    } catch (error) {
      if (axios.isAxiosError(error) && error.response?.status === 403) {
        const email =
          error.response.data?.emailId ??
          (formState.userNameOrEmailId.includes("@")
            ? formState.userNameOrEmailId
            : "");
        if (email) {
          setVerificationEmail(email);
          setVerificationOtp(Array.from({ length: 6 }, () => ""));
          setIsEmailVerification(true);
          return;
        }
      }
      setVerificationError(
        getAuthErrorMessage(
          error,
          "Login failed. Please check your credentials.",
        ),
      );
    }
  };

  const handleResendVerificationOtp = async () => {
    if (!verificationEmail) return;
    setRecoveryOtpBusy(true);
    setVerificationError("");
    try {
      await axios.get("http://localhost:8081/api/v1/auth/new-otp", {
        params: { email: verificationEmail },
      });
    } catch (error) {
      setVerificationError(
        axios.isAxiosError(error)
          ? (error.response?.data?.errorMessage ??
            "Could not resend the verification code.")
          : "Could not resend the verification code.",
      );
    } finally {
      setRecoveryOtpBusy(false);
    }
  };

  const handleVerifyEmailAndLogin = async (
    event: React.SubmitEvent<HTMLFormElement>,
  ) => {
    event.preventDefault();
    const otp = verificationOtp.join("");
    if (otp.length !== 6) {
      setVerificationError("Enter the complete six-digit verification code.");
      return;
    }

    setVerificationBusy(true);
    setVerificationError("");
    try {
      await axios.post("http://localhost:8081/api/v1/auth/verify-otp", {
        email: verificationEmail,
        otp,
      });
      await axios.post(
        "http://localhost:8081/api/v1/auth/login",
        formState,
        { withCredentials: true },
      );
      await dispatch(fetchCurrentUser({ force: true })).unwrap();
      navigate("/");
    } catch (error) {
      setVerificationError(
        getAuthErrorMessage(error, "Verification failed. Please try again."),
      );
    } finally {
      setVerificationBusy(false);
    }
  };

  // Set the State on State Change
  const handleOnChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
    setFormState((prev) => ({ ...prev, [name]: value }));
  };

  const handleOnChangeRecovery = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
    setRecoveryFormState((prev) => ({ ...prev, [name]: value }));
  };

  // Request for OTP on Email Id
  const handleSendOtp = (e: React.MouseEvent<HTMLButtonElement>) => {
    e.preventDefault();
    axios
      .get("http://localhost:8081/api/v1/auth/new-otp", {
        params: {
          email: recoveryFormState.email,
        },
      })
      .then((response) => {
        console.log(response);
      })
      .catch((error) => {
        console.log(error);
      });
  };

  const handleGoogleSignIn = async () => {
    setGoogleBusy(true);
    setGoogleError("");
    try {
      const credential = await signInWithGoogle();
      const firebaseIdToken = await credential.user.getIdToken();
      const response = await axios.post(
        "http://localhost:8081/api/v1/auth/google",
        {idToken: firebaseIdToken},
        {withCredentials: true}
      );
      if (response.data.registrationRequired) {
        sessionStorage.setItem(GOOGLE_REGISTRATION_ID_TOKEN, firebaseIdToken);
        navigate("/register");
      } else {
        await dispatch(fetchCurrentUser({ force: true })).unwrap();
        navigate("/");
      }
    } catch (error) {
      setGoogleError(
        getAuthErrorMessage(error, "Google sign-in failed. Please try again."),
      );
    } finally {
      setGoogleBusy(false);
    }
  };

  const handleResetPassword = async (e: SubmitEvent<HTMLFormElement>) => {
    e.preventDefault();
    axios
      .post(
        "http://localhost:8081/api/v1/auth/update-password",
        recoveryFormState,
      )
      .then((response) => {
        console.log(response);
        navigate("/login");
      })
      .catch((error) => {
        console.log(error);
      });
  };

  return (
    <main className="min-h-screen bg-white text-black">
      <div className="mx-auto grid min-h-screen max-w-360 grid-cols-1 lg:grid-cols-[0.9fr_1.1fr]">
        {/* Branding Sidebar */}
        <BrandingSideBar />

        {/* Main Content: Login and Password Recovery Forms */}
        <section className="flex min-h-screen flex-col px-5 py-6 sm:px-10 lg:px-14 xl:px-20">
          <div className="flex items-center justify-between">
            <Link
              to="/"
              className="ml-auto rounded-md text-sm font-medium text-black/55 hover:text-black focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-black"
            >
              Back to home
            </Link>
          </div>

          <div className="mx-auto flex w-full max-w-107.5 flex-1 flex-col justify-center py-10">
            {/* Email Verification Section */}
            {isEmailVerification ? (
              <>
                <div className="mb-8">
                  <p className="text-xs font-semibold uppercase tracking-[0.18em] text-black/45">
                    Account verification
                  </p>
                  <h2 className="mt-4 text-3xl font-semibold tracking-[-0.055em]">
                    Verify your email
                  </h2>
                  <p className="mt-3 text-sm leading-6 text-black/60">
                    Enter the six digit code sent to{" "}
                    <span className="font-semibold text-black">
                      {verificationEmail}
                    </span>
                    .
                  </p>
                </div>
                <form
                  className="space-y-5"
                  onSubmit={handleVerifyEmailAndLogin}
                >
                  <OtpInput
                    value={verificationOtp}
                    onChange={setVerificationOtp}
                    disabled={verificationBusy || recoveryOtpBusy}
                    idPrefix="login-verification-otp"
                  />
                  {verificationError && (
                    <p role="alert" className="text-sm text-red-600">
                      {verificationError}
                    </p>
                  )}
                  <p className="-mt-2 text-xs text-black/50">
                    The code expires after 5 minutes. If you did not receive it,
                    request a new one.
                  </p>
                  <button
                    type="button"
                    onClick={handleResendVerificationOtp}
                    disabled={recoveryOtpBusy || verificationBusy}
                    className="text-sm font-semibold text-black/65 underline decoration-black/25 underline-offset-4 hover:text-black disabled:cursor-not-allowed disabled:opacity-50"
                  >
                    Resend OTP
                  </button>
                  <button
                    type="submit"
                    disabled={verificationBusy || recoveryOtpBusy}
                    className="min-h-12 w-full rounded-xl bg-black px-5 text-sm font-semibold text-white transition hover:bg-black/75 disabled:cursor-not-allowed disabled:opacity-50"
                  >
                    {verificationBusy ? "Verifying…" : "Verify and log in"}
                  </button>
                  <button
                    type="button"
                    onClick={() => {
                      setIsEmailVerification(false);
                      setVerificationError("");
                    }}
                    className="w-full text-sm font-semibold text-black/60 hover:text-black"
                  >
                    Back to log in
                  </button>
                </form>
              </>
            ) : isRecovery ? (
              <>
                <div className="mb-8">
                  <p className="text-xs font-semibold uppercase tracking-[0.18em] text-black/45">
                    Account recovery
                  </p>
                  <h2 className="mt-4 text-3xl font-semibold tracking-[-0.055em]">
                    Reset your password
                  </h2>
                  <p className="mt-3 text-sm leading-6 text-black/60">
                    Request a verification code, then enter it with your new
                    password below.
                  </p>
                </div>
                {/* Main Reset Password Recovery Section */}
                <form onSubmit={handleResetPassword} className="space-y-5">
                  {/* Email Input */}
                  <div className="space-y-2">
                    <label
                      htmlFor="recoveryEmail"
                      className="block text-sm font-semibold"
                    >
                      Email address
                    </label>
                    <div className="flex flex-col gap-3 sm:flex-row">
                      <input
                        id="recoveryEmail"
                        name="email"
                        type="email"
                        autoComplete="email"
                        placeholder="you@example.com"
                        value={recoveryFormState.email}
                        onChange={handleOnChangeRecovery}
                        required
                        className="min-h-12 min-w-0 flex-1 rounded-xl border border-black/15 bg-white px-4 text-sm text-black outline-none placeholder:text-black/35 hover:border-black/30 focus:border-black focus:ring-2 focus:ring-black/10"
                      />
                      <button
                        type="button"
                        onClick={handleSendOtp}
                        className="min-h-12 shrink-0 rounded-xl border border-black/15 px-5 text-sm font-semibold transition hover:bg-black/5 disabled:cursor-not-allowed disabled:opacity-50 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black"
                      >
                        Send code
                      </button>
                    </div>
                  </div>
                  <OtpInput
                    value={recoveryOtp}
                    onChange={(digits) => {
                      setRecoveryOtp(digits);
                      setRecoveryFormState((prev) => ({
                        ...prev,
                        otp: digits.join(""),
                      }));
                    }}
                    idPrefix="recovery-otp"
                  />
                  {/* New Password */}
                  <div className="space-y-2">
                    <label
                      htmlFor="newPassword"
                      className="block text-sm font-semibold"
                    >
                      New password
                    </label>
                    <div className="relative">
                      <input
                        id="newPassword"
                        name="newPassword"
                        type={passwordVisible ? "text" : "password"}
                        autoComplete="new-password"
                        value={recoveryFormState.newPassword}
                        onChange={handleOnChangeRecovery}
                        required
                        minLength={8}
                        pattern={passwordPattern}
                        title="Use at least 8 characters with uppercase and lowercase letters, a number, and one of @$!%*?&#."
                        className="min-h-12 w-full rounded-xl border border-black/15 bg-white px-4 pr-16 text-sm text-black outline-none placeholder:text-black/35 hover:border-black/30 focus:border-black focus:ring-2 focus:ring-black/10"
                      />
                      {/* Toggle Password Visibility */}
                      <button
                        type="button"
                        onClick={() => setPasswordVisible((value) => !value)}
                        className="absolute inset-y-0 right-3 rounded-md px-2 text-xs font-semibold text-black/60 hover:text-black focus-visible:outline-2 focus-visible:outline-black"
                        aria-label={
                          passwordVisible ? "Hide password" : "Show password"
                        }
                      >
                        {passwordVisible ? "Hide" : "Show"}
                      </button>
                    </div>
                    <p className="text-xs leading-5 text-black/50">
                      At least 8 characters, with uppercase and lowercase
                      letters, a number, and one of @$!%*?&#.
                    </p>
                  </div>
                  {/* Submit Password Recovery Button */}
                  <button
                    type="submit"
                    className="min-h-12 w-full rounded-xl bg-black px-5 text-sm font-semibold text-white transition hover:bg-black/75 disabled:cursor-not-allowed disabled:opacity-50 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black"
                  ></button>
                  <button
                    type="button"
                    onClick={() => {
                      setIsRecovery(false);
                    }}
                    className="w-full text-sm font-semibold text-black/60 hover:text-black"
                  >
                    Back to log in
                  </button>
                </form>
              </>
            ) : (
              // Login Form Section
              <>
                <div className="mb-7">
                  <p className="text-xs font-semibold uppercase tracking-[0.18em] text-black/45">
                    Welcome back
                  </p>
                  <h2 className="mt-3 text-3xl font-semibold tracking-[-0.055em]">
                    Log in to SkillSathi
                  </h2>
                  <p className="mt-2 text-sm text-black/55">
                    Continue your professional growth with SkillSathi.
                  </p>
                </div>
                {/* Google Sign-In Button */}
                <button
                  type="button"
                  onClick={handleGoogleSignIn}
                  disabled={googleBusy}
                  aria-busy={googleBusy}
                  className="flex min-h-11 w-full items-center justify-center gap-3 rounded border border-[#747775] bg-white px-4 text-sm font-medium text-[#1f1f1f] transition hover:bg-[#f8f9fa] focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black"
                >
                  <GoogleIcon />
                  {googleBusy
                    ? "Connecting to Google…"
                    : "Continue with Google"}
                </button>
                {googleError && <p role="alert" className="mt-3 text-sm text-red-600">{googleError}</p>}

                <div className="my-6 flex items-center gap-4 text-[11px] font-medium uppercase tracking-[0.12em] text-black/35">
                  <span className="h-px flex-1 bg-black/10" />
                  or continue with email
                  <span className="h-px flex-1 bg-black/10" />
                </div>

                {/* Main Login Form */}
                <form className="space-y-5" onSubmit={handleOnSubmit}>
                  {/* Username or Email Input */}
                  <div className="space-y-2">
                    <label
                      htmlFor="userNameOrEmailId"
                      className="block text-sm font-semibold"
                    >
                      Username or email
                    </label>
                    <input
                      id="userNameOrEmailId"
                      name="userNameOrEmailId"
                      autoComplete="username"
                      placeholder="Enter your username or email"
                      value={formState.userNameOrEmailId}
                      onChange={handleOnChange}
                      required
                      className="min-h-12 w-full rounded-xl border border-black/15 bg-white px-4 text-sm text-black outline-none placeholder:text-black/35 hover:border-black/30 focus:border-black focus:ring-2 focus:ring-black/10"
                    />
                  </div>
                  {/* Password Input */}
                  <div className="space-y-2">
                    <label
                      htmlFor="password"
                      className="block text-sm font-semibold"
                    >
                      Password
                    </label>
                    <div className="relative">
                      <input
                        id="password"
                        name="password"
                        type={passwordVisible ? "text" : "password"}
                        autoComplete="current-password"
                        required
                        minLength={8}
                        value={formState.password}
                        onChange={handleOnChange}
                        pattern={passwordPattern}
                        title="Use at least 8 characters with uppercase and lowercase letters, a number, and one of @$!%*?&#."
                        className="min-h-12 w-full rounded-xl border border-black/15 bg-white px-4 pr-16 text-sm text-black outline-none placeholder:text-black/35 hover:border-black/30 focus:border-black focus:ring-2 focus:ring-black/10"
                      />
                      {/* Password Visibility Button */}
                      <button
                        type="button"
                        onClick={() => setPasswordVisible((value) => !value)}
                        className="absolute inset-y-0 right-3 rounded-md px-2 text-xs font-semibold text-black/60 hover:text-black focus-visible:outline-2 focus-visible:outline-black"
                        aria-label={
                          passwordVisible ? "Hide password" : "Show password"
                        }
                      >
                        {passwordVisible ? "Hide" : "Show"}
                      </button>
                    </div>
                  </div>
                  {/* Go To Forgot Password Page */}
                  <div className="-mt-1 flex justify-end">
                    <button
                      type="button"
                      onClick={() => {
                        setIsRecovery(true);
                      }}
                      className="text-sm font-semibold text-black/65 underline decoration-black/25 underline-offset-4 hover:text-black"
                    >
                      Forgot password?
                    </button>
                  </div>
                  {/* Submit Login Button */}
                  {verificationError && !isEmailVerification && (
                    <p role="alert" className="text-sm text-red-600">
                      {verificationError}
                    </p>
                  )}
                  <button
                    type="submit"
                    className="min-h-12 w-full rounded-xl bg-black px-5 text-sm font-semibold text-white transition hover:bg-black/75 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black"
                  >
                    Log in
                  </button>
                </form>
                {/* Go to Create Account Page */}
                <p className="mt-7 text-center text-sm text-black/60">
                  New to SkillSathi?{" "}
                  <Link
                    to="/register"
                    className="font-semibold text-black underline decoration-black/25 underline-offset-4"
                  >
                    Create an account
                  </Link>
                </p>
                <p className="mt-4 text-center text-sm text-black/50">
                  Administrator?{" "}
                  <Link
                    to="/admin/login"
                    className="font-semibold text-black underline decoration-black/25 underline-offset-4"
                  >
                    Admin login
                  </Link>
                </p>
              </>
            )}
          </div>
        </section>
      </div>
    </main>
  );
};

export default LoginPage;
