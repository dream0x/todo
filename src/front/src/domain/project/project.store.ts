import { create } from "zustand";
import { apiClient as client } from "@/domain/common/api.client";
import { useSidebarStore } from "@/domain/common/sidebar.store";
import type {
	CreateProjectRequest,
	Project,
	UpdateProjectRequest,
} from "@/domain/project/project.types";
import { useTodoStore } from "@/domain/todo/todo.store";

type ProjectState = {
	projects: Project[];
	selectedProjectId: string | null;
	fetchProjects: () => Promise<void>;
	selectProject: (id: string) => void;
	createProject: (input: CreateProjectRequest) => Promise<void>;
	updateProject: (id: string, input: UpdateProjectRequest) => Promise<void>;
	deleteProject: (id: string) => Promise<void>;
};

export const useProjectStore = create<ProjectState>()((set, get) => ({
	projects: [],
	selectedProjectId: null,

	fetchProjects: async () => {
		const { data } = await client.get<Project[]>("/projects");
		set({ projects: data });

		// 選択中のプロジェクトが無ければインボックスを選ぶ
		// (選択中のプロジェクトがある場合は、表示中の日付ビューを維持するため再選択しない)
		const selectedExists = data.some(
			(project) => project.id === get().selectedProjectId,
		);
		const inbox = data.find((project) => project.inbox);
		if (!selectedExists && inbox) {
			get().selectProject(inbox.id);
		}
	},

	selectProject: (id) => {
		const project = get().projects.find((p) => p.id === id);
		if (!project) {
			return;
		}
		set({ selectedProjectId: id });
		useSidebarStore.getState().showProject(project.name);
	},

	createProject: async (input) => {
		const { data } = await client.post<Project>("/projects", input);
		set((state) => ({ projects: [...state.projects, data] }));
	},

	updateProject: async (id, input) => {
		const { data } = await client.patch<Project>(`/projects/${id}`, input);
		set((state) => ({
			projects: state.projects.map((project) =>
				project.id === id ? data : project,
			),
		}));
		const sidebar = useSidebarStore.getState();
		if (get().selectedProjectId === id && sidebar.selectedView === null) {
			sidebar.showProject(data.name);
		}
	},

	deleteProject: async (id) => {
		await client.delete(`/projects/${id}`);
		set((state) => ({
			projects: state.projects.filter((project) => project.id !== id),
		}));
		// バックエンドでプロジェクトのTodoも削除されるため、ローカルの状態も合わせる
		useTodoStore.setState((state) => ({
			todos: state.todos.filter((todo) => todo.projectId !== id),
		}));

		if (get().selectedProjectId === id) {
			const inbox = get().projects.find((project) => project.inbox);
			if (inbox) {
				get().selectProject(inbox.id);
			}
		}
	},
}));
