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
 * 仅 OpenAPI 文档；PC 登录页设置**参数错误**信封（**HTTP 仍 200**，类级 {@code badRequest = DINGO_422}
 * → {@code {"data":{message,status_code:422}}}，无 code 键）。
 *
 * <p>唯一可证文案：**缺少company_id** —— 无 claims 且 H5_COMPANY_ID 属性缺失；
 * 或 claims/属性中的 company_id 缺失/空白/非数字/&lt;1。
 *
 * <p>**本端点不读 query company_id**（与同控制器另两个方法不同）。
 */
@Schema(
		name = "ThemeFrontPcLoginPageSettingBadRequestEnvelope",
		description = "PC 登录页设置参数错误信封（HTTP 200，data.status_code=422）")
public class ThemeFrontPcLoginPageSettingBadRequestEnvelopeDoc {

	@Schema(description = "错误详情")
	public ThemeFrontPcLoginPageSettingBadRequestDataDoc data;

	@Schema(name = "ThemeFrontPcLoginPageSettingBadRequestData")
	public static class ThemeFrontPcLoginPageSettingBadRequestDataDoc {

		@Schema(description = "错误文案，固定「缺少company_id」", example = "缺少company_id")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
