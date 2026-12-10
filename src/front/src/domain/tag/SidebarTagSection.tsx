import { Pencil, Plus } from "lucide-react-native";
import { useEffect } from "react";
import { Button, Text, XStack, YStack } from "tamagui";
import DeleteResource from "@/domain/common/resource/DeleteResource";
import ResourceFormDialog from "@/domain/common/resource/ResourceFormDialog";
import TagForm from "@/domain/tag/TagForm";
import { useTagStore } from "@/domain/tag/tag.store";
import type { Tag } from "@/domain/tag/tag.types";

export default function SidebarTagSection() {
	const tags = useTagStore((state) => state.tags);
	const fetchTags = useTagStore((state) => state.fetchTags);
	const deleteTag = useTagStore((state) => state.deleteTag);

	useEffect(() => {
		fetchTags();
	}, [fetchTags]);

	return (
		<YStack gap="$2" marginTop="$4">
			<XStack justifyContent="space-between" alignItems="center">
				<Text fontSize="$3" color="$color11">
					タグ
				</Text>
				<ResourceFormDialog
					triggerContents={<Button icon={<Plus size={18} />} />}
					contents={<TagForm type="create" />}
				/>
			</XStack>

			{tags.map((tag) => (
				<TagItem key={tag.id} tag={tag} deleteTag={deleteTag} />
			))}
		</YStack>
	);
}

function TagItem(props: { tag: Tag; deleteTag: (id: string) => void }) {
	return (
		<XStack alignItems="center" justifyContent="space-between">
			<XStack gap="$2" alignItems="center" flex={1}>
				<Text color="$color11">#</Text>
				<Text fontSize="$5" numberOfLines={1}>
					{props.tag.name}
				</Text>
			</XStack>

			<XStack gap="$1">
				<ResourceFormDialog
					triggerContents={<Button icon={<Pencil size={16} />} />}
					contents={<TagForm type="update" tag={props.tag} />}
				/>
				<DeleteResource resource={props.tag} deleteResource={props.deleteTag} />
			</XStack>
		</XStack>
	);
}
