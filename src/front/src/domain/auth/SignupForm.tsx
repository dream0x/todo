import { Controller } from "react-hook-form";
import { z } from "zod";
import AuthForm, { emailSchema } from "@/domain/auth/AuthForm";
import { useAuthStore } from "@/domain/auth/auth.store";
import AvatarPicker from "@/domain/common/AvatarPicker";
import FormInputField from "@/domain/common/FormInputField";

const formSchema = z.object({
	name: z.string().trim().max(50, "名前は50文字以内で入力してください"),
	iconImage: z.string().nullable(),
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
			renderLeadingFields={(control, errors) => (
				<>
					<Controller
						control={control}
						name="iconImage"
						render={({ field: { value, onChange } }) => (
							<AvatarPicker value={value ?? null} onChange={onChange} />
						)}
					/>
					<FormInputField
						control={control}
						name="name"
						label="名前(任意)"
						placeholder="未入力の場合はメールアドレスを表示します"
						error={errors.name?.message}
					/>
				</>
			)}
		/>
	);
}
