import { Circle, CircleChevronDown } from "lucide-react-native";
import { useEffect } from "react";
import { Button, Text, XStack, YStack } from "tamagui";
import CreateResource from "@/domain/common/resource/CreateResource";
import ResourceItem from "@/domain/common/resource/ResourceItem";
import { useSidebarStore } from "@/domain/common/sidebar.store";
import { useProjectStore } from "@/domain/project/project.store";
import TodoForm from "@/domain/todo/TodoForm";
import { useTodoStore } from "@/domain/todo/todo.store";
import type { Todo } from "@/domain/todo/todo.types";
import { filterTodosByView } from "@/domain/todo/todo.view";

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
		<YStack gap="$10">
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
		<YStack>
			<Text>{props.title}</Text>
			{props.todos.map((todo) => (
				<TodoItem key={todo.id} todo={todo} />
			))}
		</YStack>
	);
}

function TodoItem(props: { todo: Todo }) {
	const toggleTodo = useTodoStore((state) => state.toggleTodo);
	const deleteTodo = useTodoStore((state) => state.deleteTodo);

	return (
		<XStack>
			<Button onPress={() => toggleTodo(props.todo.id)}>
				{props.todo.completed ? <CircleChevronDown /> : <Circle />}
			</Button>
			<ResourceItem
				resource={props.todo}
				updateForm={<TodoForm type="update" todo={props.todo} />}
				deleteResource={deleteTodo}
			/>
		</XStack>
	);
}
