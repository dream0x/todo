import AsyncStorage from "@react-native-async-storage/async-storage";
import { isAxiosError } from "axios";
import { create } from "zustand";
import type { AuthResponse, AuthState, User } from "@/domain/auth/auth.types";
import { apiClient as client } from "@/domain/common/api.client";
import { useProjectStore } from "@/domain/project/project.store";
import { useTagStore } from "@/domain/tag/tag.store";
import { useTodoStore } from "@/domain/todo/todo.store";

const TOKEN_KEY = "auth.token";

const applyToken = (token: string | null) => {
	if (token) {
		client.defaults.headers.common.Authorization = `Bearer ${token}`;
	} else {
		delete client.defaults.headers.common.Authorization;
	}
};

const clearUserData = () => {
	useTodoStore.setState({ todos: [] });
	useTagStore.setState({ tags: [] });
	useProjectStore.setState({ projects: [], selectedProjectId: null });
};

export const useAuthStore = create<AuthState>()((set) => {
	const startSession = async ({ token, user }: AuthResponse) => {
		await AsyncStorage.setItem(TOKEN_KEY, token);
		applyToken(token);
		set({ status: "authenticated", user });
	};

	const logout = async () => {
		await AsyncStorage.removeItem(TOKEN_KEY);
		applyToken(null);
		clearUserData();
		set({ status: "unauthenticated", user: null });
	};

	return {
		status: "loading",
		user: null,

		init: async () => {
			const token = await AsyncStorage.getItem(TOKEN_KEY);
			if (!token) {
				set({ status: "unauthenticated" });
				return;
			}

			applyToken(token);
			try {
				const { data } = await client.get<User>("/auth/me");
				set({ status: "authenticated", user: data });
			} catch {
				await logout();
			}
		},

		login: async (input) => {
			const { data } = await client.post<AuthResponse>("/auth/login", input);
			await startSession(data);
		},

		signup: async (input) => {
			const { data } = await client.post<AuthResponse>("/auth/signup", input);
			await startSession(data);
		},

		logout,

		updateProfile: async (input) => {
			const { data } = await client.patch<User>("/auth/me/profile", input);
			set({ user: data });
		},

		updateEmail: async (input) => {
			const { data } = await client.patch<User>("/auth/me/email", input);
			set({ user: data });
		},

		updatePassword: async (input) => {
			await client.patch("/auth/me/password", input);
		},
	};
});

// セッション中に401が返ったら(トークン失効など)ログイン画面へ戻す
client.interceptors.response.use(undefined, (error) => {
	const { status } = useAuthStore.getState();
	if (
		isAxiosError(error) &&
		error.response?.status === 401 &&
		status === "authenticated"
	) {
		void useAuthStore.getState().logout();
	}
	return Promise.reject(error);
});
