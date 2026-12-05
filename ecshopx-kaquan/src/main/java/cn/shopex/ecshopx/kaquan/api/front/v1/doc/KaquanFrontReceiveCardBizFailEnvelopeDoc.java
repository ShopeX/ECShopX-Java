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

package cn.shopex.ecshopx.kaquan.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 领取优惠券业务失败包装信封（**HTTP 仍 200**，类级 @DingoResponse(resource=DINGO) → 嵌入 422，无 code 键）。
 * 证据（front UserDiscountController.receiveCard → UserDiscountReceiveCardService）固定文案：
 * claims 缺失/user_id 非正 → 「您还不是会员，无法领取优惠券」；company 缺陷 → 「删除卡券失败，信息有误」；手机号全空 → 「获取优惠券失败，信息有误」；
 * card_id 缺失/非正/查无 → 「该优惠券已失效」；end_date>0 且已过期 → 「优惠券已过期」；quantity≤已领 → 「优惠券已领完」；
 * kq_status≠正常 → 「优惠券状态异常」；grade_ids 不含会员等级 → 「会员等级不符合领取条件」；
 * vip_grade_ids 限定但付费功能未开 → 「付费会员功能未开启或不可用」/等级不符 → 「付费会员等级不符合领取条件」；
 * 个人已领≥get_limit → 「已超过个人限领数量」；导购券（coupon_type=guide）导购已发≥guide_issue_quantity → 「超过该券导购可领取的最大数量」；
 * INSERT 失败 → 「数据创建失败，请稍后重试」。
 */
@Schema(
		name = "KaquanFrontReceiveCardBizFailEnvelope",
		description = "领取优惠券业务失败包装信封（HTTP 200，data.status_code=422）")
public class KaquanFrontReceiveCardBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public KaquanFrontReceiveCardBizFailDataDoc data;

	@Schema(name = "KaquanFrontReceiveCardBizFailData")
	public static class KaquanFrontReceiveCardBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举）", example = "优惠券已领完")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}