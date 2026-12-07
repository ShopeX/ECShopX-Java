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
 * 仅 OpenAPI 文档；TDK 配置**失败**信封（**HTTP 仍 200**，Dingo 形态）。
 *
 * <ul>
 *   <li>**缺少company_id**（嵌入 **400**）—— 未传 query company_id、有 H5 claims 但公司属性缺失/非数字/≤0</li>
 *   <li>**不存在的多语言配置,请检查 application.yml 中 langue.list 配置**（嵌入 **422**）——
 *       Redis 键命中且 JSON 合法，但服务未配置多语言列表</li>
 * </ul>
 */
@Schema(name = "ThemeFrontTdkFailEnvelope", description = "TDK 配置失败信封（HTTP 200；缺 company 400，语言未配置 422）")
public class ThemeFrontTdkFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public ThemeFrontTdkFailDataDoc data;

	@Schema(name = "ThemeFrontTdkFailData")
	public static class ThemeFrontTdkFailDataDoc {

		@Schema(
				description = "错误文案",
				example = "缺少company_id",
				allowableValues = {
					"缺少company_id",
					"不存在的多语言配置,请检查 application.yml 中 langue.list 配置"
				})
		public String message;

		@Schema(
				description = "嵌入状态码（缺 company 400；多语言未配置 422；HTTP 均为 200）",
				example = "400",
				allowableValues = {"400", "422"})
		public Integer status_code;
	}
}
