import { create } from "zustand";
import { apiClient as client } from "@/domain/common/api.client";
import type {
	CreateTagRequest,
	Tag,
	UpdateTagRequest,
} from "@/domain/tag/tag.types";

type TagState = {
	tags: Tag[];
	fetchTags: () => Promise<void>;
	createTag: (input: CreateTagRequest) => Promise<void>;
	updateTag: (id: string, input: UpdateTagRequest) => Promise<void>;
	deleteTag: (id: string) => Promise<void>;
};

export const useTagStore = create<TagState>()((set) => ({
	tags: [],

	fetchTags: async () => {
		const { data } = await client.get<Tag[]>("/tags");
		set({ tags: data });
	},

	createTag: async (input) => {
		const { data } = await client.post<Tag>("/tags", input);
		set((state) => ({ tags: [...state.tags, data] }));
	},

	updateTag: async (id, input) => {
		const { data } = await client.patch<Tag>(`/tags/${id}`, input);
		set((state) => ({
			tags: state.tags.map((tag) => (tag.id === id ? data : tag)),
		}));
	},

	deleteTag: async (id) => {
		await client.delete(`/tags/${id}`);
		set((state) => ({ tags: state.tags.filter((tag) => tag.id !== id) }));
	},
}));
