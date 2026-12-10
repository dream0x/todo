import type { Todo } from "@/domain/todo/todo.types";

export const TODO_VIEW_LABELS = {
	all: "全て",
	today: "今日",
	upcoming: "近日",
	overdue: "期限切れ",
} as const;

export type TodoView = keyof typeof TODO_VIEW_LABELS;

const UPCOMING_DAYS = 30;
const MS_PER_DAY = 24 * 60 * 60 * 1000;
const WEEKDAY_LABEL_MAX_DAYS = 7;
const WEEKDAY_LABELS = ["日", "月", "火", "水", "木", "金", "土"];
const RELATIVE_DAY_LABELS: Record<number, string> = {
	[-2]: "一昨日",
	[-1]: "昨日",
	0: "今日",
	1: "明日",
	2: "明後日",
};

// dueDate と文字列比較できるよう "YYYY-MM-DD" のローカル日付にする
function toDateString(date: Date): string {
	const year = date.getFullYear();
	const month = String(date.getMonth() + 1).padStart(2, "0");
	const day = String(date.getDate()).padStart(2, "0");
	return `${year}-${month}-${day}`;
}

function parseDateParts(dateString: string): [number, number, number] {
	const [year, month, day] = dateString.split("-").map(Number);
	return [year, month, day];
}

export type DueDateTone = "today" | "soon" | "overdue" | "weekday" | "neutral";

// 期限日を「今日」「明日」「水曜日」「12月25日」などの表示用文字列と、表示色の区分にする
export function getDueDateDisplay(
	dueDate: string,
	completed: boolean,
	now = new Date(),
): { label: string; tone: DueDateTone } {
	const [year, month, day] = parseDateParts(dueDate);
	const [todayYear, todayMonth, todayDay] = parseDateParts(toDateString(now));
	const dueUtc = Date.UTC(year, month - 1, day);
	// UTCの0時同士で差を取り、DSTによるズレを避ける
	const diffDays = Math.round(
		(dueUtc - Date.UTC(todayYear, todayMonth - 1, todayDay)) / MS_PER_DAY,
	);

	const tone = getDueDateTone(diffDays, completed);
	const relativeLabel = RELATIVE_DAY_LABELS[diffDays];
	if (relativeLabel) {
		return { label: relativeLabel, tone };
	}
	if (diffDays >= 3 && diffDays <= WEEKDAY_LABEL_MAX_DAYS) {
		const weekday = new Date(dueUtc).getUTCDay();
		return { label: `${WEEKDAY_LABELS[weekday]}曜日`, tone };
	}
	const label =
		year === todayYear ? `${month}月${day}日` : `${year}年${month}月${day}日`;
	return { label, tone };
}

// 完了済みの過去のタスクは期限切れ扱いにしない（filterTodosByView の overdue と同じ条件）
function getDueDateTone(diffDays: number, completed: boolean): DueDateTone {
	if (diffDays === 0) {
		return "today";
	}
	if (diffDays === 1 || diffDays === 2) {
		return "soon";
	}
	if (diffDays < 0) {
		return completed ? "neutral" : "overdue";
	}
	if (diffDays <= WEEKDAY_LABEL_MAX_DAYS) {
		return "weekday";
	}
	return "neutral";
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
