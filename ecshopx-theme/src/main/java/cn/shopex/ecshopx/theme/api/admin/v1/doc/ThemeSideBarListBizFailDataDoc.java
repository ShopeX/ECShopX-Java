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
 * 仅 OpenAPI 文档；侧边栏列表参数失败 data（message + status_code 422，无 code 键；HTTP 仍 200）。分页文案为固定英文。
 */
@Schema(name = "ThemeSideBarListBizFailData")
public class ThemeSideBarListBizFailDataDoc {

	@Schema(description = "错误文案：company_id 无效（JWT）/ The page field is required. / The page size field is required. / The page must be an integer. / The page size must be an integer. / The page must be at least 1. / The page size must be at least 1. / The page size may not be greater than 50.", example = "The page field is required.")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
