// Root widget. Routing is fully data-driven via AppRouter; as each feature
// lands, its route entry is added there and this file does not change —
// mirrors Flutter's app/app.dart. Providers (React Query, router, toasts)
// are wired here once for the whole app.
import { useEffect } from 'react';
import { BrowserRouter } from 'react-router-dom';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { Toaster } from 'react-hot-toast';
import AppRouter from './router/AppRouter';
import { useAuthStore } from './store/authStore';

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      retry: false,
      refetchOnWindowFocus: false,
    },
  },
});

export default function App() {
  const hydrate = useAuthStore((s) => s.hydrate);

  // Restores the session from secure storage on boot — the web equivalent
  // of Flutter's initialBinding running before the first route resolves.
  useEffect(() => {
    hydrate();
  }, [hydrate]);

  return (
    <QueryClientProvider client={queryClient}>
      <BrowserRouter>
        <AppRouter />
      </BrowserRouter>
      <Toaster position="top-center" toastOptions={{ duration: 4000 }} />
    </QueryClientProvider>
  );
}
