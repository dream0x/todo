import { zodResolver } from "@hookform/resolvers/zod";
import { Controller, useForm } from "react-hook-form";
import { Button, Text, YStack } from "tamagui";
import { z } from "zod";
import { useAuthStore } from "@/domain/auth/auth.store";
import AvatarPicker from "@/domain/common/AvatarPicker";
import FormInputField from "@/domain/common/FormInputField";

const formSchema = z.object({
	name: z.string().trim().max(50, "名前は50文字以内で入力してください"),
	iconImage: z.string().nullable(),
});

type ProfileValues = z.infer<typeof formSchema>;

export default function ProfileSettingsForm() {
	const user = useAuthStore((state) => state.user);
	const updateProfile = useAuthStore((state) => state.updateProfile);

	const {
		control,
		handleSubmit,
		setError,
		formState: { errors, isSubmitting, isSubmitSuccessful },
	} = useForm<ProfileValues>({
		resolver: zodResolver(formSchema),
		defaultValues: {
			name: user?.name ?? "",
			iconImage: user?.iconImage ?? null,
		},
	});

	const onSubmit = async (values: ProfileValues) => {
		try {
			await updateProfile({
				name: values.name || null,
				iconImage: values.iconImage,
			});
		} catch {
			setError("root", { message: "プロフィールの更新に失敗しました" });
		}
	};

	return (
		<YStack gap="$2.5">
			<Controller
				control={control}
				name="iconImage"
				render={({ field: { value, onChange } }) => (
					<AvatarPicker value={value} onChange={onChange} />
				)}
			/>

			<FormInputField
				control={control}
				name="name"
				label="名前"
				placeholder="未入力の場合はメールアドレスを表示します"
				error={errors.name?.message}
			/>

			{errors.root && <Text color="red">{errors.root.message}</Text>}
			{isSubmitSuccessful && <Text>プロフィールを更新しました</Text>}

			<Button
				theme="inverse"
				onPress={() => void handleSubmit(onSubmit)()}
				disabled={isSubmitting}
			>
				<Text>プロフィールを保存</Text>
			</Button>
		</YStack>
	);
}
