import { Text, YStack } from "tamagui";
import LoginForm from "@/domain/auth/LoginForm";

export default function Login() {
	return (
		<YStack flex={1} justifyContent="center" padding="$4" gap="$4">
			<Text fontSize="$8" fontWeight="bold">
				ログイン
			</Text>
			<LoginForm />
		</YStack>
	);
}
