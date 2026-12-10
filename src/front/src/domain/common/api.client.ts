import axios from "axios";
import { Platform } from "react-native";

const defaultApiUrl = Platform.OS === "web" ? "/api" : "http://kotadev.com/api";

export const apiClient = axios.create({
	baseURL: process.env.EXPO_PUBLIC_API_URL ?? defaultApiUrl,
});
