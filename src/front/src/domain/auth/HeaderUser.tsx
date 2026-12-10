import { Text, XStack } from "tamagui";
import { useAuthStore } from "@/domain/auth/auth.store";
import UserAvatar from "@/domain/common/UserAvatar";

export default function HeaderUser() {
	const user = useAuthStore((state) => state.user);

	if (!user) {
		return null;
	}

	return (
		<XStack alignItems="center" gap="$2" marginRight="$3">
			<UserAvatar uri={user.iconImage} size={32} />
			<Text maxWidth={160} numberOfLines={1}>
				{user.name || user.email}
			</Text>
		</XStack>
	);
}
