export type User = {
	id: string;
	email: string;
};

export type AuthStatus = "loading" | "authenticated" | "unauthenticated";

export type LoginRequest = {
	email: string;
	password: string;
};

export type AuthResponse = {
	token: string;
	user: User;
};

export type AuthState = {
	status: AuthStatus;
	user: User | null;
	init: () => Promise<void>;
	login: (input: LoginRequest) => Promise<void>;
	signup: (input: LoginRequest) => Promise<void>;
	logout: () => Promise<void>;
};
