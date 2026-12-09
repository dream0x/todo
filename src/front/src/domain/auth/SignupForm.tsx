import { zodResolver } from "@hookform/resolvers/zod";
import { isAxiosError } from "axios";
import { useRouter } from "expo-router";
import { useForm } from "react-hook-form";
import { Button, Text, YStack } from "tamagui";
import { z } from "zod";
import { useAuthStore } from "@/domain/auth/auth.store";
import FormInputField from "@/domain/common/FormInputField";

const formSchema = z.object({
	email: z
		.string()
		.trim()
		.pipe(z.email("正しいメールアドレスを入力してください")),
	password: z
		.string()
		.min(8, "パスワードは8文字以上で入力してください")
		.max(72, "パスワードは72文字以内で入力してください"),
});

type FormValues = z.infer<typeof formSchema>;

export default function SignupForm() {
	const router = useRouter();
	const signup = useAuthStore((state) => state.signup);

	const {
		control,
		handleSubmit,
		setError,
		formState: { errors, isSubmitting },
	} = useForm<FormValues>({
		resolver: zodResolver(formSchema),
		defaultValues: { email: "", password: "" },
	});

	const onSubmit = async (values: FormValues) => {
		try {
			await signup(values);
		} catch (error) {
			const conflict = isAxiosError(error) && error.response?.status === 409;
			setError("root", {
				message: conflict
					? "このメールアドレスは既に登録されています"
					: "新規登録に失敗しました",
			});
		}
	};

	return (
		<YStack gap="$2.5">
			<FormInputField
				control={control}
				name="email"
				label="メールアドレス"
				placeholder="you@example.com"
				keyboardType="email-address"
				autoCapitalize="none"
				error={errors.email?.message}
			/>

			<FormInputField
				control={control}
				name="password"
				label="パスワード(8文字以上)"
				secureTextEntry
				error={errors.password?.message}
			/>

			{errors.root && <Text color="red">{errors.root.message}</Text>}

			<Button
				theme="inverse"
				onPress={() => void handleSubmit(onSubmit)()}
				disabled={isSubmitting}
			>
				<Text>新規登録</Text>
			</Button>

			<Button onPress={() => router.replace("/login")}>
				<Text>ログインはこちら</Text>
			</Button>
		</YStack>
	);
}
