import { zodResolver } from "@hookform/resolvers/zod";
import { isAxiosError } from "axios";
import { useForm } from "react-hook-form";
import { Button, Text, YStack } from "tamagui";
import { z } from "zod";
import { useAuthStore } from "@/domain/auth/auth.store";
import FormInputField from "@/domain/common/FormInputField";

const formSchema = z.object({
	currentPassword: z.string().min(1, "現在のパスワードを入力してください"),
	newPassword: z
		.string()
		.min(8, "パスワードは8文字以上で入力してください")
		.max(72, "パスワードは72文字以内で入力してください"),
});

type PasswordValues = z.infer<typeof formSchema>;

export default function PasswordSettingsForm() {
	const updatePassword = useAuthStore((state) => state.updatePassword);

	const {
		control,
		handleSubmit,
		setError,
		setValue,
		formState: { errors, isSubmitting, isSubmitSuccessful },
	} = useForm<PasswordValues>({
		resolver: zodResolver(formSchema),
		defaultValues: { currentPassword: "", newPassword: "" },
	});

	const onSubmit = async (values: PasswordValues) => {
		try {
			await updatePassword(values);
			setValue("currentPassword", "");
			setValue("newPassword", "");
		} catch (error) {
			const status = isAxiosError(error) ? error.response?.status : undefined;
			setError("root", {
				message:
					status === 400
						? "現在のパスワードが正しくありません"
						: "パスワードの変更に失敗しました",
			});
		}
	};

	return (
		<YStack gap="$2.5">
			<FormInputField
				control={control}
				name="currentPassword"
				label="現在のパスワード"
				secureTextEntry
				error={errors.currentPassword?.message}
			/>

			<FormInputField
				control={control}
				name="newPassword"
				label="新しいパスワード(8文字以上)"
				secureTextEntry
				error={errors.newPassword?.message}
			/>

			{errors.root && <Text color="red">{errors.root.message}</Text>}
			{isSubmitSuccessful && <Text>パスワードを変更しました</Text>}

			<Button
				theme="inverse"
				onPress={() => void handleSubmit(onSubmit)()}
				disabled={isSubmitting}
			>
				<Text>パスワードを変更</Text>
			</Button>
		</YStack>
	);
}
