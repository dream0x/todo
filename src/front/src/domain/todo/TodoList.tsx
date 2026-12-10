import {
	CalendarDays,
	Circle,
	CircleChevronDown,
	Tag,
} from "lucide-react-native";
import { useEffect } from "react";
import { Button, Text, XStack, YStack } from "tamagui";
import CreateResource from "@/domain/common/resource/CreateResource";
import ResourceItem from "@/domain/common/resource/ResourceItem";
import { useSidebarStore } from "@/domain/common/sidebar.store";
import { useProjectStore } from "@/domain/project/project.store";
import TodoForm from "@/domain/todo/TodoForm";
import { useTodoStore } from "@/domain/todo/todo.store";
import type { Todo } from "@/domain/todo/todo.types";
import type { DueDateTone } from "@/domain/todo/todo.view";
import { filterTodosByView, getDueDateDisplay } from "@/domain/todo/todo.view";

export default function TodoList() {
	const todos = useTodoStore((state) => state.todos);
	const fetchTodos = useTodoStore((state) => state.fetchTodos);
	const fetchProjects = useProjectStore((state) => state.fetchProjects);
	const selectedProjectId = useProjectStore((state) => state.selectedProjectId);
	const selectedView = useSidebarStore((state) => state.selectedView);

	useEffect(() => {
		fetchProjects();
		fetchTodos();
	}, [fetchProjects, fetchTodos]);

	const visibleTodos = selectedView
		? filterTodosByView(todos, selectedView)
		: todos.filter((t) => t.projectId === selectedProjectId);

	return (
		<YStack gap="$10" padding="$4">
			<CreateResource createForm={<TodoForm type="create" />} />
			<TodoSection
				title="未完了"
				todos={visibleTodos.filter((t) => !t.completed)}
			/>
			<TodoSection
				title="完了"
				todos={visibleTodos.filter((t) => t.completed)}
			/>
		</YStack>
	);
}

function TodoSection(props: { title: string; todos: Todo[] }) {
	return (
		<YStack gap="$3">
			<Text>{props.title}</Text>
			<YStack gap="$3">
				{props.todos.map((todo) => (
					<TodoItem key={todo.id} todo={todo} />
				))}
			</YStack>
		</YStack>
	);
}

function TodoItem(props: { todo: Todo }) {
	const toggleTodo = useTodoStore((state) => state.toggleTodo);
	const deleteTodo = useTodoStore((state) => state.deleteTodo);

	return (
		<XStack alignItems="flex-start">
			<Button onPress={() => toggleTodo(props.todo.id)}>
				{props.todo.completed ? (
					<CircleChevronDown size={20} />
				) : (
					<Circle size={20} />
				)}
			</Button>
			<YStack flex={1}>
				<ResourceItem
					resource={props.todo}
					updateForm={<TodoForm type="update" todo={props.todo} />}
					deleteResource={deleteTodo}
				/>
				<TodoMeta todo={props.todo} />
			</YStack>
		</XStack>
	);
}

const DUE_DATE_TONE_COLORS: Record<DueDateTone, string> = {
	today: "#15803d",
	soon: "#c2410c",
	overdue: "#b91c1c",
	weekday: "#7e22ce",
	neutral: "#6b7280",
};

function TodoMeta(props: { todo: Todo }) {
	const dueDate = props.todo.dueDate
		? getDueDateDisplay(props.todo.dueDate, props.todo.completed)
		: null;

	if (!dueDate && props.todo.tags.length === 0) {
		return null;
	}

	const dueDateColor = dueDate ? DUE_DATE_TONE_COLORS[dueDate.tone] : undefined;

	return (
		<XStack
			gap="$3"
			flexWrap="wrap"
			alignItems="center"
			paddingHorizontal="$4"
			paddingTop="$1"
		>
			{dueDate && (
				<XStack gap="$1" alignItems="center">
					<CalendarDays size={16} color={dueDateColor} />
					<Text fontSize="$4" color={dueDateColor}>
						{dueDate.label}
					</Text>
				</XStack>
			)}
			{props.todo.tags.map((tag) => (
				<XStack key={tag.id} gap="$1" alignItems="center">
					<Tag size={16} />
					<Text fontSize="$4" color="$color11">
						{tag.name}
					</Text>
				</XStack>
			))}
		</XStack>
	);
}
