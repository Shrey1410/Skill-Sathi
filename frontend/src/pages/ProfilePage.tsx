import { useEffect, useMemo, useState, type FormEvent } from "react";
import { Navigate } from "react-router-dom";
import Navbar from "../components/Navbar";
import {
  fetchCurrentUser,
  getAuthErrorMessage,
  updateUserProfile,
} from "../store/authSlice";
import type { UserProfile } from "../store/authSlice";
import { useAppDispatch, useAppSelector } from "../store/hooks";

const ProfileEditor = ({ user }: { user: UserProfile }) => {
  const dispatch = useAppDispatch();
  const [firstName, setFirstName] = useState(user.firstName);
  const [lastName, setLastName] = useState(user.lastName);
  const [description, setDescription] = useState(user.description ?? "");
  const [profileImage, setProfileImage] = useState<File | undefined>();
  const [isSaving, setIsSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [saved, setSaved] = useState(false);
  const imagePreview = useMemo(
    () => (profileImage ? URL.createObjectURL(profileImage) : user.profileAvatar),
    [profileImage, user.profileAvatar],
  );

  useEffect(() => {
    if (!profileImage || !imagePreview) return;
    return () => URL.revokeObjectURL(imagePreview);
  }, [imagePreview, profileImage]);

  const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setError(null);
    setSaved(false);
    setIsSaving(true);
    try {
      await dispatch(
        updateUserProfile({
          firstName: firstName.trim(),
          lastName: lastName.trim(),
          description: description.trim(),
          profileImage,
        }),
      ).unwrap();
      setProfileImage(undefined);
      setSaved(true);
    } catch (updateError) {
      setError(
        getAuthErrorMessage(updateError, "Unable to update your profile."),
      );
    } finally {
      setIsSaving(false);
    }
  };

  return (
    <form
      onSubmit={handleSubmit}
      className="rounded-3xl border border-[#20231e]/10 bg-white p-6 shadow-sm sm:p-9"
    >
      <div className="flex flex-col gap-6 border-b border-[#20231e]/10 pb-8 sm:flex-row sm:items-center">
        <div className="grid size-24 shrink-0 place-items-center overflow-hidden rounded-full bg-[#f0efe9] text-2xl font-semibold text-[#686b63]">
          {imagePreview ? (
            <img
              src={imagePreview}
              alt={`${user.firstName} ${user.lastName}`}
              className="size-full object-cover"
            />
          ) : (
            `${user.firstName.charAt(0)}${user.lastName.charAt(0)}`.toUpperCase()
          )}
        </div>
        <div>
          <h2 className="text-lg font-semibold">Profile photo</h2>
          <p className="mt-1 text-sm text-[#686b63]">
            JPG or PNG, up to 1 MB.
          </p>
          <label className="mt-3 inline-flex cursor-pointer rounded-full border border-[#20231e]/20 px-4 py-2 text-sm font-semibold transition hover:bg-[#f1f0eb]">
            Choose photo
            <input
              type="file"
              accept=".jpg,.jpeg,.png,image/jpeg,image/png"
              className="sr-only"
              onChange={(event) => {
                setProfileImage(event.target.files?.[0]);
                setSaved(false);
              }}
            />
          </label>
          {profileImage && (
            <button
              type="button"
              onClick={() => setProfileImage(undefined)}
              className="ml-3 text-sm font-medium underline underline-offset-4"
            >
              Remove selection
            </button>
          )}
        </div>
      </div>

      <div className="grid gap-5 py-8 sm:grid-cols-2">
        <label className="text-sm font-semibold">
          First name
          <input
            required
            minLength={3}
            maxLength={100}
            value={firstName}
            onChange={(event) => {
              setFirstName(event.target.value);
              setSaved(false);
            }}
            className="mt-2 min-h-12 w-full rounded-xl border border-[#20231e]/15 px-4 font-normal outline-none transition focus:border-[#20231e] focus:ring-2 focus:ring-[#20231e]/10"
          />
        </label>
        <label className="text-sm font-semibold">
          Last name
          <input
            required
            minLength={3}
            maxLength={100}
            value={lastName}
            onChange={(event) => {
              setLastName(event.target.value);
              setSaved(false);
            }}
            className="mt-2 min-h-12 w-full rounded-xl border border-[#20231e]/15 px-4 font-normal outline-none transition focus:border-[#20231e] focus:ring-2 focus:ring-[#20231e]/10"
          />
        </label>
        <label className="text-sm font-semibold sm:col-span-2">
          About you
          <textarea
            maxLength={1000}
            rows={5}
            value={description}
            onChange={(event) => {
              setDescription(event.target.value);
              setSaved(false);
            }}
            placeholder="Share a little about your skills and goals."
            className="mt-2 w-full resize-y rounded-xl border border-[#20231e]/15 px-4 py-3 font-normal outline-none transition focus:border-[#20231e] focus:ring-2 focus:ring-[#20231e]/10"
          />
          <span className="mt-1 block text-right text-xs font-normal text-[#686b63]">
            {description.length}/1000
          </span>
        </label>
        <label className="text-sm font-semibold sm:col-span-2">
          Username
          <input
            readOnly
            value={user.userName}
            className="mt-2 min-h-12 w-full rounded-xl border border-[#20231e]/10 bg-[#f1f0eb] px-4 font-normal text-[#686b63]"
          />
        </label>
        <label className="text-sm font-semibold sm:col-span-2">
          Email address
          <input
            readOnly
            value={user.emailId}
            className="mt-2 min-h-12 w-full rounded-xl border border-[#20231e]/10 bg-[#f1f0eb] px-4 font-normal text-[#686b63]"
          />
          <span className="mt-1 block text-xs font-normal text-[#686b63]">
            {user.isEmailVerified
              ? "Verified email address; it cannot be changed here."
              : "Email address cannot be changed here."}
          </span>
        </label>
      </div>

      <div className="flex flex-col items-start gap-4 border-t border-[#20231e]/10 pt-6 sm:flex-row sm:items-center">
        <button
          type="submit"
          disabled={isSaving}
          className="min-h-12 rounded-full bg-[#20231e] px-6 py-3 text-sm font-semibold text-white transition hover:bg-[#383c32] disabled:cursor-not-allowed disabled:opacity-60"
        >
          {isSaving ? "Saving…" : "Save changes"}
        </button>
        {saved && (
          <p role="status" className="text-sm font-medium text-green-700">
            Your profile has been updated.
          </p>
        )}
        {error && (
          <p role="alert" className="text-sm font-medium text-red-700">
            {error}
          </p>
        )}
      </div>
    </form>
  );
};

const ProfilePage = () => {
  const dispatch = useAppDispatch();
  const auth = useAppSelector((state) => state.auth);

  if (auth.status === "unauthenticated") {
    return <Navigate to="/login" replace />;
  }

  return (
    <div className="min-h-screen bg-[#fbfaf7] text-[#20231e]">
      <Navbar />
      <main className="mx-auto max-w-4xl px-5 py-12 sm:px-8 sm:py-16">
        <p className="text-xs font-semibold uppercase tracking-[0.18em] text-[#85887f]">
          Your account
        </p>
        <h1 className="mt-3 text-3xl font-semibold tracking-[-0.055em] sm:text-4xl">
          Your profile
        </h1>
        <p className="mt-3 mb-8 text-sm leading-6 text-[#686b63]">
          View and update the details other SkillSathi members see about you.
        </p>
        {auth.status === "authenticated" && auth.user ? (
          <ProfileEditor key={auth.user.id} user={auth.user} />
        ) : auth.status === "failed" ? (
          <div
            role="alert"
            className="rounded-2xl border border-red-200 bg-white p-6 text-sm text-red-700"
          >
            <p>{auth.error ?? "Unable to load your profile."}</p>
            <button
              type="button"
              onClick={() => void dispatch(fetchCurrentUser({ force: true }))}
              className="mt-4 font-semibold underline underline-offset-4"
            >
              Try again
            </button>
          </div>
        ) : (
          <p role="status" className="rounded-2xl bg-white p-6 text-sm">
            Loading your profile…
          </p>
        )}
      </main>
    </div>
  );
};

export default ProfilePage;
