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
 * 仅 OpenAPI 文档；活动失效业务失败信封（HTTP 仍 200）：单参 Resource → 类级 DINGO_422 → {"data":{message,status_code:422}}。
 * 文案（MessageSource 本地化）：未查询到更新数据（activity_id 空白/非数字/≤0/查无/UPDATE 0 行）/
 * 活动失效更新后读取数据失败（回读 null）。
 */
@Schema(name = "PromotionsAutomationInvalidBizFailEnvelope")
public class PromotionsAutomationInvalidBizFailEnvelopeDoc {

	@Schema(description = "错误详情", example = "")
	public PromotionsAutomationInvalidBizFailDataDoc data;

}
