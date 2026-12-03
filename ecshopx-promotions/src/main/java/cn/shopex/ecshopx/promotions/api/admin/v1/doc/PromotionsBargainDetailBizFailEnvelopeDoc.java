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
 * 仅 OpenAPI 文档；助力详情失败信封（HTTP 仍 200）：类级 DINGO_422 → {"data":{message,status_code:422}}。
 * 文案：助力活动 id 必填（路径空白）/ 活动id格式不正确（非数字）/ 只能查看本商户的助力活动详情（查无/跨公司，本地化）/
 * 数据解析失败（people_range/help_pics DB JSON 非法，固定中文）。fieldErrors 不透出。
 */
@Schema(name = "PromotionsBargainDetailBizFailEnvelope")
public class PromotionsBargainDetailBizFailEnvelopeDoc {

	@Schema(description = "错误详情", example = "")
	public PromotionsBargainDetailBizFailDataDoc data;

}
