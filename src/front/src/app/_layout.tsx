import { animations } from "@tamagui/config/animations-reanimated";
import { defaultConfig } from "@tamagui/config/v6";
import { Stack } from "expo-router";
import { useEffect } from "react";
import { createTamagui, Spinner, TamaguiProvider, YStack } from "tamagui";
import { useAuthStore } from "@/domain/auth/auth.store";

const config = createTamagui({ ...defaultConfig, animations });

export default function RootLayout() {
	const status = useAuthStore((state) => state.status);
	const init = useAuthStore((state) => state.init);

	useEffect(() => {
		void init();
	}, [init]);

	return (
		<TamaguiProvider config={config} defaultTheme="light_level2">
			<YStack flex={1}>
				{status === "loading" ? (
					<YStack flex={1} justifyContent="center" alignItems="center">
						<Spinner size="large" />
					</YStack>
				) : (
					<Stack screenOptions={{ headerShown: false }}>
						<Stack.Protected guard={status === "authenticated"}>
							<Stack.Screen name="(tabs)" />
						</Stack.Protected>
						<Stack.Protected guard={status === "unauthenticated"}>
							<Stack.Screen name="login" />
							<Stack.Screen name="signup" />
						</Stack.Protected>
					</Stack>
				)}
			</YStack>
		</TamaguiProvider>
	);
}
