import { Plus } from "lucide-react-native";
import type { ReactElement } from "react";
import { Button } from "tamagui";
import ResourceFormDialog from "@/domain/common/resource/ResourceFormDialog";

export default function CreateResource(props: { createForm: ReactElement }) {
	return (
		<ResourceFormDialog
			triggerContents={<Button icon={<Plus />}>作成</Button>}
			contents={props.createForm}
		/>
	);
}
