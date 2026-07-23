// The sign-in form: fields, keep-signed-in row, submit button and the
// security footer note (docs/design/Frame.png). No API calls happen here —
// every action delegates to useLogin. Validation mirrors Flutter's
// LoginController.validateEmail/validatePassword exactly.
import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { useNavigate } from 'react-router-dom';
import { Mail, Lock, Eye, EyeOff } from 'lucide-react';
import toast from 'react-hot-toast';
import AuthTextField from './AuthTextField';
import AuthPrimaryButton from './AuthPrimaryButton';
import { useLogin } from '../hooks/useLogin';
import { ROUTES } from '../../../constants/routes';

const EMAIL_PATTERN = /^[^@\s]+@[^@\s]+\.[^@\s]+$/;

export default function LoginForm() {
  const navigate = useNavigate();
  const login = useLogin();
  const [obscurePassword, setObscurePassword] = useState(true);
  const {
    register,
    handleSubmit,
    watch,
    setValue,
    formState: { errors },
  } = useForm({ defaultValues: { email: '', password: '', keepSignedIn: true } });

  const keepSignedIn = watch('keepSignedIn');

  const onSubmit = async (values) => {
    try {
      await login.mutateAsync(values);
      navigate(ROUTES.cases, { replace: true });
    } catch (err) {
      toast.error(err?.message ?? 'Something went wrong. Please try again.');
    }
  };

  return (
    <form onSubmit={handleSubmit(onSubmit)} noValidate className="flex flex-col items-stretch">
      <AuthTextField
        label="Work email"
        hintText="name@bankjo.com"
        prefixIcon={Mail}
        type="email"
        autoComplete="email"
        error={errors.email?.message}
        {...register('email', {
          required: 'Work email is required',
          validate: (value) => EMAIL_PATTERN.test(value.trim()) || 'Enter a valid email address',
        })}
      />

      <div className="h-5" />

      <AuthTextField
        label="Password"
        hintText="Enter your password"
        prefixIcon={Lock}
        type={obscurePassword ? 'password' : 'text'}
        autoComplete="current-password"
        error={errors.password?.message}
        suffixIcon={
          <button
            type="button"
            onClick={() => setObscurePassword((v) => !v)}
            className="text-text-muted"
            tabIndex={-1}
          >
            {obscurePassword ? <Eye size={20} /> : <EyeOff size={20} />}
          </button>
        }
        {...register('password', {
          required: 'Password is required',
          minLength: { value: 6, message: 'Password must be at least 6 characters' },
        })}
      />

      <div className="mt-4 flex items-center justify-between">
        <label className="flex cursor-pointer items-center gap-2 text-sm text-text-primary">
          <input
            type="checkbox"
            checked={keepSignedIn}
            onChange={(e) => setValue('keepSignedIn', e.target.checked)}
            className="h-4 w-4 rounded border-border accent-accent"
          />
          Keep me signed in
        </label>
        <span className="text-sm font-semibold text-accent">Forgot password?</span>
      </div>

      <div className="h-6" />

      <AuthPrimaryButton label="Sign in" isLoading={login.isPending} />

      <div className="mt-4 flex items-center justify-center gap-1.5">
        <Lock size={14} className="text-text-muted" />
        <span className="text-xs text-text-secondary">Secure sign-in · all access is logged</span>
      </div>
    </form>
  );
}
