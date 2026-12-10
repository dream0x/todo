import { User } from "lucide-react-native";
import { Image } from "react-native";
import { useTheme, YStack } from "tamagui";

type UserAvatarProps = {
	uri: string | null;
	size?: number;
};

export default function UserAvatar({ uri, size = 40 }: UserAvatarProps) {
	const theme = useTheme();
	const borderRadius = size / 2;

	if (uri) {
		return (
			<Image
				source={{ uri }}
				style={{ width: size, height: size, borderRadius }}
			/>
		);
	}

	return (
		<YStack
			width={size}
			height={size}
			borderRadius={borderRadius}
			backgroundColor="$color5"
			alignItems="center"
			justifyContent="center"
		>
			<User color={theme.color?.val} size={size * 0.55} />
		</YStack>
	);
}
