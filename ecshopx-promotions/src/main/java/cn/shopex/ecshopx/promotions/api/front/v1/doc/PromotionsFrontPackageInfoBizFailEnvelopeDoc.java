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

package cn.shopex.ecshopx.promotions.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；组合商品详情**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <p>唯一可证文案：**未查到相关组合商品**（服务内硬编码，非 i18n），
 * 触发条件：按 (package_id, company_id) 查无活动行。
 *
 * <p>**packageId 走 LeadingNumberParser**（取前导数字，非数字 → 0），
 * 因此路径段非法不会报「格式错误」，只会落到这条 422。
 */
@Schema(
		name = "PromotionsFrontPackageInfoBizFailEnvelope",
		description = "组合商品详情业务失败信封（HTTP 200，data.status_code=422）")
public class PromotionsFrontPackageInfoBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsFrontPackageInfoBizFailDataDoc data;

	@Schema(name = "PromotionsFrontPackageInfoBizFailData")
	public static class PromotionsFrontPackageInfoBizFailDataDoc {

		@Schema(description = "错误文案，固定「未查到相关组合商品」", example = "未查到相关组合商品")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}