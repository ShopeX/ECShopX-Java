/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */


package cn.shopex.ecshopx.selfservice.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；配置体测表单成功 data（恒 2 键 temp_id/status（Long）+ **条件键 temp_name**：
 * status 原始参数非空且非"0"（真值）且解析后 temp_id≠0 时查当前公司模板写入名称（多语言覆盖）；否则缺失）。
 */
@Schema(name = "SelfservicePhysicalSettingSetData")
public class SelfservicePhysicalSettingSetDataDoc {

	@Schema(description = "表单模板ID（严格 Long 解析；空/\"0\" → 0；非数字 → 422「temp_id 格式不正确」）", example = "1")
	public Long temp_id;

	@Schema(description = "启用状态（空/\"0\" → 0；否则严格 Long 解析（**非数字 → 422「status 格式不正确」**，负数也接受））", example = "1")
	public Long status;

	@Schema(description = "模板名称（**条件键**：status 真值且 temp_id≠0 时写入（请求语言多语言覆盖）；否则缺失；模板不存在 → 422「模板不存在」）",
			example = "通用体测表")
	public String temp_name;
}
