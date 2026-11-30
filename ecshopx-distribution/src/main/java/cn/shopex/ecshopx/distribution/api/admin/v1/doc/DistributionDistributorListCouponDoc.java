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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；店铺列表行 discountCardList 元素（进行中优惠券，DiscountCardOngoingListBySourceService.mapOngoingByDistributorIds:61-82）。
 * 恒 15 键；仅 source_type=distributor、kq_status=0、固定天数或固定时间范围且当前在有效期内的卡券；按 created 倒序。
 * receive 由字符串「1/true」归一为 Integer 1，否则 0。
 */
@Schema(name = "DistributionDistributorListCoupon", description = "店铺进行中优惠券（恒 15 键）")
public class DistributionDistributorListCouponDoc {

	@Schema(description = "卡券 ID", example = "1")
	public Long card_id;

	@Schema(description = "卡券类型：discount 折扣券 / cash 代金券 / gift 兑换券 / new_gift 兑换券(新)", example = "cash")
	public String card_type;

	@Schema(description = "卡券名", example = "满减券")
	public String title;

	@Schema(description = "券颜色值", example = "#FF0000")
	public String color;

	@Schema(description = "有效期类型：DATE_TYPE_FIX_TERM 固定天数 / DATE_TYPE_FIX_TIME_RANGE 固定时间范围", example = "DATE_TYPE_FIX_TIME_RANGE")
	public String date_type;

	@Schema(description = "有效期开始时间（Unix 秒，可空）", nullable = true, example = "1700000000")
	public Integer begin_date;

	@Schema(description = "有效期结束时间（Unix 秒，可空）", nullable = true, example = "1800000000")
	public Integer end_date;

	@Schema(description = "有效期有效天数（可空）", nullable = true, example = "30")
	public Integer fixed_term;

	@Schema(description = "卡券数量", example = "100")
	public Integer quantity;

	@Schema(description = "折扣券打折额度（百分比，可空）", nullable = true, example = "80")
	public Integer discount;

	@Schema(description = "代金券起用金额（分，可空）", nullable = true, example = "1000")
	public Integer least_cost;

	@Schema(description = "代金券最高消费限额（分，可空）", nullable = true, example = "99999900")
	public Integer most_cost;

	@Schema(description = "代金券减免金额 / 兑换券起用金额（分，可空）", nullable = true, example = "500")
	public Integer reduce_cost;

	@Schema(description = "每人可领券数量限制（可空）", nullable = true, example = "1")
	public Integer get_limit;

	@Schema(description = "是否前台直接领取（归一为 0/1）", example = "1")
	public Integer receive;
}