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
 * 仅 OpenAPI 文档；终止助力业务失败信封（HTTP 仍 200）：类级 DINGO_422 → {"data":{message,status_code:422}}（fieldErrors 不透出）。
 * 文案（本地化）：废除助力活动出错.（路径空白/非数字/<1 三种共用）/ 助力活动不存在！（selectById 查无）/
 * bargain_id={id}的助力活动不存在（UPDATE 0 行/回读 null）/ 数据解析失败（回读行 people_range/help_pics DB JSON 非法）。
 */
@Schema(name = "PromotionsBargainTerminateBizFailEnvelope")
public class PromotionsBargainTerminateBizFailEnvelopeDoc {

	@Schema(description = "错误详情", example = "")
	public PromotionsBargainTerminateBizFailDataDoc data;

}
