import type { components } from "@/domain/common/openapi-types";

// 生成型のフィールドはすべてoptionalなので、ストアでは必須扱いにする
export type Todo = Required<components["schemas"]["TodoResponse"]>;
export type CreateTodoRequest = components["schemas"]["CreateTodoRequest"];
export type UpdateTodoRequest = components["schemas"]["UpdateTodoRequest"];

export type TodoState = {
	todos: Todo[];
	fetchTodos: () => Promise<void>;
	createTodo: (input: CreateTodoRequest) => Promise<void>;
	updateTodo: (id: string, input: UpdateTodoRequest) => Promise<void>;
	toggleTodo: (id: string) => Promise<void>;
	deleteTodo: (id: string) => Promise<void>;
};
