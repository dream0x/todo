import type { Control, FieldPath, FieldValues } from "react-hook-form";
import { Controller } from "react-hook-form";
import { Platform } from "react-native";
import { Input, Text, YStack } from "tamagui";

type FormDateFieldProps<T extends FieldValues> = {
	control: Control<T>;
	name: FieldPath<T>;
	label: string;
};

// 値は "YYYY-MM-DD" 形式の文字列。未選択は空文字
export default function FormDateField<T extends FieldValues>(
	props: FormDateFieldProps<T>,
) {
	return (
		<Controller
			control={props.control}
			name={props.name}
			render={({ field: { onChange, onBlur, value } }) => (
				<YStack gap="$1">
					<Text>{props.label}</Text>
					{Platform.OS === "web" ? (
						<input
							type="date"
							value={value as string}
							onChange={(event) => onChange(event.target.value)}
							onBlur={onBlur}
							style={{
								padding: 8,
								fontSize: 16,
								fontFamily: "inherit",
								borderRadius: 8,
								border: "1px solid #ccc",
							}}
						/>
					) : (
						<Input
							placeholder="YYYY-MM-DD"
							value={value as string}
							onChangeText={onChange}
							onBlur={onBlur}
						/>
					)}
				</YStack>
			)}
		/>
	);
}
