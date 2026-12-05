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


package cn.shopex.ecshopx.distribution.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；店铺卡券行（listOngoingShopCards 16 列 snake 原样；receive 归一 0/1 Integer；kq_status=0 进行中）。
 */
@Schema(name = "DistributionShopListCardRow")
public class DistributionShopListCardRowDoc {

	@Schema(description = "卡券 id")
	public Long card_id;

	@Schema(description = "卡券类型")
	public String card_type;

	@Schema(description = "标题")
	public String title;

	@Schema(description = "颜色")
	public String color;

	@Schema(description = "日期类型")
	public String date_type;

	@Schema(description = "开始日期")
	public Object begin_date;

	@Schema(description = "结束日期")
	public Object end_date;

	@Schema(description = "固定有效期")
	public Object fixed_term;

	@Schema(description = "数量")
	public Object quantity;

	@Schema(description = "折扣")
	public Object discount;

	@Schema(description = "最低消费")
	public Object least_cost;

	@Schema(description = "最高消费")
	public Object most_cost;

	@Schema(description = "减免金额")
	public Object reduce_cost;

	@Schema(description = "领取限制")
	public Object get_limit;

	@Schema(description = "已领取（归一 0/1）", example = "0")
	public Integer receive;

	@Schema(description = "来源店铺 id")
	public Long source_id;
}
