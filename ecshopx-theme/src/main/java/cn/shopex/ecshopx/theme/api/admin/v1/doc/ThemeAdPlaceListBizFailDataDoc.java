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
 * 仅 OpenAPI 文档；广告位列表业务/参数失败 data（message + status_code 422，无 code 键；HTTP 仍 200）。
 * 分页/枚举校验文案为**硬编码英文**。
 */
@Schema(name = "ThemeAdPlaceListBizFailData")
public class ThemeAdPlaceListBizFailDataDoc {

	@Schema(description = "错误文案：company_id 无效（JWT）/ The page field is required. / The page size field is required. / The page must be an integer. / The page size must be an integer. / The page must be at least 1. / The page size must be at least 1. / The page size may not be greater than 100. / The selected ad type is invalid. / The selected audit status is invalid. / 店铺 id 无效（distributor 操作员 distributor_id 非整数，Locale 消息）",
			example = "The page field is required.")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
