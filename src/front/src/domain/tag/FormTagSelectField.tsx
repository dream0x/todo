import { Check, ChevronDown, Tag as TagIcon } from "lucide-react-native";
import { useEffect } from "react";
import type { Control, FieldValues, Path } from "react-hook-form";
import { Controller } from "react-hook-form";
import { Platform } from "react-native";
import { Adapt, Select, Sheet, Text, YStack } from "tamagui";
import { useTagStore } from "@/domain/tag/tag.store";

const isMobile = Platform.OS !== "web";

type FormTagSelectFieldProps<T extends FieldValues & { tagIds: string[] }> = {
	control: Control<T>;
	label?: string;
};

export default function FormTagSelectField<
	T extends FieldValues & { tagIds: string[] },
>(props: FormTagSelectFieldProps<T>) {
	const tags = useTagStore((state) => state.tags);
	const fetchTags = useTagStore((state) => state.fetchTags);

	useEffect(() => {
		fetchTags();
	}, [fetchTags]);

	return (
		<Controller
			control={props.control}
			name={"tagIds" as Path<T>}
			render={({ field: { onChange, value } }) => {
				const selectedIds = value as string[];

				return (
					<YStack gap="$1">
						<Text>{props.label ?? "タグ"}</Text>
						<Select
							multiple
							value={selectedIds}
							onValueChange={(ids) => onChange(ids)}
							renderValue={(ids) =>
								tags
									.filter((tag) => ids.includes(tag.id))
									.map((tag) => tag.name)
									.join("、")
							}
						>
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
										tags.length === 0 ? "タグがありません" : "タグを選択"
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
									{tags.map((tag) => (
										<Select.Item key={tag.id} value={tag.id} gap="$2">
											<TagIcon size={18} />
											<Select.ItemText>{tag.name}</Select.ItemText>
											<Select.ItemIndicator marginLeft="auto">
												<Check size={16} />
											</Select.ItemIndicator>
										</Select.Item>
									))}
								</Select.Viewport>
							</Select.Content>
						</Select>
					</YStack>
				);
			}}
		/>
	);
}
