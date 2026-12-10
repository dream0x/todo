import type { components } from "@/domain/common/openapi-types";

// 生成型のフィールドはすべてoptionalなので、ストアでは必須扱いにする
export type Project = Required<components["schemas"]["ProjectResponse"]>;
export type CreateProjectRequest =
	components["schemas"]["CreateProjectRequest"];
export type UpdateProjectRequest =
	components["schemas"]["UpdateProjectRequest"];
