import { Pencil, Plus } from "lucide-react-native";
import { Pressable } from "react-native";
import { Button, Text, XStack, YStack } from "tamagui";
import DeleteResource from "@/domain/common/resource/DeleteResource";
import ResourceFormDialog from "@/domain/common/resource/ResourceFormDialog";
import { useSidebarStore } from "@/domain/common/sidebar.store";
import ProjectForm from "@/domain/project/ProjectForm";
import { useProjectStore } from "@/domain/project/project.store";
import type { Project } from "@/domain/project/project.types";

export default function SidebarProjectSection() {
	const projects = useProjectStore((state) => state.projects);
	const selectedProjectId = useProjectStore((state) => state.selectedProjectId);
	const selectProject = useProjectStore((state) => state.selectProject);
	const deleteProject = useProjectStore((state) => state.deleteProject);
	const selectedView = useSidebarStore((state) => state.selectedView);
	const close = useSidebarStore((state) => state.close);

	return (
		<YStack gap="$2" marginTop="$4">
			<XStack justifyContent="space-between" alignItems="center">
				<Text fontSize="$3" color="$color11">
					プロジェクト
				</Text>
				<ResourceFormDialog
					triggerContents={<Button icon={<Plus size={18} />} />}
					contents={<ProjectForm type="create" />}
				/>
			</XStack>

			{/* インボックスはサイドバー上部に表示する */}
			{projects
				.filter((project) => !project.inbox)
				.map((project) => (
					<ProjectItem
						key={project.id}
						project={project}
						isSelected={
							selectedView === null && project.id === selectedProjectId
						}
						onSelect={() => {
							selectProject(project.id);
							close();
						}}
						deleteProject={deleteProject}
					/>
				))}
		</YStack>
	);
}

function ProjectItem(props: {
	project: Project;
	isSelected: boolean;
	onSelect: () => void;
	deleteProject: (id: string) => void;
}) {
	return (
		<XStack alignItems="center" justifyContent="space-between">
			<Pressable style={{ flex: 1 }} onPress={props.onSelect}>
				<Text
					fontSize="$5"
					numberOfLines={1}
					fontWeight={props.isSelected ? "bold" : "normal"}
				>
					{props.project.name}
				</Text>
			</Pressable>

			<XStack gap="$1">
				<ResourceFormDialog
					triggerContents={<Button icon={<Pencil size={16} />} />}
					contents={<ProjectForm type="update" project={props.project} />}
				/>
				<DeleteResource
					resource={props.project}
					deleteResource={props.deleteProject}
					warning="このプロジェクトのTodoもすべて削除されます"
				/>
			</XStack>
		</XStack>
	);
}
