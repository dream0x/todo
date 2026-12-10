import { ScrollView } from "react-native";
import { Button, Text, YStack } from "tamagui";
import { useAuthStore } from "@/domain/auth/auth.store";
import EmailSettingsForm from "@/domain/auth/EmailSettingsForm";
import PasswordSettingsForm from "@/domain/auth/PasswordSettingsForm";
import ProfileSettingsForm from "@/domain/auth/ProfileSettingsForm";

export default function Setting() {
	const logout = useAuthStore((state) => state.logout);

	return (
		<ScrollView>
			<YStack gap="$5" padding="$4">
				<YStack gap="$2.5">
					<Text fontSize="$6" fontWeight="700">
						プロフィール
					</Text>
					<ProfileSettingsForm />
				</YStack>

				<YStack gap="$2.5">
					<Text fontSize="$6" fontWeight="700">
						メールアドレス
					</Text>
					<EmailSettingsForm />
				</YStack>

				<YStack gap="$2.5">
					<Text fontSize="$6" fontWeight="700">
						パスワード
					</Text>
					<PasswordSettingsForm />
				</YStack>

				<Button onPress={() => void logout()}>
					<Text>ログアウト</Text>
				</Button>
			</YStack>
		</ScrollView>
	);
}
