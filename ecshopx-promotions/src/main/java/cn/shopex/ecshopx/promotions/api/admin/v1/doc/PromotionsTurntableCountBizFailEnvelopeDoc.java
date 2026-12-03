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
 * 仅 OpenAPI 文档；大转盘统计参数失败信封（HTTP 仍 200）：类级 DINGO_422 → {"data":{message,status_code:422}}。
 * 文案（本地化）：错误，活动id必传（activity_id 缺失/空白/0/≤0）/ 活动ID格式错误（非数字）。查无活动不报错（各计数 0）。
 */
@Schema(name = "PromotionsTurntableCountBizFailEnvelope")
public class PromotionsTurntableCountBizFailEnvelopeDoc {

	@Schema(description = "错误详情", example = "")
	public PromotionsTurntableCountBizFailDataDoc data;

}
