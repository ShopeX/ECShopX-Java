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
 * 仅 OpenAPI 文档；content 数组元素（DB JSON 解析；默认由场景定义 row(column,title,keyword) 生成）。
 */
@Schema(name = "PromotionsWxaNoticeTemplateContentItem")
public class PromotionsWxaNoticeTemplateContentItemDoc {

	@Schema(description = "数据列名（如 order_id/pay_money/date）", example = "order_id")
	public String column;

	@Schema(description = "字段中文名", example = "订单号")
	public String title;

	@Schema(description = "微信模板关键词（如 character_string2/amount3/date8）", example = "character_string2")
	public String keyword;
}
