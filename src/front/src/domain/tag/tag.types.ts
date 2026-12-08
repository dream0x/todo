import type { components } from "@/domain/common/openapi-types";

// 生成型のフィールドはすべてoptionalなので、ストアでは必須扱いにする
export type Tag = Required<components["schemas"]["TagResponse"]>;
export type CreateTagRequest = components["schemas"]["CreateTagRequest"];
export type UpdateTagRequest = components["schemas"]["UpdateTagRequest"];

export type TagFormValues = {
	name: string;
};
