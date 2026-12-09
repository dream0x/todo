import { Pressable } from "react-native";
import { Text, YStack } from "tamagui";
import { useSidebarStore } from "@/domain/common/sidebar.store";
import SidebarTagSection from "@/domain/tag/SidebarTagSection";

const ITEMS = ["インボックス", "今日", "近日", "期限切れ"];

export default function Sidebar() {
	const isOpen = useSidebarStore((state) => state.isOpen);
	const close = useSidebarStore((state) => state.close);
	const setHeaderTitle = useSidebarStore((state) => state.setHeaderTitle);

	if (!isOpen) {
		return null;
	}

	const selectItem = (title: string) => {
		setHeaderTitle(title);
		close();
	};

	return (
		<YStack
			position="absolute"
			top={0}
			bottom={0}
			left={0}
			right={0}
			zIndex={10}
		>
			<Pressable
				onPress={close}
				style={{ position: "absolute", top: 0, bottom: 0, left: 0, right: 0 }}
			>
				<YStack flex={1} backgroundColor="$shadowColor" opacity={0.3} />
			</Pressable>
			<YStack
				position="relative"
				width={260}
				maxWidth="80%"
				height="100%"
				backgroundColor="$background"
				paddingVertical="$4"
				paddingHorizontal="$4"
				borderRightWidth={1}
				borderColor="$borderColor"
				gap="$2"
			>
				{ITEMS.map((title) => (
					<Pressable key={title} onPress={() => selectItem(title)}>
						<Text fontSize="$5">{title}</Text>
					</Pressable>
				))}
				<SidebarTagSection />
			</YStack>
		</YStack>
	);
}
