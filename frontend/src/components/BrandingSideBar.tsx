/**
 * Branding Side Bar used in Login and Registration Page
 * Verified by: Shrey Chamoli
 */

const BrandingSideBar = () => {
  return (
    <aside className="relative hidden overflow-hidden bg-black p-12 text-white lg:flex lg:flex-col lg:justify-between xl:p-16">
      <div
        aria-hidden="true"
        className="pointer-events-none absolute -right-36 top-1/4 size-145 rounded-full border border-white/10"
      />
      <div
        aria-hidden="true"
        className="pointer-events-none absolute -right-20 top-[32%] size-105 rounded-full border border-white/10"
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
          Validate your skills, exchange professional guidance, and prepare for
          interviews with AI.
        </p>
      </div>
      <p className="text-xs text-white/40">Welcome back to SkillSathi.</p>
    </aside>
  );
};

export default BrandingSideBar;
