import { Check, Tag as TagIcon } from "lucide-react-native";
import { useEffect } from "react";
import type { Control, FieldValues, Path, PathValue } from "react-hook-form";
import { Controller } from "react-hook-form";
import { Checkbox, Text, XStack, YStack } from "tamagui";
import { useTagStore } from "@/domain/tag/tag.store";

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
				const toggle = (tagId: string, checked: boolean) =>
					onChange(
						(checked
							? [...selectedIds, tagId]
							: selectedIds.filter((id) => id !== tagId)) as PathValue<
							T,
							Path<T>
						>,
					);

				return (
					<YStack gap="$1">
						<Text>{props.label ?? "タグ"}</Text>
						{tags.length === 0 && (
							<Text color="$color11">タグがありません</Text>
						)}
						{tags.map((tag) => {
							const checked = selectedIds.includes(tag.id);
							return (
								<XStack
									key={tag.id}
									alignItems="center"
									justifyContent="space-between"
									paddingVertical="$1.5"
								>
									<XStack gap="$2" alignItems="center" flex={1}>
										<TagIcon size={18} />
										<Text numberOfLines={1}>{tag.name}</Text>
									</XStack>
									<Checkbox
										checked={checked}
										onCheckedChange={(next) => toggle(tag.id, next === true)}
									>
										<Checkbox.Indicator>
											<Check size={14} />
										</Checkbox.Indicator>
									</Checkbox>
								</XStack>
							);
						})}
					</YStack>
				);
			}}
		/>
	);
}
