interface OtpInputProps {
  value: string[];
  onChange: (digits: string[]) => void;
  disabled?: boolean;
  idPrefix?: string;
}

const OtpInput = ({
  value,
  onChange,
  disabled = false,
  idPrefix = "otp",
}: OtpInputProps) => {
  const handleChange = (index: number, inputValue: string) => {
    const digit = inputValue.replace(/\D/g, "").slice(-1);
    const nextDigits = [...value];
    nextDigits[index] = digit;
    onChange(nextDigits);

    if (digit && index < 5) {
      document.getElementById(`${idPrefix}-${index + 1}`)?.focus();
    }
  };

  const handleKeyDown = (
    index: number,
    event: React.KeyboardEvent<HTMLInputElement>,
  ) => {
    if (event.key === "Backspace" && !value[index] && index > 0) {
      event.preventDefault();
      document.getElementById(`${idPrefix}-${index - 1}`)?.focus();
    }
  };

  const handlePaste = (event: React.ClipboardEvent<HTMLDivElement>) => {
    event.preventDefault();
    const digits = event.clipboardData
      .getData("text")
      .replace(/\D/g, "")
      .slice(0, 6);

    if (digits) {
      const nextDigits = Array.from(
        { length: 6 },
        (_, index) => digits[index] ?? "",
      );
      onChange(nextDigits);
      document
        .getElementById(`${idPrefix}-${Math.min(digits.length, 5)}`)
        ?.focus();
    }
  };

  return (
    <div className="space-y-3" onPaste={handlePaste}>
      <label className="block text-sm font-semibold">
        Verification code
      </label>
      <div className="grid grid-cols-6 gap-2 sm:gap-3">
        {Array.from({ length: 6 }).map((_, index) => (
          <input
            key={index}
            id={`${idPrefix}-${index}`}
            name={`${idPrefix}-${index}`}
            type="text"
            inputMode="numeric"
            maxLength={1}
            pattern="[0-9]"
            aria-label={`Verification code digit ${index + 1}`}
            value={value[index] ?? ""}
            autoComplete={index === 0 ? "one-time-code" : "off"}
            required
            disabled={disabled}
            onChange={(event) => handleChange(index, event.target.value)}
            onKeyDown={(event) => handleKeyDown(index, event)}
            className="h-14 w-full rounded-xl border border-black/15 bg-white text-center text-xl font-semibold text-black outline-none hover:border-black/30 focus:border-black focus:ring-2 focus:ring-black/10 disabled:cursor-not-allowed disabled:opacity-50"
          />
        ))}
      </div>
    </div>
  );
};

export default OtpInput;
