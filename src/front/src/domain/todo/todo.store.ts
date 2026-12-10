import { create } from "zustand";
import { apiClient as client } from "@/domain/common/api.client";
import type {
	CreateTodoRequest,
	Todo,
	UpdateTodoRequest,
} from "@/domain/todo/todo.types";

type TodoState = {
	todos: Todo[];
	fetchTodos: () => Promise<void>;
	createTodo: (input: CreateTodoRequest) => Promise<void>;
	updateTodo: (id: string, input: UpdateTodoRequest) => Promise<void>;
	toggleTodo: (id: string) => Promise<void>;
	deleteTodo: (id: string) => Promise<void>;
};

export const useTodoStore = create<TodoState>()((set, get) => ({
	todos: [],

	fetchTodos: async () => {
		const { data } = await client.get<Todo[]>("/todos");
		set({ todos: data });
	},

	createTodo: async (input) => {
		const { data } = await client.post<Todo>("/todos", input);
		set((state) => ({ todos: [...state.todos, data] }));
	},

	updateTodo: async (id, input) => {
		const { data } = await client.patch<Todo>(`/todos/${id}`, input);
		set((state) => ({
			todos: state.todos.map((todo) => (todo.id === id ? data : todo)),
		}));
	},

	toggleTodo: async (id) => {
		const todo = get().todos.find((t) => t.id === id);
		if (!todo) {
			throw new Error(`Todoが見つかりません: ${id}`);
		}
		await get().updateTodo(id, {
			name: todo.name,
			description: todo.description,
			completed: !todo.completed,
			version: todo.version,
			dueDate: todo.dueDate ?? undefined,
			tagIds: todo.tags.map((tag) => tag.id),
			projectId: todo.projectId,
		});
	},

	deleteTodo: async (id) => {
		await client.delete(`/todos/${id}`);
		set((state) => ({ todos: state.todos.filter((todo) => todo.id !== id) }));
	},
}));
