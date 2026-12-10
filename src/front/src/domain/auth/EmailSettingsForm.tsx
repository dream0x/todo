import { zodResolver } from "@hookform/resolvers/zod";
import { isAxiosError } from "axios";
import { useForm } from "react-hook-form";
import { Button, Text, YStack } from "tamagui";
import { z } from "zod";
import { emailSchema } from "@/domain/auth/AuthForm";
import { useAuthStore } from "@/domain/auth/auth.store";
import FormInputField from "@/domain/common/FormInputField";

const formSchema = z.object({
	email: emailSchema,
	currentPassword: z.string().min(1, "現在のパスワードを入力してください"),
});

type EmailValues = z.infer<typeof formSchema>;

export default function EmailSettingsForm() {
	const user = useAuthStore((state) => state.user);
	const updateEmail = useAuthStore((state) => state.updateEmail);

	const {
		control,
		handleSubmit,
		setError,
		setValue,
		formState: { errors, isSubmitting, isSubmitSuccessful },
	} = useForm<EmailValues>({
		resolver: zodResolver(formSchema),
		defaultValues: { email: user?.email ?? "", currentPassword: "" },
	});

	const onSubmit = async (values: EmailValues) => {
		try {
			await updateEmail(values);
			setValue("currentPassword", "");
		} catch (error) {
			const status = isAxiosError(error) ? error.response?.status : undefined;
			setError("root", {
				message:
					status === 409
						? "このメールアドレスは既に登録されています"
						: status === 400
							? "現在のパスワードが正しくありません"
							: "メールアドレスの変更に失敗しました",
			});
		}
	};

	return (
		<YStack gap="$2.5">
			<FormInputField
				control={control}
				name="email"
				label="新しいメールアドレス"
				placeholder="you@example.com"
				keyboardType="email-address"
				autoCapitalize="none"
				error={errors.email?.message}
			/>

			<FormInputField
				control={control}
				name="currentPassword"
				label="現在のパスワード"
				secureTextEntry
				error={errors.currentPassword?.message}
			/>

			{errors.root && <Text color="red">{errors.root.message}</Text>}
			{isSubmitSuccessful && <Text>メールアドレスを変更しました</Text>}

			<Button
				theme="inverse"
				onPress={() => void handleSubmit(onSubmit)()}
				disabled={isSubmitting}
			>
				<Text>メールアドレスを変更</Text>
			</Button>
		</YStack>
	);
}
