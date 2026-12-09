import { Menu } from "lucide-react-native";
import { Pressable } from "react-native";
import { useSidebarStore } from "@/domain/common/sidebar.store";

export default function SidebarToggleButton({ color }: { color?: string }) {
	const toggle = useSidebarStore((state) => state.toggle);

	return (
		<Pressable onPress={toggle} hitSlop={8} style={{ marginLeft: 16 }}>
			<Menu color={color} size={24} />
		</Pressable>
	);
}
