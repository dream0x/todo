import { Trash } from "lucide-react-native";
import { Button, Text, YStack } from "tamagui";
import { useDialogStore } from "@/domain/common/dialog.store";
import ResourceFormDialog from "@/domain/common/resource/ResourceFormDialog";
import type { ResourceType } from "@/domain/common/resource/resource.type";

type DeleteResourceProps = {
	resource: ResourceType;
	deleteResource: (id: string) => void;
	warning?: string;
};

export default function DeleteResource(props: DeleteResourceProps) {
	return (
		<ResourceFormDialog
			triggerContents={<Button icon={<Trash />} />}
			contents={<DeleteResourceContents {...props} />}
		/>
	);
}

function DeleteResourceContents(props: DeleteResourceProps) {
	const closeDialog = useDialogStore((state) => state.closeTop);

	return (
		<YStack gap="$2.5">
			{props.warning && <Text color="$color11">{props.warning}</Text>}
			<Button
				theme="inverse"
				onPress={() => {
					props.deleteResource(props.resource.id);
					closeDialog();
				}}
			>
				{`${props.resource.name}を削除しますか？`}
			</Button>

			<Button onPress={closeDialog}>キャンセル</Button>
		</YStack>
	);
}
