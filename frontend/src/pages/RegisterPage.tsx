import { useForm } from 'react-hook-form';
import { Link } from 'react-router-dom';
import { useRegister } from '@/hooks';
import { Button, Input, Card } from '@/components/common';
import type { RegisterDTO } from '@/types';

interface RegisterFormData extends RegisterDTO {
  confirmPassword: string;
}

export const RegisterPage = () => {
  const { register: formRegister, handleSubmit, watch, formState: { errors } } = useForm<RegisterFormData>();
  const registerMutation = useRegister();

  const password = watch('password');

  const onSubmit = (data: RegisterFormData) => {
    const { confirmPassword, ...registerData } = data;
    registerMutation.mutate({ ...registerData, roles: ['ROLE_USER'] });
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-gray-50 px-4">
      <Card className="w-full max-w-md">
        <div className="text-center mb-8">
          <h1 className="text-3xl font-bold text-gray-900 mb-2">
            Create Account
          </h1>
          <p className="text-gray-600">Register for a new account</p>
        </div>

        <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
          <Input
            label="Username"
            {...formRegister('username', {
              required: 'Username is required',
              minLength: { value: 3, message: 'Username must be at least 3 characters' }
            })}
            error={errors.username?.message}
            placeholder="Choose a username"
            autoFocus
          />

          <Input
            label="Password"
            type="password"
            {...formRegister('password', {
              required: 'Password is required',
              minLength: { value: 6, message: 'Password must be at least 6 characters' }
            })}
            error={errors.password?.message}
            placeholder="Choose a password"
          />

          <Input
            label="Confirm Password"
            type="password"
            {...formRegister('confirmPassword', {
              required: 'Please confirm your password',
              validate: value => value === password || 'Passwords do not match'
            })}
            error={errors.confirmPassword?.message}
            placeholder="Confirm your password"
          />

          {registerMutation.isError && (
            <div className="bg-red-50 border border-red-200 text-red-800 px-4 py-3 rounded-lg text-sm">
              Registration failed. Username may already exist.
            </div>
          )}

          {registerMutation.isSuccess && (
            <div className="bg-green-50 border border-green-200 text-green-800 px-4 py-3 rounded-lg text-sm">
              Registration successful! Redirecting to login...
            </div>
          )}

          <Button
            type="submit"
            variant="primary"
            fullWidth
            isLoading={registerMutation.isPending}
          >
            Create Account
          </Button>
        </form>

        <div className="mt-6 text-center">
          <p className="text-sm text-gray-600">
            Already have an account?{' '}
            <Link to="/login" className="text-blue-600 hover:text-blue-700 font-medium">
              Sign in here
            </Link>
          </p>
        </div>
      </Card>
    </div>
  );
};

