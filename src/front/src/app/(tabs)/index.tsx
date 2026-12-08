import { YStack } from "tamagui";
import Sidebar from "@/domain/common/Sidebar";
import TodoList from "@/domain/todo/TodoList";

export default function Home() {
	return (
		<YStack flex={1}>
			<TodoList />
			<Sidebar />
		</YStack>
	);
}
