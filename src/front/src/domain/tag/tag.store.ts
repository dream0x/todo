import { create } from "zustand";
import { apiClient as client } from "@/domain/common/api.client";
import type { Tag } from "@/domain/tag/tag.types";

type TagState = {
	tags: Tag[];
	fetchTags: () => Promise<void>;
	createTag: (name: string) => Promise<void>;
	updateTag: (id: string, name: string) => Promise<void>;
	deleteTag: (id: string) => Promise<void>;
};

export const useTagStore = create<TagState>()((set) => ({
	tags: [],

	fetchTags: async () => {
		const { data } = await client.get<Tag[]>("/tags");
		set({ tags: data });
	},

	createTag: async (name) => {
		const { data } = await client.post<Tag>("/tags", { name });
		set((state) => ({ tags: [...state.tags, data] }));
	},

	updateTag: async (id, name) => {
		const { data } = await client.patch<Tag>(`/tags/${id}`, { name });
		set((state) => ({
			tags: state.tags.map((tag) => (tag.id === id ? data : tag)),
		}));
	},

	deleteTag: async (id) => {
		await client.delete(`/tags/${id}`);
		set((state) => ({ tags: state.tags.filter((tag) => tag.id !== id) }));
	},
}));
