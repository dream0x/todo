import { z } from "zod";
import AuthForm, { emailSchema } from "@/domain/auth/AuthForm";
import { useAuthStore } from "@/domain/auth/auth.store";

const formSchema = z.object({
	email: emailSchema,
	password: z
		.string()
		.min(8, "パスワードは8文字以上で入力してください")
		.max(72, "パスワードは72文字以内で入力してください"),
});

export default function SignupForm() {
	const signup = useAuthStore((state) => state.signup);

	return (
		<AuthForm
			schema={formSchema}
			passwordLabel="パスワード(8文字以上)"
			submitLabel="新規登録"
			switchLabel="ログインはこちら"
			switchHref="/login"
			onSubmit={signup}
			errorMessage={(status) =>
				status === 409
					? "このメールアドレスは既に登録されています"
					: "新規登録に失敗しました"
			}
		/>
	);
}
