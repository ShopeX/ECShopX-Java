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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；满减满折详情参数/业务失败信封（HTTP 仍 200）：
 * BadRequest（marketing_id 缺失/非正/前导解析失败）→「marketing_id 必填」；Resource（查无）→「活动不存在」。
 * 类级 DINGO_422 → {"data":{message,status_code:422}}（无 code 键）。
 */
@Schema(name = "PromotionsMarketingInfoBizFailEnvelope", description = "参数/查无失败（HTTP 200，data.status_code=422）")
public class PromotionsMarketingInfoBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsMarketingInfoBizFailDataDoc data;

	@Schema(name = "PromotionsMarketingInfoBizFailData")
	public static class PromotionsMarketingInfoBizFailDataDoc {

		@Schema(description = "错误文案：marketing_id 必填 / 活动不存在", example = "活动不存在")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}
