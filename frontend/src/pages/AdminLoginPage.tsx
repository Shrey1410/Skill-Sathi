import axios from "axios";
import { useState, type SubmitEvent } from "react";
import { Link } from "react-router-dom";
import BrandingSideBar from "../components/BrandingSideBar";

const AdminLoginPage = () => {
  const [passcode, setPasscode] = useState("");
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [errorMessage, setErrorMessage] = useState("");
  const [isAuthenticated, setIsAuthenticated] = useState(false);

  const handleSubmit = async (event: SubmitEvent<HTMLFormElement>) => {
    event.preventDefault();
    setIsSubmitting(true);
    setErrorMessage("");

    try {
      await axios.post(
        "http://localhost:8081/api/v1/auth/admin/login",
        { passcode },
        { withCredentials: true },
      );
      setIsAuthenticated(true);
    } catch (error) {
      setErrorMessage(
        axios.isAxiosError(error)
          ? (error.response?.data?.errorMessage ??
            "Admin login failed. Check your passcode and try again.")
          : "Admin login failed. Please try again.",
      );
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <main className="min-h-screen bg-white text-black">
      <div className="mx-auto grid min-h-screen max-w-360 grid-cols-1 lg:grid-cols-[0.9fr_1.1fr]">
        <BrandingSideBar />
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
            <div className="mb-7">
              <p className="text-xs font-semibold uppercase tracking-[0.18em] text-black/45">
                Restricted access
              </p>
              <h1 className="mt-3 text-3xl font-semibold tracking-[-0.055em]">
                Admin login
              </h1>
              <p className="mt-2 text-sm text-black/55">
                Sign in with your administrator passcode.
              </p>
            </div>

            {isAuthenticated ? (
              <div role="status" className="space-y-5">
                <p className="rounded-xl border border-green-800/20 bg-green-50 p-4 text-sm text-green-900">
                  Admin login successful. Your secure session is active.
                </p>
                <Link
                  to="/"
                  className="flex min-h-12 w-full items-center justify-center rounded-xl bg-black px-5 text-sm font-semibold text-white transition hover:bg-black/75 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black"
                >
                  Continue to SkillSathi
                </Link>
              </div>
            ) : (
              <form className="space-y-5" onSubmit={handleSubmit}>
                <div className="space-y-2">
                  <label
                    htmlFor="adminPasscode"
                    className="block text-sm font-semibold"
                  >
                    Admin passcode
                  </label>
                  <input
                    id="adminPasscode"
                    name="passcode"
                    type="password"
                    autoComplete="current-password"
                    value={passcode}
                    onChange={(event) => setPasscode(event.target.value)}
                    required
                    disabled={isSubmitting}
                    className="min-h-12 w-full rounded-xl border border-black/15 bg-white px-4 text-sm text-black outline-none placeholder:text-black/35 hover:border-black/30 focus:border-black focus:ring-2 focus:ring-black/10 disabled:opacity-60"
                  />
                </div>
                {errorMessage && (
                  <p role="alert" className="text-sm text-red-600">
                    {errorMessage}
                  </p>
                )}
                <button
                  type="submit"
                  disabled={isSubmitting}
                  className="min-h-12 w-full rounded-xl bg-black px-5 text-sm font-semibold text-white transition hover:bg-black/75 disabled:cursor-not-allowed disabled:opacity-50 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black"
                >
                  {isSubmitting ? "Signing in…" : "Sign in as admin"}
                </button>
                <p className="text-center text-sm text-black/60">
                  Not an administrator?{" "}
                  <Link
                    to="/login"
                    className="font-semibold text-black underline decoration-black/25 underline-offset-4"
                  >
                    User login
                  </Link>
                </p>
              </form>
            )}
          </div>
        </section>
      </div>
    </main>
  );
};

export default AdminLoginPage;
