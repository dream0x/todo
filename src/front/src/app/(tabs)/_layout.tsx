import { Tabs } from "expo-router";
import { Inbox, Settings } from "lucide-react-native";
import { useTheme } from "tamagui";
import HeaderUser from "@/domain/auth/HeaderUser";
import SidebarToggleButton from "@/domain/common/SidebarToggleButton";
import { useSidebarStore } from "@/domain/common/sidebar.store";

export default function TabLayout() {
	const theme = useTheme();
	const inboxTitle = useSidebarStore((state) => state.headerTitle);

	return (
		<Tabs
			screenOptions={{
				headerStyle: { backgroundColor: theme.background?.val },
				headerShadowVisible: false,
				headerTintColor: theme.color?.val,
				headerRight: () => <HeaderUser />,
				sceneStyle: { backgroundColor: theme.background?.val },
			}}
		>
			<Tabs.Screen
				name="index"
				options={{
					title: inboxTitle,
					headerLeft: () => <SidebarToggleButton color={theme.color?.val} />,
					tabBarIcon: ({ color, size }) => <Inbox color={color} size={size} />,
				}}
			/>
			<Tabs.Screen
				name="setting"
				options={{
					title: "設定",
					tabBarIcon: ({ color, size }) => (
						<Settings color={color} size={size} />
					),
				}}
			/>
		</Tabs>
	);
}
