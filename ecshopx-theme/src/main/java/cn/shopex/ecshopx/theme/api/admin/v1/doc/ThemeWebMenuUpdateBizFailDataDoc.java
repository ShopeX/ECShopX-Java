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
 * 仅 OpenAPI 文档；编辑 Web 菜单参数/业务失败 data（message + status_code 422，无 code 键；HTTP 仍 200）。
 */
@Schema(name = "ThemeWebMenuUpdateBizFailData")
public class ThemeWebMenuUpdateBizFailDataDoc {

	@Schema(description = "错误文案：菜单不存在（路径 id 空白/非整数/≤0，或行不存在/跨公司）/ 请求体不能为空（body 缺失）/ name 不能为空 / key 不能为空 / 同一店铺下 key 已存在", example = "同一店铺下 key 已存在")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
