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
 * 仅 OpenAPI 文档；终止助力失败 data（message + status_code 422）。
 */
@Schema(name = "PromotionsBargainTerminateBizFailData")
public class PromotionsBargainTerminateBizFailDataDoc {

	@Schema(description = "错误文案：废除助力活动出错. / 助力活动不存在！ / bargain_id={id}的助力活动不存在 / 数据解析失败", example = "废除助力活动出错.")
	public String message;

	@Schema(description = "嵌入状态码，固定 422", example = "422")
	public Integer status_code;
}
