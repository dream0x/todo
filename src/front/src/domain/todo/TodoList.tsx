import { Circle, CircleChevronDown } from "lucide-react-native";
import { useEffect } from "react";
import { Button, Text, XStack, YStack } from "tamagui";
import CreateResource from "@/domain/common/resource/CreateResource";
import ResourceItem from "@/domain/common/resource/ResourceItem";
import TodoForm from "@/domain/todo/TodoForm";
import { useTodoStore } from "@/domain/todo/todo.store";
import type { Todo } from "@/domain/todo/todo.types";

export default function TodoList() {
	const todos = useTodoStore((state) => state.todos);
	const fetchTodos = useTodoStore((state) => state.fetchTodos);

	useEffect(() => {
		fetchTodos();
	}, [fetchTodos]);

	return (
		<YStack gap="$10">
			<CreateResource createForm={<TodoForm type="create" />} />
			<TodoSection title="未完了" todos={todos.filter((t) => !t.completed)} />
			<TodoSection title="完了" todos={todos.filter((t) => t.completed)} />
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
