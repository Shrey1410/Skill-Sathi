/**
 * Registration Page
 */
import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { GoogleIcon } from "../components/icons";
import { signInWithGoogle } from "../lib/firebase";
import BrandingSideBar from "../components/BrandingSideBar";
import axios from "axios";
import { GOOGLE_REGISTRATION_ID_TOKEN } from "../constants/constants";
import OtpInput from "../components/OtpInput";
import {
  fetchCurrentUser,
  getAuthErrorMessage,
} from "../store/authSlice";
import { useAppDispatch } from "../store/hooks";

const passwordPattern =
  "^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[@$!%*?&#])[A-Za-z\\d@$!%*?&#]{8,}$";
const usernamePattern = "^[a-zA-Z].{2,}$";

interface RegistrationFormData {
  firstName: string;
  lastName: string;
  userName: string;
  emailId: string;
  password: string;
}

interface EmailVerificationFormData {
  otpDigits: string[];
}

const RegisterPage = () => {
  const navigate = useNavigate();
  const dispatch = useAppDispatch();

  const [googleIdToken, setGoogleIdToken] = useState(
    () => sessionStorage.getItem(GOOGLE_REGISTRATION_ID_TOKEN) ?? "",
  );

  // Registration Form Data State
  const [formData, setFormData] = useState<RegistrationFormData>({
    firstName: "",
    lastName: "",
    userName: "",
    emailId: "",
    password: "",
  });

  // Email Verification Form Data State
  const [verificationData, setVerificationData] =
    useState<EmailVerificationFormData>({
      otpDigits: Array.from({ length: 6 }, () => ""),
    });

  // If Registration Is success then Only show the Email Verification Page
  const [registrationSuccess, setRegistrationSuccess] =
    useState<boolean>(false);

  const [disabledRegisterButton, setDisabledRegisterButton] =
    useState<boolean>(false);

  const [disabledVerifyButton, setDisabledVerifyButton] =
    useState<boolean>(false);

  const [resendOtpBusy, setResendOtpBusy] = useState(false);

  // State Tracks the Password Visibility
  const [passwordVisible, setPasswordVisible] = useState(false);

  const [googleBusy, setGoogleBusy] = useState(false);
  const [googleError, setGoogleError] = useState("");

  const handleGoogleSignIn = async () => {
    setGoogleBusy(true);
    setGoogleError("");
    try {
      const credential = await signInWithGoogle();
      const idToken = await credential.user.getIdToken();
      const response = await axios.post(
        "http://localhost:8081/api/v1/auth/google",
        { idToken },
        { withCredentials: true },
      );
      if (response.data.registrationRequired) {
        sessionStorage.setItem(GOOGLE_REGISTRATION_ID_TOKEN, idToken);
        setGoogleIdToken(idToken);
        navigate("/register", { replace: true });
      } else {
        await dispatch(fetchCurrentUser({ force: true })).unwrap();
        navigate("/");
      }
    } catch (error) {
      const code =
        error instanceof Error && "code" in error ? String(error.code) : "";
      if (
        code !== "auth/popup-closed-by-user" &&
        code !== "auth/cancelled-popup-request"
      ) {
        setGoogleError(
          getAuthErrorMessage(
            error,
            "Google sign-in failed. Please try again.",
          ),
        );
      }
    } finally {
      setGoogleBusy(false);
    }
  };

  const handleCompleteGoogleRegistration = async (
    event: React.SubmitEvent<HTMLFormElement>,
  ) => {
    event.preventDefault();
    if (!googleIdToken) return;
    setDisabledRegisterButton(true);
    try {
      await axios.post(
        "http://localhost:8081/api/v1/auth/google/complete-registration",
        {
          idToken: googleIdToken,
          userName: formData.userName,
          firstName: formData.firstName,
          lastName: formData.lastName,
        },
        { withCredentials: true },
      );
      await dispatch(fetchCurrentUser({ force: true })).unwrap();
      sessionStorage.removeItem("googleRegistrationIdToken");
      navigate("/");
    } catch (error) {
      setGoogleError(
        getAuthErrorMessage(
          error,
          "Google registration could not be completed. Please try again.",
        ),
      );
    } finally {
      setDisabledRegisterButton(false);
    }
  };

  const handleOnChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const handleOnSubmit = (e: React.SubmitEvent<HTMLFormElement>) => {
    e.preventDefault();
    // Handle form submission logic here
    let result = verifyFormData();
    if (result) {
      setDisabledRegisterButton(true);
      axios
        .post("http://localhost:8081/api/v1/auth/register", formData)
        .then((response) => {
          setRegistrationSuccess(true);
          console.log(response.data);
          // If response is Successful, then Move to Email Verification Step
        })
        .catch((error) => {
          // Handle Error Logic Here
          console.log(error.response.data);
        })
        .finally(() => {
          setDisabledRegisterButton(false);
        });
    }
  };

  const verifyFormData = (): boolean => {
    // Perform validation checks on formData
    return true; // Return true if validation passes, false otherwise
  };

  const verifyEmailVerificationFormData = (): boolean => {
    return true;
  };

  const handleOnSubmitVerificationFormData = (
    e: React.SubmitEvent<HTMLFormElement>,
  ) => {
    e.preventDefault();
    if (verifyEmailVerificationFormData()) {
      setDisabledVerifyButton(true);
      const payload = {
        otp: verificationData.otpDigits.join(""),
        email: formData.emailId,
      };
      axios
        .post("http://localhost:8081/api/v1/auth/verify-otp", payload)
        .then((response) => {
          console.log(response.data);
          // If response is Successful, then Move to Email Verification Step
          setRegistrationSuccess(false);
          navigate("/login");
        })
        .catch((error) => {
          // Handle Error Logic Here
          console.log(error.response.data);
        })
        .finally(() => {
          setDisabledVerifyButton(false);
        });
    }
  };

  const handleResendOtp = async () => {
    setResendOtpBusy(true);
    try {
      await axios.get("http://localhost:8081/api/v1/auth/new-otp", {
        params: { email: formData.emailId },
      });
    } catch (error) {
      console.log(error);
    } finally {
      setResendOtpBusy(false);
    }
  };

  return (
    <main className="min-h-screen bg-white text-black">
      <div className="mx-auto grid min-h-screen max-w-360 grid-cols-1 lg:grid-cols-[0.9fr_1.1fr]">
        {/* Branding Sidebar */}
        <BrandingSideBar />

        {/* Main Content: Registration Form and Email Verification Form */}
        <section className="flex min-h-screen flex-col px-5 py-6 sm:px-10 lg:px-14 xl:px-20">
          <div className="flex items-center justify-between">
            <Link
              to="/"
              className="ml-auto rounded-md text-sm font-medium text-black/55 hover:text-black focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-black"
            >
              Back to home
            </Link>
          </div>

          {/* Handles the Registration Form and Email Verification Logic */}
          <div className="mx-auto flex w-full max-w-107.5 flex-1 flex-col justify-center py-10">
            {/* Registration Form After Google Login */}
            {googleIdToken ? (
              <>
                <div className="mb-7">
                  <p className="text-xs font-semibold uppercase tracking-[0.18em] text-black/45">
                    Complete Google registration
                  </p>
                  <h2 className="mt-3 text-3xl font-semibold tracking-[-0.055em]">
                    Tell us about yourself
                  </h2>
                  <p className="mt-2 text-sm text-black/55">
                    Choose the name and username you want to use on SkillSathi.
                  </p>
                </div>
                {/* Registration Form */}
                <form
                  className="space-y-4"
                  onSubmit={handleCompleteGoogleRegistration}
                >
                  {/* First Name and Last Name Input */}
                  <div className="grid gap-4 sm:grid-cols-2">
                    <label className="space-y-2 text-sm font-semibold">
                      First name
                      <input
                        name="firstName"
                        value={formData.firstName}
                        onChange={handleOnChange}
                        required
                        minLength={3}
                        className="min-h-12 w-full rounded-xl border border-black/15 px-4 text-sm font-normal"
                      />
                    </label>
                    <label className="space-y-2 text-sm font-semibold">
                      Last name
                      <input
                        name="lastName"
                        value={formData.lastName}
                        onChange={handleOnChange}
                        required
                        minLength={3}
                        className="min-h-12 w-full rounded-xl border border-black/15 px-4 text-sm font-normal"
                      />
                    </label>
                  </div>

                  {/* Username Input */}
                  <label className="block space-y-2 text-sm font-semibold">
                    Username
                    <input
                      name="userName"
                      value={formData.userName}
                      onChange={handleOnChange}
                      required
                      minLength={3}
                      pattern={usernamePattern}
                      className="min-h-12 w-full rounded-xl border border-black/15 px-4 text-sm font-normal"
                    />
                  </label>

                  {/* Button To Submit Details */}
                  <button
                    type="submit"
                    disabled={disabledRegisterButton}
                    className="min-h-12 w-full rounded-xl bg-black px-5 text-sm font-semibold text-white disabled:opacity-50"
                  >
                    Complete registration
                  </button>
                </form>
              </>
            ) : registrationSuccess ? (
              <>
                {/* Email Verification Page */}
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
                      {formData.emailId}
                    </span>{" "}
                    to verify your account.
                  </p>
                </div>
                {/* Form For Email Code Verification */}
                <form
                  className="space-y-5"
                  onSubmit={handleOnSubmitVerificationFormData}
                >
                  <OtpInput
                    value={verificationData.otpDigits}
                    onChange={(otpDigits) =>
                      setVerificationData((prev) => ({ ...prev, otpDigits }))
                    }
                    disabled={disabledVerifyButton || resendOtpBusy}
                    idPrefix="registration-otp"
                  />
                  <p className="-mt-2 text-xs text-black/50">
                    The code expires after 5 minutes. If you did not receive it,
                    request a new one.
                  </p>
                  {/* Resend OTP Again */}
                  <button
                    type="button"
                    onClick={handleResendOtp}
                    disabled={resendOtpBusy || disabledVerifyButton}
                    className="text-sm font-semibold text-black/65 underline decoration-black/25 underline-offset-4 hover:text-black disabled:cursor-not-allowed disabled:opacity-50"
                  >
                    Resend OTP
                  </button>
                  {/* Submit OTP Button */}
                  <button
                    type="submit"
                    className="min-h-12 w-full rounded-xl bg-black px-5 text-sm font-semibold text-white transition hover:bg-black/75 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black"
                    disabled={disabledVerifyButton || resendOtpBusy}
                  >
                    Verify email
                  </button>
                </form>
              </>
            ) : (
              // Main Registration Form
              <>
                <div className="mb-7">
                  <p className="text-xs font-semibold uppercase tracking-[0.18em] text-black/45">
                    Join SkillSathi
                  </p>
                  <h2 className="mt-3 text-3xl font-semibold tracking-[-0.055em]">
                    Create your account
                  </h2>
                  <p className="mt-2 text-sm text-black/55">
                    Connect with professionals and prepare for interviews.
                  </p>
                </div>
                {/* Continue with Google */}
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
                {googleError && (
                  <p role="alert" className="mt-3 text-sm text-red-600">
                    {googleError}
                  </p>
                )}

                <div className="my-6 flex items-center gap-4 text-[11px] font-medium uppercase tracking-[0.12em] text-black/35">
                  <span className="h-px flex-1 bg-black/10" />
                  or continue with email
                  <span className="h-px flex-1 bg-black/10" />
                </div>

                {/* Registration Form Using Email Password */}
                <form className="space-y-4" onSubmit={handleOnSubmit}>
                  <div className="grid gap-4 sm:grid-cols-2">
                    {/* First Name Input */}
                    <div className="space-y-2">
                      <label
                        htmlFor="firstName"
                        className="block text-sm font-semibold"
                      >
                        First name
                      </label>
                      <input
                        id="firstName"
                        name="firstName"
                        autoComplete="given-name"
                        placeholder="Your first name"
                        value={formData.firstName}
                        required
                        minLength={3}
                        className="min-h-12 w-full rounded-xl border border-black/15 bg-white px-4 text-sm text-black outline-none placeholder:text-black/35 hover:border-black/30 focus:border-black focus:ring-2 focus:ring-black/10"
                        onChange={handleOnChange}
                      />
                    </div>
                    {/* Last Name Input */}
                    <div className="space-y-2">
                      <label
                        htmlFor="lastName"
                        className="block text-sm font-semibold"
                      >
                        Last name
                      </label>
                      <input
                        id="lastName"
                        name="lastName"
                        value={formData.lastName}
                        autoComplete="family-name"
                        placeholder="Your last name"
                        required
                        minLength={3}
                        className="min-h-12 w-full rounded-xl border border-black/15 bg-white px-4 text-sm text-black outline-none placeholder:text-black/35 hover:border-black/30 focus:border-black focus:ring-2 focus:ring-black/10"
                        onChange={handleOnChange}
                      />
                    </div>
                  </div>
                  {/* Username Input */}
                  <div className="space-y-2">
                    <label
                      htmlFor="userName"
                      className="block text-sm font-semibold"
                    >
                      Username
                    </label>
                    <input
                      id="userName"
                      name="userName"
                      autoComplete="username"
                      placeholder="Choose a username"
                      required
                      minLength={3}
                      pattern={usernamePattern}
                      value={formData.userName}
                      title="Must start with a letter and contain at least 3 characters."
                      className="min-h-12 w-full rounded-xl border border-black/15 bg-white px-4 text-sm text-black outline-none placeholder:text-black/35 hover:border-black/30 focus:border-black focus:ring-2 focus:ring-black/10"
                      onChange={handleOnChange}
                    />
                    <p className="text-xs leading-5 text-black/50">
                      At least 3 characters, starting with a letter.
                    </p>
                  </div>
                  {/* Email Input */}
                  <div className="space-y-2">
                    <label
                      htmlFor="emailId"
                      className="block text-sm font-semibold"
                    >
                      Email address
                    </label>
                    <input
                      id="emailId"
                      name="emailId"
                      type="email"
                      autoComplete="email"
                      placeholder="you@example.com"
                      required
                      className="min-h-12 w-full rounded-xl border border-black/15 bg-white px-4 text-sm text-black outline-none placeholder:text-black/35 hover:border-black/30 focus:border-black focus:ring-2 focus:ring-black/10"
                      value={formData.emailId}
                      onChange={handleOnChange}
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
                        autoComplete="new-password"
                        required
                        minLength={8}
                        pattern={passwordPattern}
                        title="Use at least 8 characters with uppercase and lowercase letters, a number, and one of @$!%*?&#."
                        className="min-h-12 w-full rounded-xl border border-black/15 bg-white px-4 pr-16 text-sm text-black outline-none placeholder:text-black/35 hover:border-black/30 focus:border-black focus:ring-2 focus:ring-black/10"
                        value={formData.password}
                        onChange={handleOnChange}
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
                  {/* Create Account Button */}
                  <button
                    type="submit"
                    className="min-h-12 w-full rounded-xl bg-black px-5 text-sm font-semibold text-white transition hover:bg-black/75 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black"
                    disabled={disabledRegisterButton}
                  >
                    Create account
                  </button>
                </form>
                {/* Login Link */}
                <p className="mt-7 text-center text-sm text-black/60">
                  Already have an account?{" "}
                  <Link
                    to="/login"
                    className="font-semibold text-black underline decoration-black/25 underline-offset-4"
                  >
                    Log in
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

export default RegisterPage;
