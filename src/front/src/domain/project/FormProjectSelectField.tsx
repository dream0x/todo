import { Check, ChevronDown, Inbox } from "lucide-react-native";
import type { Control, FieldValues, Path } from "react-hook-form";
import { Controller } from "react-hook-form";
import { Platform } from "react-native";
import { Adapt, Select, Sheet, Text, YStack } from "tamagui";
import { useProjectStore } from "@/domain/project/project.store";

const isMobile = Platform.OS !== "web";

type FormProjectSelectFieldProps<
	T extends FieldValues & { projectId: string },
> = {
	control: Control<T>;
	label?: string;
};

export default function FormProjectSelectField<
	T extends FieldValues & { projectId: string },
>(props: FormProjectSelectFieldProps<T>) {
	const projects = useProjectStore((state) => state.projects);

	return (
		<Controller
			control={props.control}
			name={"projectId" as Path<T>}
			render={({ field: { onChange, value } }) => (
				<YStack gap="$1">
					<Text>{props.label ?? "プロジェクト"}</Text>
					<Select value={value as string} onValueChange={onChange}>
						<Select.Trigger
							width="100%"
							minHeight={44}
							flexDirection="row"
							alignItems="center"
							justifyContent="space-between"
							paddingHorizontal="$3"
							borderColor="$borderColor"
							borderRadius="$4"
							backgroundColor="$background"
						>
							<Select.Value
								flex={1}
								placeholder={
									projects.length === 0
										? "プロジェクトがありません"
										: "プロジェクトを選択"
								}
							/>
							<ChevronDown size={18} />
						</Select.Trigger>

						<Adapt when={isMobile} platform="touch">
							<Sheet modal dismissOnSnapToBottom transition="medium">
								<Sheet.Container>
									<Sheet.Background />
									<Sheet.Handle />
									<Sheet.ScrollView padding="$4">
										<Adapt.Contents />
									</Sheet.ScrollView>
								</Sheet.Container>
								<Sheet.Overlay background="background" opacity={0.5} />
							</Sheet>
						</Adapt>

						<Select.Content>
							<Select.Viewport>
								{projects.map((project) => (
									<Select.Item key={project.id} value={project.id} gap="$2">
										<Inbox size={18} />
										<Select.ItemText>{project.name}</Select.ItemText>
										<Select.ItemIndicator marginLeft="auto">
											<Check size={16} />
										</Select.ItemIndicator>
									</Select.Item>
								))}
							</Select.Viewport>
						</Select.Content>
					</Select>
				</YStack>
			)}
		/>
	);
}
