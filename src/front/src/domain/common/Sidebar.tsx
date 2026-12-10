import { Pressable } from "react-native";
import { Text, YStack } from "tamagui";
import { useSidebarStore } from "@/domain/common/sidebar.store";
import { useProjectStore } from "@/domain/project/project.store";
import SidebarProjectSection from "@/domain/project/SidebarProjectSection";
import SidebarTagSection from "@/domain/tag/SidebarTagSection";
import { TODO_VIEW_LABELS, type TodoView } from "@/domain/todo/todo.view";

const VIEWS: TodoView[] = ["all", "today", "upcoming", "overdue"];

export default function Sidebar() {
	const isOpen = useSidebarStore((state) => state.isOpen);
	const close = useSidebarStore((state) => state.close);
	const selectedView = useSidebarStore((state) => state.selectedView);
	const selectView = useSidebarStore((state) => state.selectView);
	const projects = useProjectStore((state) => state.projects);
	const selectedProjectId = useProjectStore((state) => state.selectedProjectId);
	const selectProject = useProjectStore((state) => state.selectProject);

	if (!isOpen) {
		return null;
	}

	const inbox = projects.find((project) => project.inbox);

	const selectInbox = () => {
		if (inbox) {
			selectProject(inbox.id);
		}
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
				{VIEWS.map((view) => (
					<SidebarNavItem
						key={view}
						label={TODO_VIEW_LABELS[view]}
						isSelected={selectedView === view}
						onPress={() => {
							selectView(view);
							close();
						}}
					/>
				))}
				<SidebarNavItem
					label="インボックス"
					isSelected={selectedView === null && inbox?.id === selectedProjectId}
					onPress={selectInbox}
				/>
				<SidebarProjectSection />
				<SidebarTagSection />
			</YStack>
		</YStack>
	);
}

function SidebarNavItem(props: {
	label: string;
	isSelected: boolean;
	onPress: () => void;
}) {
	return (
		<Pressable onPress={props.onPress}>
			<Text fontSize="$5" fontWeight={props.isSelected ? "bold" : "normal"}>
				{props.label}
			</Text>
		</Pressable>
	);
}
