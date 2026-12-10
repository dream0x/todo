import type { ReactElement } from "react";
import { Button, YStack } from "tamagui";
import DeleteResource from "@/domain/common/resource/DeleteResource";
import ResourceFormDialog from "@/domain/common/resource/ResourceFormDialog";
import type { ResourceType } from "@/domain/common/resource/resource.type";

export default function ResourceItem(props: {
	resource: ResourceType;
	updateForm: ReactElement;
	deleteResource: (id: string) => void;
}) {
	return (
		<ResourceFormDialog
			triggerContents={
				<Button justifyContent="flex-start">{props.resource.name}</Button>
			}
			contents={
				<YStack>
					<DeleteResource
						resource={props.resource}
						deleteResource={props.deleteResource}
					/>
					{props.updateForm}
				</YStack>
			}
		/>
	);
}
