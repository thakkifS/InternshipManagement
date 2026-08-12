export const patterns = {
  name: /^[\p{L} .'-]{2,100}$/u,
  internId: /^[A-Za-z0-9_-]{3,30}$/,
  phone: /^\+?[0-9 ()-]{7,20}$/,
  url: /^https?:\/\/.+/i,
};

export function validateAuth(form, register) {
  const errors = {};
  if (register && !patterns.name.test(form.fullName.trim())) errors.fullName = 'Enter a valid full name (2–100 characters).';
  if (!/^\S+@\S+\.\S+$/.test(form.email.trim())) errors.email = 'Enter a valid email address.';
  if (form.password.length < 6) errors.password = 'Password must contain at least 6 characters.';
  if (form.password.length > 72) errors.password = 'Password cannot exceed 72 characters.';
  if (register && !patterns.internId.test(form.internId.trim())) errors.internId = 'Use 3–30 letters, numbers, hyphens, or underscores.';
  if (register && form.university.trim().length < 2) errors.university = 'University is required.';
  if (register && form.phone && !patterns.phone.test(form.phone.trim())) errors.phone = 'Enter a valid phone number.';
  return errors;
}
