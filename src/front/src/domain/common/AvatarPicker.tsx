import { manipulateAsync, SaveFormat } from "expo-image-manipulator";
import * as ImagePicker from "expo-image-picker";
import { useState } from "react";
import { Button, Text, XStack, YStack } from "tamagui";
import UserAvatar from "@/domain/common/UserAvatar";

const ICON_SIZE_PX = 256;
const AVATAR_PREVIEW_SIZE = 72;

const toIconDataUrl = async (uri: string) => {
	const result = await manipulateAsync(
		uri,
		[{ resize: { width: ICON_SIZE_PX } }],
		{ format: SaveFormat.JPEG, compress: 0.8, base64: true },
	);
	if (!result.base64) {
		throw new Error("画像の変換に失敗しました");
	}
	return `data:image/jpeg;base64,${result.base64}`;
};

type AvatarPickerProps = {
	value: string | null;
	onChange: (value: string | null) => void;
};

export default function AvatarPicker({ value, onChange }: AvatarPickerProps) {
	const [error, setError] = useState<string | null>(null);
	const [processing, setProcessing] = useState(false);

	const pickImage = async () => {
		setError(null);
		const permission = await ImagePicker.requestMediaLibraryPermissionsAsync();
		if (!permission.granted) {
			setError("写真へのアクセスを許可してください");
			return;
		}

		const result = await ImagePicker.launchImageLibraryAsync({
			mediaTypes: ["images"],
			allowsEditing: true,
			aspect: [1, 1],
			quality: 1,
		});
		if (result.canceled) {
			return;
		}

		const asset = result.assets[0];
		if (!asset) {
			return;
		}

		setProcessing(true);
		try {
			onChange(await toIconDataUrl(asset.uri));
		} catch {
			setError("画像の読み込みに失敗しました");
		} finally {
			setProcessing(false);
		}
	};

	return (
		<YStack gap="$2">
			<XStack gap="$3" alignItems="center">
				<UserAvatar uri={value} size={AVATAR_PREVIEW_SIZE} />
				<YStack gap="$2" flex={1}>
					<Button onPress={() => void pickImage()} disabled={processing}>
						<Text>{processing ? "処理中..." : "画像を選択"}</Text>
					</Button>
					{value && (
						<Button onPress={() => onChange(null)}>
							<Text>画像を削除</Text>
						</Button>
					)}
				</YStack>
			</XStack>
			{error && <Text color="red">{error}</Text>}
		</YStack>
	);
}
