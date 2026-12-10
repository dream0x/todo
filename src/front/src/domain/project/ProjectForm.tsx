import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";
import { z } from "zod";
import FormInputField from "@/domain/common/FormInputField";
import FormLayout from "@/domain/common/FormLayout";
import { useProjectStore } from "@/domain/project/project.store";
import type { Project } from "@/domain/project/project.types";

const formSchema = z.object({
	name: z
		.string()
		.trim()
		.min(1, "プロジェクト名を入力してください")
		.max(50, "プロジェクト名は50文字以内で入力してください"),
});

type FormValues = z.infer<typeof formSchema>;

type ProjectFormProps =
	| { type: "create"; project?: undefined }
	| { type: "update"; project: Project };

export default function ProjectForm(props: ProjectFormProps) {
	const createProject = useProjectStore((state) => state.createProject);
	const updateProject = useProjectStore((state) => state.updateProject);

	const {
		control,
		handleSubmit,
		reset,
		setError,
		formState: { errors, isSubmitting },
	} = useForm<FormValues>({
		resolver: zodResolver(formSchema),
		defaultValues: { name: props.project?.name ?? "" },
	});

	const onSubmit = async (values: FormValues) => {
		try {
			if (props.type === "create") {
				await createProject({ name: values.name });
				reset({ name: "" });
			} else {
				await updateProject(props.project.id, { name: values.name });
			}
		} catch (error) {
			setError("name", {
				message:
					"プロジェクトを保存できませんでした。同じ名前のプロジェクトがないか確認してください",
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
				label="プロジェクト名"
				placeholder="プロジェクト名を入力"
				error={errors.name?.message}
			/>
		</FormLayout>
	);
}
