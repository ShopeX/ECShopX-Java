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

package cn.shopex.ecshopx.theme.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；Web 导航菜单树**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <p>唯一可证文案：**菜单不存在**（硬编码中文）—— 按 (company_id, key, status=1) 查无菜单。
 */
@Schema(
		name = "ThemeFrontWebMenuTreeBizFailEnvelope",
		description = "Web 导航菜单树业务失败信封（HTTP 200，data.status_code=422）")
public class ThemeFrontWebMenuTreeBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public ThemeFrontWebMenuTreeBizFailDataDoc data;

	@Schema(name = "ThemeFrontWebMenuTreeBizFailData")
	public static class ThemeFrontWebMenuTreeBizFailDataDoc {

		@Schema(description = "错误文案，固定「菜单不存在」", example = "菜单不存在")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
