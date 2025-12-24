import { useForm } from 'react-hook-form';
import { Link } from 'react-router-dom';
import { useLogin } from '@/hooks';
import { Button, Input, Card } from '@/components/common';
import type { LoginDTO } from '@/types';

export const LoginPage = () => {
  const { register, handleSubmit, formState: { errors } } = useForm<LoginDTO>();
  const login = useLogin();

  const onSubmit = (data: LoginDTO) => {
    login.mutate(data);
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-gray-50 px-4">
      <Card className="w-full max-w-md">
        <div className="text-center mb-8">
          <h1 className="text-3xl font-bold text-gray-900 mb-2">
            Project Task Management
          </h1>
          <p className="text-gray-600">Sign in to your account</p>
        </div>

        <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
          <Input
            label="Username"
            {...register('username', { required: 'Username is required' })}
            error={errors.username?.message}
            placeholder="Enter your username"
            autoFocus
          />

          <Input
            label="Password"
            type="password"
            {...register('password', { required: 'Password is required' })}
            error={errors.password?.message}
            placeholder="Enter your password"
          />

          {login.isError && (
            <div className="bg-red-50 border border-red-200 text-red-800 px-4 py-3 rounded-lg text-sm">
              Invalid username or password
            </div>
          )}

          <Button
            type="submit"
            variant="primary"
            fullWidth
            isLoading={login.isPending}
          >
            Sign In
          </Button>
        </form>

        <div className="mt-6 text-center">
          <p className="text-sm text-gray-600">
            Don't have an account?{' '}
            <Link to="/register" className="text-blue-600 hover:text-blue-700 font-medium">
              Register here
            </Link>
          </p>
        </div>

        <div className="mt-8 pt-6 border-t border-gray-200">
          <p className="text-xs text-gray-500 text-center mb-2">Demo Accounts:</p>
          <div className="text-xs text-gray-600 space-y-1">
            <p>Admin: username: <code className="bg-gray-100 px-2 py-1 rounded">admin</code> / password: <code className="bg-gray-100 px-2 py-1 rounded">admin123</code></p>
            <p>User: username: <code className="bg-gray-100 px-2 py-1 rounded">user</code> / password: <code className="bg-gray-100 px-2 py-1 rounded">user123</code></p>
          </div>
        </div>
      </Card>
    </div>
  );
};

