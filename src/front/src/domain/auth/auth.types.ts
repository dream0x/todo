export type User = {
	id: string;
	email: string;
	name: string | null;
	iconImage: string | null;
};

export type AuthStatus = "loading" | "authenticated" | "unauthenticated";

export type LoginRequest = {
	email: string;
	password: string;
};

export type SignupRequest = LoginRequest & {
	name?: string;
	iconImage?: string | null;
};

export type UpdateProfileRequest = {
	name: string | null;
	iconImage: string | null;
};

export type UpdateEmailRequest = {
	email: string;
	currentPassword: string;
};

export type UpdatePasswordRequest = {
	currentPassword: string;
	newPassword: string;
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
	signup: (input: SignupRequest) => Promise<void>;
	logout: () => Promise<void>;
	updateProfile: (input: UpdateProfileRequest) => Promise<void>;
	updateEmail: (input: UpdateEmailRequest) => Promise<void>;
	updatePassword: (input: UpdatePasswordRequest) => Promise<void>;
};
