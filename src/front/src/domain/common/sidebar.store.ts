import { create } from "zustand";

type SidebarState = {
	isOpen: boolean;
	headerTitle: string;
	toggle: () => void;
	close: () => void;
	setHeaderTitle: (title: string) => void;
};

export const useSidebarStore = create<SidebarState>()((set) => ({
	isOpen: false,
	headerTitle: "インボックス",

	toggle: () => set((state) => ({ isOpen: !state.isOpen })),

	close: () => set({ isOpen: false }),

	setHeaderTitle: (title) => set({ headerTitle: title }),
}));
