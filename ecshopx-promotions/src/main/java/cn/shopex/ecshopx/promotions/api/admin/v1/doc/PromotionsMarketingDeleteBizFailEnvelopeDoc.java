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
 * 仅 OpenAPI 文档；删除满减满折业务失败信封（HTTP 仍 200）：
 * BadRequest / 单参 ResourceException → 类级 DINGO_422 → {"data":{message,status_code:422}}（无 code 键）。
 * 文案（MessageSource 按请求语言解析，缺省中文）：marketing_id 必填；
 * 活动不存在（promotions.marketing_activity.not_found，物理删除查无）；
 * 该活动不能删除（promotions.marketing_activity.cannot_delete_activity，非 waiting）；
 * 未查询到更新数据（promotions.marketing_activity.no_update_data_found，提前结束查无）。
 */
@Schema(name = "PromotionsMarketingDeleteBizFailEnvelope", description = "参数/状态失败（HTTP 200，data.status_code=422）")
public class PromotionsMarketingDeleteBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsMarketingDeleteBizFailDataDoc data;

	@Schema(name = "PromotionsMarketingDeleteBizFailData")
	public static class PromotionsMarketingDeleteBizFailDataDoc {

		@Schema(description = "错误文案：marketing_id 必填 / 活动不存在 / 该活动不能删除 / 未查询到更新数据（随请求语言本地化）", example = "该活动不能删除")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}
