import { create } from "zustand";
import { TODO_VIEW_LABELS, type TodoView } from "@/domain/todo/todo.view";

type SidebarState = {
	isOpen: boolean;
	headerTitle: string;
	// nullのときはプロジェクトを表示中
	selectedView: TodoView | null;
	toggle: () => void;
	close: () => void;
	selectView: (view: TodoView) => void;
	showProject: (name: string) => void;
};

export const useSidebarStore = create<SidebarState>()((set) => ({
	isOpen: false,
	headerTitle: "インボックス",
	selectedView: null,

	toggle: () => set((state) => ({ isOpen: !state.isOpen })),

	close: () => set({ isOpen: false }),

	selectView: (view) =>
		set({ selectedView: view, headerTitle: TODO_VIEW_LABELS[view] }),

	showProject: (name) => set({ selectedView: null, headerTitle: name }),
}));
