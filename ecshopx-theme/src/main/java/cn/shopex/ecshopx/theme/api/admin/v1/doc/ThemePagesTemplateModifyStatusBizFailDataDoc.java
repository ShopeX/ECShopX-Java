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


package cn.shopex.ecshopx.theme.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；模板状态变更业务失败 data（message + status_code 422，无 code 键；HTTP 仍 200）。
 */
@Schema(name = "ThemePagesTemplateModifyStatusBizFailData")
public class ThemePagesTemplateModifyStatusBizFailDataDoc {

	@Schema(description = "错误文案：company_id 无效（JWT）/ 无效的状态变更操作（status/timer_status 均空或 0）/ 定时启用缺少必要参数 / 无效的模板 / 至少开启一套模版（平台模板停用后无启用）/ 当前模板已是开启状态，无需定时启用操作 / 已有启用的定时模版 / 未查询到更新数据",
			example = "至少开启一套模版")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
