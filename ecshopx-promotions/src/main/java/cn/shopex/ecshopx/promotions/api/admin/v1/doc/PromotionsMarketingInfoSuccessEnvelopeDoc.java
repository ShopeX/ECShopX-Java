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
 * 仅 OpenAPI 文档；满减满折详情成功信封（标准 ApiResult，MarketingActivityController.getMarketingActivityInfo）。
 * data = 详情对象（见 PromotionsMarketingInfoData）。查无活动 → 422「活动不存在」。
 * @Activated(routeAlias="marketing.info")。
 */
@Schema(name = "PromotionsMarketingInfoSuccessEnvelope")
public class PromotionsMarketingInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "活动详情")
	public PromotionsMarketingInfoDataDoc data;
}
