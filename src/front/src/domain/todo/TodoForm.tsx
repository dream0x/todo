import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";
import { z } from "zod";
import FormDateField from "@/domain/common/FormDateField";
import FormInputField from "@/domain/common/FormInputField";
import FormLayout from "@/domain/common/FormLayout";
import FormProjectSelectField from "@/domain/project/FormProjectSelectField";
import { useProjectStore } from "@/domain/project/project.store";
import FormTagSelectField from "@/domain/tag/FormTagSelectField";
import { useTodoStore } from "@/domain/todo/todo.store";
import type { Todo } from "@/domain/todo/todo.types";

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
	projectId: z.string().min(1, "プロジェクトを選択してください"),
});

type FormValues = z.infer<typeof formSchema>;

type TodoFormProps =
	| { type: "create"; todo?: undefined }
	| { type: "update"; todo: Todo };

export default function TodoForm(props: TodoFormProps) {
	const createTodo = useTodoStore((state) => state.createTodo);
	const updateTodo = useTodoStore((state) => state.updateTodo);
	const selectedProjectId = useProjectStore((state) => state.selectedProjectId);

	const {
		control,
		handleSubmit,
		reset,
		formState: { errors, isSubmitting },
	} = useForm<FormValues>({
		resolver: zodResolver(formSchema),
		defaultValues: {
			name: props.todo?.name ?? "",
			description: props.todo?.description ?? "",
			dueDate: props.todo?.dueDate ?? "",
			tagIds: props.todo?.tags.map((tag) => tag.id) ?? [],
			projectId: props.todo?.projectId ?? selectedProjectId ?? "",
		},
	});

	const onSubmit = async (values: FormValues) => {
		const input = { ...values, dueDate: values.dueDate || undefined };
		if (props.type === "create") {
			await createTodo(input);
		} else {
			await updateTodo(props.todo.id, {
				...input,
				completed: props.todo.completed,
				version: props.todo.version,
			});
		}
		reset(values);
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

			<FormProjectSelectField control={control} />

			<FormTagSelectField control={control} />
		</FormLayout>
	);
}
