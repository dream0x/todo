import { z } from "zod";
import AuthForm, { emailSchema } from "@/domain/auth/AuthForm";
import { useAuthStore } from "@/domain/auth/auth.store";

const formSchema = z.object({
	email: emailSchema,
	password: z.string().min(1, "パスワードを入力してください"),
});

export default function LoginForm() {
	const login = useAuthStore((state) => state.login);

	return (
		<AuthForm
			schema={formSchema}
			passwordLabel="パスワード"
			submitLabel="ログイン"
			switchLabel="新規登録はこちら"
			switchHref="/signup"
			onSubmit={login}
			errorMessage={(status) =>
				status === 401
					? "メールアドレスまたはパスワードが正しくありません"
					: "ログインに失敗しました"
			}
		/>
	);
}
