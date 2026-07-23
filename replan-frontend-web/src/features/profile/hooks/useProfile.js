// Drives the Profile & Settings page: loading the current user and saving
// edits. Depends only on apiAuthService (imported directly, matching the
// Flutter source's ProfileBinding which wires the same AuthRepository the
// Login feature uses — Profile has no repository of its own). Mirrors
// Flutter's features/profile/controllers/profile_controller.dart.
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import toast from 'react-hot-toast';
import { apiAuthService } from '../../auth/services/apiAuthService';
import { useAuthStore } from '../../../store/authStore';

export function useProfile() {
  return useQuery({
    queryKey: ['current-user'],
    queryFn: () => apiAuthService.getCurrentUser(),
  });
}

export function useSaveProfile() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (payload) => apiAuthService.updateProfile(payload),
    onSuccess: (updated) => {
      queryClient.setQueryData(['current-user'], updated);
      useAuthStore.getState().setEmployee(updated);
      toast.success('Profile updated successfully.');
    },
    onError: (err) => {
      toast.error(err?.message ?? 'Something went wrong. Please try again.');
    },
  });
}
