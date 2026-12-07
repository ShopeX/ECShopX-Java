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
 * 仅 OpenAPI 文档；模板详情**参数错误**信封（**HTTP 仍 200**，类级 {@code badRequest = DINGO_400}）。
 *
 * <p>同一 Dingo 形态下有两种嵌入码：
 * <ul>
 *   <li>**422** —— template_name 缺省/空白：「缺少模板展示类型」（构造时显式传 422）</li>
 *   <li>**400** —— company 上下文缺失/非数字/≤0：「缺少company_id」；
 *       或 distributor_id **传了但为空白/非整数**：「缺少门店id」（缺省不传则视为 0，不报错）</li>
 * </ul>
 */
@Schema(
		name = "ThemeFrontPagesTemplateDetailBadRequestEnvelope",
		description = "模板详情参数错误信封（HTTP 200；缺模板类型 422，其余 400）")
public class ThemeFrontPagesTemplateDetailBadRequestEnvelopeDoc {

	@Schema(description = "错误详情")
	public ThemeFrontPagesTemplateDetailBadRequestDataDoc data;

	@Schema(name = "ThemeFrontPagesTemplateDetailBadRequestData")
	public static class ThemeFrontPagesTemplateDetailBadRequestDataDoc {

		@Schema(
				description = "错误文案",
				example = "缺少模板展示类型",
				allowableValues = {"缺少模板展示类型", "缺少company_id", "缺少门店id"})
		public String message;

		@Schema(
				description = "嵌入状态码（缺模板类型 422；company/门店参数 400；HTTP 均为 200）",
				example = "422",
				allowableValues = {"400", "422"})
		public Integer status_code;
	}
}
