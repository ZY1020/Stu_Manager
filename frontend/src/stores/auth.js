import { computed, ref } from 'vue';
import { defineStore } from 'pinia';
import { authApi } from '../api/modules';

const STORAGE_TOKEN_KEY = 'sms-token';
const STORAGE_USER_KEY = 'sms-user';

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem(STORAGE_TOKEN_KEY) || '');
  const user = ref(loadUser());

  const isLoggedIn = computed(() => Boolean(token.value));
  const permissions = computed(() => user.value?.permissions || []);

  async function login(form) {
    const result = await authApi.login(form);
    token.value = result.data.token;
    user.value = result.data.user;
    persist();
    return result.data;
  }

  async function logout() {
    try {
      if (token.value) {
        await authApi.logout();
      }
    } finally {
      clear();
    }
  }

  async function refreshProfile() {
    if (!token.value) {
      return null;
    }
    const result = await authApi.profile();
    user.value = result.data;
    persist();
    return user.value;
  }

  function hasPermission(permission) {
    return permissions.value.includes(permission);
  }

  function clear() {
    token.value = '';
    user.value = null;
    localStorage.removeItem(STORAGE_TOKEN_KEY);
    localStorage.removeItem(STORAGE_USER_KEY);
  }

  function persist() {
    localStorage.setItem(STORAGE_TOKEN_KEY, token.value);
    localStorage.setItem(STORAGE_USER_KEY, JSON.stringify(user.value));
  }

  return {
    token,
    user,
    isLoggedIn,
    permissions,
    login,
    logout,
    refreshProfile,
    hasPermission,
    clear,
  };
});

function loadUser() {
  const raw = localStorage.getItem(STORAGE_USER_KEY);
  if (!raw) {
    return null;
  }
  try {
    return JSON.parse(raw);
  } catch {
    return null;
  }
}
