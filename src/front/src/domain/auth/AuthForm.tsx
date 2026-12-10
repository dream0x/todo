import { zodResolver } from "@hookform/resolvers/zod";
import { isAxiosError } from "axios";
import { type Href, useRouter } from "expo-router";
import type { ReactNode } from "react";
import type { Control, FieldErrors } from "react-hook-form";
import { useForm } from "react-hook-form";
import { Button, Text, YStack } from "tamagui";
import { z } from "zod";
import FormInputField from "@/domain/common/FormInputField";

export const emailSchema = z
	.string()
	.trim()
	.pipe(z.email("正しいメールアドレスを入力してください"));

export type AuthFormValues = {
	email: string;
	password: string;
	name?: string;
	iconImage?: string | null;
};

type AuthFormProps = {
	schema: z.ZodType<AuthFormValues, AuthFormValues>;
	passwordLabel: string;
	submitLabel: string;
	switchLabel: string;
	switchHref: Href;
	onSubmit: (values: AuthFormValues) => Promise<void>;
	errorMessage: (status: number | undefined) => string;
	renderLeadingFields?: (
		control: Control<AuthFormValues>,
		errors: FieldErrors<AuthFormValues>,
	) => ReactNode;
};

export default function AuthForm(props: AuthFormProps) {
	const router = useRouter();

	const {
		control,
		handleSubmit,
		setError,
		formState: { errors, isSubmitting },
	} = useForm<AuthFormValues>({
		resolver: zodResolver(props.schema),
		defaultValues: { email: "", password: "", name: "", iconImage: null },
	});

	const onSubmit = async (values: AuthFormValues) => {
		try {
			await props.onSubmit(values);
		} catch (error) {
			const status = isAxiosError(error) ? error.response?.status : undefined;
			setError("root", { message: props.errorMessage(status) });
		}
	};

	return (
		<YStack gap="$2.5">
			{props.renderLeadingFields?.(control, errors)}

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
				label={props.passwordLabel}
				secureTextEntry
				error={errors.password?.message}
			/>

			{errors.root && <Text color="red">{errors.root.message}</Text>}

			<Button
				theme="inverse"
				onPress={() => void handleSubmit(onSubmit)()}
				disabled={isSubmitting}
			>
				<Text>{props.submitLabel}</Text>
			</Button>

			<Button onPress={() => router.replace(props.switchHref)}>
				<Text>{props.switchLabel}</Text>
			</Button>
		</YStack>
	);
}
