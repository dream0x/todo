import { Text, YStack } from "tamagui";
import SignupForm from "@/domain/auth/SignupForm";

export default function Signup() {
	return (
		<YStack flex={1} justifyContent="center" padding="$4" gap="$4">
			<Text fontSize="$8" fontWeight="bold">
				新規登録
			</Text>
			<SignupForm />
		</YStack>
	);
}
