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
 * 仅 OpenAPI 文档；大转盘详情失败信封（HTTP 仍 200）：类级 DINGO_422 → {"data":{message,status_code:422}}。
 * 文案（本地化含中文兜底）：错误，活动id必传 / 活动ID格式错误 / 错误，id为：{id} 的活动不存在 /
 * 奖项数据格式错误（prize_data DB JSON 非法）/ 活动模板配置格式错误（activity_template_config 非法或 gameConfig 非对象）。
 */
@Schema(name = "PromotionsTurntableDetailBizFailEnvelope")
public class PromotionsTurntableDetailBizFailEnvelopeDoc {

	@Schema(description = "错误详情", example = "")
	public PromotionsTurntableDetailBizFailDataDoc data;

}
