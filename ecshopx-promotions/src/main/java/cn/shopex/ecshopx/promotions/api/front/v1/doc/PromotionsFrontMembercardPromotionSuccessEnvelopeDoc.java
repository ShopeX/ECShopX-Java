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

package cn.shopex.ecshopx.promotions.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；付费会员卡成功信封（标准 ApiResult，promotions front
 * RegisterPromotionsController.getMembercardPromotions → RegisterPromotionsMembercardPromotionService）。
 *
 * <p>证据：data 恒 **1 键 status**，两种形态：
 * <ul>
 *   <li>**布尔 false** —— 无 membercard 类型注册营销配置 / is_open≠"true" / promotions_value 空或非 JSON 对象 /
 *       无有效 membercard.vip_grade_id / **内部任何异常被 catch 后降级**（只写 DEBUG 日志，不抛错）</li>
 *   <li>**18 键会员卡订单对象** —— 成功领取（{@code VipGradeOrderReceiveMembercardPromotionService}
 *       的 buildOrderResponseMap）</li>
 * </ul>
 *
 * <p>**副作用（GET 但有写）**：配置含 items/coupons 时分别发放商品权益与优惠券；
 * membercard.vip_grade_id>0 时 **INSERT vip_grade_order（order_status=DONE、source_type=receive、price=0）**、
 * 建立会员-等级关系、并写 Redis 集合 {@code MemberCard:{companyId}:{vip_type}:{yyyyMMdd}}。
 */
@Schema(
		name = "PromotionsFrontMembercardPromotionSuccessEnvelope",
		description = "付费会员卡成功信封（data.status 为 false 或 18 键订单对象）")
public class PromotionsFrontMembercardPromotionSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public PromotionsFrontMembercardPromotionDataDoc data;

	@Schema(name = "PromotionsFrontMembercardPromotionData")
	public static class PromotionsFrontMembercardPromotionDataDoc {

		@Schema(
				description =
						"**布尔 false**（未配置/未开启/配置无效/内部异常降级）或 **18 键会员卡订单对象**（领取成功）。"
								+ "完整样例见本操作 200 响应的 examples",
				oneOf = {Boolean.class, PromotionsFrontMembercardOrderDoc.class})
		public Object status;
	}

	/** 18 键订单对象：{@code buildOrderResponseMap}。 */
	@Schema(name = "PromotionsFrontMembercardOrder", description = "会员卡领取订单（18 键）")
	public static class PromotionsFrontMembercardOrderDoc {

		@Schema(description = "订单号（**字符串**）", example = "2026120712345678")
		public String order_id;

		@Schema(description = "会员卡等级 ID", example = "3")
		public Integer vip_grade_id;

		@Schema(description = "等级类型", example = "vip")
		public String lv_type;

		@Schema(description = "手机号（**claims 明文原样**；无 → 空串）", example = "13800000000")
		public String mobile;

		@Schema(description = "会员卡名称", example = "黄金会员")
		public String title;

		@Schema(description = "订单金额（**分**；赠送场景恒 0）", example = "0")
		public Integer price;

		@Schema(description = "卡种对象（custom 赠送为 {day,desc,name,price}；否则为配置 price_list 中匹配行的原样字段）")
		public PromotionsFrontMembercardCardTypeDoc card_type;

		@Schema(description = "折扣（来自等级 privileges 解析）", example = "10")
		public Integer discount;

		@Schema(description = "门店 ID（null → 0）", example = "0")
		public Long distributor_id;

		@Schema(description = "来源 ID（**字符串**；null → 空串）", example = "")
		public String source_id;

		@Schema(description = "来源类型（本场景恒 receive）", example = "receive")
		public String source_type;

		@Schema(description = "归属导购 ID（**字符串**；null → 空串）", example = "")
		public String monitor_id;

		@Schema(description = "订单状态（本场景恒 DONE）", example = "DONE")
		public String order_status;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1765123200")
		public Integer updated;

		@Schema(description = "币种类型（**本流程未显式赋值，通常为 null**）", example = "CNY")
		public String fee_type;

		@Schema(description = "汇率（**四舍五入为整数**；null → 0）", example = "0")
		public Integer fee_rate;

		@Schema(description = "币种符号（**本流程未显式赋值，通常为 null**）", example = "￥")
		public String fee_symbol;
	}

	/**
	 * card_type：custom 分支恒 4 键；非 custom 分支是会员卡配置 {@code price_list} 中 name 匹配行的
	 * **原样字段**（动态键，随配置而定），常见形态与 custom 一致（name/day/desc/price）。
	 * 真实样例：{@code {"day":30,"desc":"后台手动赠送30天","name":"custom","price":0}}。
	 */
	@Schema(
			name = "PromotionsFrontMembercardCardType",
			description =
					"卡种对象：custom 赠送恒 {day,desc,name,price}；非 custom 为配置 price_list 匹配行原样字段（动态键）。"
							+ "样例 {\"day\":30,\"desc\":\"后台手动赠送30天\",\"name\":\"custom\",\"price\":0}")
	public static class PromotionsFrontMembercardCardTypeDoc {

		@Schema(description = "有效天数（custom 分支恒有；配置行按配置而定）", example = "30")
		public Integer day;

		@Schema(description = "卡种说明（custom 分支为「后台手动赠送N天」）", example = "后台手动赠送30天")
		public String desc;

		@Schema(description = "卡种名（custom 分支恒 custom；否则为 price_list 行的 name）", example = "custom")
		public String name;

		@Schema(description = "卡种价格（custom 分支恒 0）", example = "0")
		public Integer price;
	}
}