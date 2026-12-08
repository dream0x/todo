import { create } from "zustand";
import { apiClient as client } from "@/domain/common/api.client";
import type {
	Todo,
	TodoState,
	UpdateTodoRequest,
} from "@/domain/todo/todo.types";

const findTodo = (todos: Todo[], id: string) => {
	const todo = todos.find((t) => t.id === id);
	if (!todo) {
		throw new Error(`Todoが見つかりません: ${id}`);
	}
	return todo;
};

const replaceTodo = (todos: Todo[], updated: Todo) =>
	todos.map((t) => (t.id === updated.id ? updated : t));

export const useTodoStore = create<TodoState>()((set, get) => {
	return {
		todos: [],

		fetchTodos: async () => {
			const { data } = await client.get<Todo[]>("/todos");
			set({ todos: data });
		},

		createTodo: async (input) => {
			const { data } = await client.post<Todo>("/todos", input);
			set((state) => ({ todos: [...state.todos, data] }));
		},

		updateTodo: async (id: string, body: UpdateTodoRequest) => {
			const { data } = await client.patch(`/todos/${id}`, body);
			set((state) => ({ todos: replaceTodo(state.todos, data) }));
		},

		toggleTodo: async (id) => {
			const todo = findTodo(get().todos, id);
			await get().updateTodo(id, {
				name: todo.name,
				description: todo.description,
				completed: !todo.completed,
				version: todo.version,
				dueDate: todo.dueDate ?? undefined,
				tagIds: todo.tags.map((tag) => tag.id),
			});
		},

		deleteTodo: async (id) => {
			await client.delete(`/todos/${id}`);
			set((state) => ({ todos: state.todos.filter((t) => t.id !== id) }));
		},
	};
});
