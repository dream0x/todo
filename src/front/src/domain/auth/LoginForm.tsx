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
	password: z.string().min(1, "パスワードを入力してください"),
});

type FormValues = z.infer<typeof formSchema>;

export default function LoginForm() {
	const router = useRouter();
	const login = useAuthStore((state) => state.login);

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
			await login(values);
		} catch (error) {
			const unauthorized =
				isAxiosError(error) && error.response?.status === 401;
			setError("root", {
				message: unauthorized
					? "メールアドレスまたはパスワードが正しくありません"
					: "ログインに失敗しました",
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
				label="パスワード"
				secureTextEntry
				error={errors.password?.message}
			/>

			{errors.root && <Text color="red">{errors.root.message}</Text>}

			<Button
				theme="inverse"
				onPress={() => void handleSubmit(onSubmit)()}
				disabled={isSubmitting}
			>
				<Text>ログイン</Text>
			</Button>

			<Button onPress={() => router.replace("/signup")}>
				<Text>新規登録はこちら</Text>
			</Button>
		</YStack>
	);
}
