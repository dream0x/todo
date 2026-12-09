import { Button, Text, YStack } from "tamagui";
import { useAuthStore } from "@/domain/auth/auth.store";

export default function Setting() {
	const user = useAuthStore((state) => state.user);
	const logout = useAuthStore((state) => state.logout);

	return (
		<YStack gap="$3" padding="$4">
			<Text>設定ページ</Text>
			<Text>ログイン中: {user?.email}</Text>
			<Button onPress={() => void logout()}>
				<Text>ログアウト</Text>
			</Button>
		</YStack>
	);
}
