import type { Todo } from "@/domain/todo/todo.types";

export const TODO_VIEW_LABELS = {
	all: "全て",
	today: "今日",
	upcoming: "近日",
	overdue: "期限切れ",
} as const;

export type TodoView = keyof typeof TODO_VIEW_LABELS;

const UPCOMING_DAYS = 30;

// dueDate と文字列比較できるよう "YYYY-MM-DD" のローカル日付にする
function toDateString(date: Date): string {
	const year = date.getFullYear();
	const month = String(date.getMonth() + 1).padStart(2, "0");
	const day = String(date.getDate()).padStart(2, "0");
	return `${year}-${month}-${day}`;
}

export function filterTodosByView(
	todos: Todo[],
	view: TodoView,
	now = new Date(),
): Todo[] {
	const today = toDateString(now);
	const upcomingEnd = new Date(now);
	upcomingEnd.setDate(upcomingEnd.getDate() + UPCOMING_DAYS);
	const upcomingEndDate = toDateString(upcomingEnd);

	switch (view) {
		case "all":
			return todos;
		case "today":
			return todos.filter((todo) => todo.dueDate === today);
		case "upcoming":
			return todos.filter(
				(todo) =>
					todo.dueDate !== null &&
					todo.dueDate >= today &&
					todo.dueDate <= upcomingEndDate,
			);
		case "overdue":
			return todos.filter(
				(todo) =>
					!todo.completed && todo.dueDate !== null && todo.dueDate < today,
			);
	}
}
