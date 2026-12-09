import type { components } from "@/domain/common/openapi-types";
import type { Tag } from "@/domain/tag/tag.types";

// 生成型のフィールドはすべてoptionalなので、ストアでは必須扱いにする
export type Todo = Omit<
	Required<components["schemas"]["TodoResponse"]>,
	"tags" | "dueDate"
> & {
	tags: Tag[];
	dueDate: string | null;
};
export type CreateTodoRequest = components["schemas"]["CreateTodoRequest"];
export type UpdateTodoRequest = components["schemas"]["UpdateTodoRequest"];
