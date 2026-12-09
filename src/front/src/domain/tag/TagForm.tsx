import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";
import { z } from "zod";
import FormInputField from "@/domain/common/FormInputField";
import FormLayout from "@/domain/common/FormLayout";
import { useTagStore } from "@/domain/tag/tag.store";
import type { Tag } from "@/domain/tag/tag.types";

const formSchema = z.object({
	name: z
		.string()
		.trim()
		.min(1, "タグ名を入力してください")
		.max(50, "タグ名は50文字以内で入力してください"),
});

type FormValues = z.infer<typeof formSchema>;

type TagFormProps =
	| { type: "create"; tag?: undefined }
	| { type: "update"; tag: Tag };

export default function TagForm(props: TagFormProps) {
	const createTag = useTagStore((state) => state.createTag);
	const updateTag = useTagStore((state) => state.updateTag);

	const {
		control,
		handleSubmit,
		reset,
		setError,
		formState: { errors, isSubmitting },
	} = useForm<FormValues>({
		resolver: zodResolver(formSchema),
		defaultValues: { name: props.tag?.name ?? "" },
	});

	const onSubmit = async (values: FormValues) => {
		try {
			if (props.type === "create") {
				await createTag({ name: values.name });
				reset({ name: "" });
			} else {
				await updateTag(props.tag.id, { name: values.name });
			}
		} catch (error) {
			setError("name", {
				message:
					"タグを保存できませんでした。同じ名前のタグがないか確認してください",
			});
			throw error;
		}
	};

	return (
		<FormLayout
			type={props.type}
			handleSubmit={handleSubmit}
			onSubmit={onSubmit}
			isSubmitting={isSubmitting}
		>
			<FormInputField
				control={control}
				name="name"
				label="タグ名"
				placeholder="タグ名を入力"
				error={errors.name?.message}
			/>
		</FormLayout>
	);
}
