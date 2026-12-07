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

package cn.shopex.ecshopx.popularize.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；更新推广员成功信封（标准 ApiResult，popularize front PromoterController.updatePromoterInfo →
 * PromoterUpdateInfoService.updatePromoterInfo）。
 *
 * <p>证据：控制器 {@code payload.isEmpty()} → {@code ApiResult.ok(Collections.emptyList())}，
 * 即 **data 为空数组 []**（6 键全假值时）；否则原样返回服务 Map，服务仅三种出口：
 * <ul>
 *   <li>无字段补丁 + shop_status 判真 → {@code {status:true}}（**布尔**）</li>
 *   <li>有字段补丁 → {@code {total_count:1, list:[...]}}；list 恒 1 元素：
 *       回读命中 → {@code promoterRowAsDbMap} 的 **25 键数据库行**（不脱敏、无会员富化键）；
 *       回读为 null（UPDATE 影响 0 行，如本人尚无推广员行）→ 元素退化为布尔 {@code true}</li>
 * </ul>
 *
 * <p>副作用：shop_status 判真时 {@code PromoterShopStatusUpdateService.updatePromoterShop}（@Transactional，
 * UPDATE shop_status=2 WHERE id）；有补丁时 {@code UPDATE popularize_promoter SET <命中列> WHERE user_id=?}
 * （**不带 company_id 条件**，影响行数不校验）+ 回读 {@code WHERE user_id LIMIT 1}。无异步、无第三方调用。
 */
@Schema(
		name = "PopularizeFrontUpdatePromoterSuccessEnvelope",
		description = "更新推广员成功信封（data 三形态之一：[] / {status:true} / {total_count,list}）")
public class PopularizeFrontUpdatePromoterSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description =
					"结果三形态（互斥）：① 空数组 []（无字段补丁且 shop_status 未判真，控制器 emptyList）；"
							+ "② 对象 {status:true}（无字段补丁但 shop_status 判真，开店申请已处理）；"
							+ "③ 对象 {total_count:1,list:[行|true]}（有字段补丁）。"
							+ "完整样例见本操作 200 响应的 examples")
	@ArraySchema(
			arraySchema = @Schema(description = "data 为数组时恒空"),
			schema =
					@Schema(
							oneOf = {
								PopularizeFrontUpdatePromoterShopOnlyDataDoc.class,
								PopularizeFrontUpdatePromoterPatchDataDoc.class
							}))
	public List<Object> data;

	/** 形态②：服务 {@code Map.of("status", Boolean.TRUE)}。 */
	@Schema(name = "PopularizeFrontUpdatePromoterShopOnlyData")
	public static class PopularizeFrontUpdatePromoterShopOnlyDataDoc {

		@Schema(description = "恒布尔 true（开店申请分支已处理；含「已开店不写库」的无操作成功）", example = "true")
		public Boolean status;
	}

	/** 形态③：服务 {@code out.put("total_count", 1L)} + {@code out.put("list", singletonList(...))}。 */
	@Schema(name = "PopularizeFrontUpdatePromoterPatchData")
	public static class PopularizeFrontUpdatePromoterPatchDataDoc {

		@Schema(description = "恒 1（服务写死 1L，非实际影响行数）", example = "1")
		public Long total_count;

		@ArraySchema(
				minItems = 1,
				maxItems = 1,
				arraySchema =
						@Schema(
								description =
										"恒 1 元素：回读命中 → 25 键推广员行；回读为 null（UPDATE 影响 0 行）→ 布尔 true"),
				schema =
						@Schema(
								oneOf = {
									PopularizeFrontUpdatePromoterRowDoc.class,
									Boolean.class
								}))
		public List<Object> list;
	}

	/**
	 * 25 键数据库行。证据：{@code PromoterUpdateInfoService.promoterRowAsDbMap}（core table columns only，
	 * 无会员摘要、无脱敏）。null → "" 的字符串列见各字段说明。
	 */
	@Schema(name = "PopularizeFrontUpdatePromoterRow", description = "推广员数据库行（25 键，未脱敏）")
	public static class PopularizeFrontUpdatePromoterRowDoc {

		@Schema(description = "推广员主键（Long）", example = "2")
		public Long id;

		@Schema(description = "推广员主键的**字符串**形态（id 为 null 时 \"0\"）", example = "2")
		public String promoter_id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "会员用户 ID", example = "102")
		public Long user_id;

		@Schema(description = "推广员身份 ID（默认 0）", example = "0")
		public Long identity_id;

		@Schema(description = "是否可发展下级分销员（0/1）", example = "0")
		public Integer is_subordinates;

		@Schema(description = "上级会员 ID（null → 0）", example = "0")
		public Long pid;

		@Schema(description = "上级手机号（null → 空串；**不脱敏**）", example = "13800000000")
		public String pmobile;

		@Schema(description = "上级推广员名称（null → 空串）", example = "")
		public String pname;

		@Schema(description = "自定义店铺名称（null → 空串；本次可被 shop_name 更新）", example = "张三的小店")
		public String shop_name;

		@Schema(description = "提现支付宝姓名（null → 空串；本次可被 alipay_name 更新）", example = "张三")
		public String alipay_name;

		@Schema(description = "推广店铺描述（null → 空串；本次可被 brief 更新）", example = "好物精选，欢迎选购")
		public String brief;

		@Schema(description = "推广店铺封面（null → 空串；本次可被 shop_pic 更新）", example = "https://cdn.example.com/shop-cover.jpg")
		public String shop_pic;

		@Schema(description = "提现支付宝账号（null → 空串；本次可被 alipay_account 更新）", example = "zhangsan@example.com")
		public String alipay_account;

		@Schema(description = "推广员等级", example = "1")
		public Integer grade_level;

		@Schema(description = "是否为推广员（0/1）", example = "1")
		public Integer is_promoter;

		@Schema(description = "开店状态 0 未开店 1 已开店 2 申请中 3 禁用 4 申请审核拒绝", example = "2")
		public Integer shop_status;

		@Schema(description = "审核拒绝原因（null → 空串；本入口 reason 传 null，不改该列）", example = "")
		public String reason;

		@Schema(description = "是否禁用（0 有效 / 1 禁用）", example = "0")
		public Integer disabled;

		@Schema(description = "是否有购买记录（0/1）", example = "0")
		public Integer is_buy;

		@Schema(description = "推广员名称（null → 空串）", example = "")
		public String promoter_name;

		@Schema(description = "地区 ID（**字符串**；null → 空串）", example = "")
		public String regions_id;

		@Schema(description = "地址（null → 空串）", example = "")
		public String address;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒；可 null —— 本入口的 UPDATE 不写该列）", example = "1765123200")
		public Integer updated;
	}
}