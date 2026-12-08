import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";
import { z } from "zod";
import FormDateField from "@/domain/common/FormDateField";
import FormInputField from "@/domain/common/FormInputField";
import FormTagSelectField from "@/domain/tag/FormTagSelectField";
import { useTodoStore } from "@/domain/todo/todo.store";
import FormLayout from "../common/FormLayout";

const formSchema = z.object({
	name: z
		.string()
		.trim()
		.min(1, "タイトルを入力してください")
		.max(50, "タイトルは50文字以内で入力してください"),
	description: z
		.string()
		.trim()
		.max(200, "説明は200文字以内で入力してください"),
	dueDate: z.string(),
	tagIds: z.array(z.string()),
});

type FormValues = z.infer<typeof formSchema>;

export default function CreateTodoForm() {
	const create = useTodoStore((state) => state.createTodo);

	const {
		control,
		handleSubmit,
		reset,
		formState: { errors, isSubmitting },
	} = useForm<FormValues>({
		resolver: zodResolver(formSchema),
		defaultValues: { name: "", description: "", dueDate: "", tagIds: [] },
	});

	const onSubmit = async (values: FormValues) => {
		await create({ ...values, dueDate: values.dueDate || undefined });
		reset(values);
	};

	return (
		<FormLayout
			type="create"
			handleSubmit={handleSubmit}
			onSubmit={onSubmit}
			isSubmitting={isSubmitting}
		>
			<FormInputField
				control={control}
				name="name"
				label="タイトル"
				placeholder="タイトルを入力"
				error={errors.name?.message}
			/>

			<FormInputField
				control={control}
				name="description"
				label="説明"
				placeholder="説明を入力"
				error={errors.description?.message}
			/>

			<FormDateField control={control} name="dueDate" label="期限日" />

			<FormTagSelectField control={control} />
		</FormLayout>
	);
}
