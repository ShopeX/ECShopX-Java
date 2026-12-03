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
 * 仅 OpenAPI 文档；活动有效数量检查失败信封（HTTP 仍 200）：类级 DINGO_422 → {"data":{message,status_code:422}}。
 * 文案（MessageSource 本地化）：请选择正确的营销活动（activity_type 缺失/带首尾空白/非 5 枚举）/
 * 当前营销活动不可再添加（该类型 valid 活动数 ≥1）。
 */
@Schema(name = "PromotionsAutomationValidNumBizFailEnvelope")
public class PromotionsAutomationValidNumBizFailEnvelopeDoc {

	@Schema(description = "错误详情", example = "")
	public PromotionsAutomationValidNumBizFailDataDoc data;

}
