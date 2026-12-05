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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 结算选券列表行（front UserDiscountController.newGetCardList →
 * {@code UserDiscountNewGetCardListResponseFormatter.formatCard} 白名单输出）。
 * 基础：SQL DISTINCT 用户券 49 列 + 模板 description/source_type/source_id；formatter 大量**字符串化**
 * （id/user_id/company_id/card_id/status/get_date/discount/least_cost/reduce_cost/most_cost/salesperson_id/use_limited/remain_times/use_bound/used_time/expired_time/source_id → String，null 省略）；
 * is_give_by_friend/is_return_back/is_chat_room → **字符串 "1"/"0"**；begin_date/end_date → yyyy-MM-dd（上海）或 null；
 * rel_item_ids → **恒字符串数组**（空白/all → ["all"]）；consume_source 等 17 个可空键恒在（null 保留）。
 * 评估器追加：valid 布尔（时间/金额门槛/店铺/门店判定）、tagClass（used/notstarted/overdue，进行中无键）、
 * invalid_desc（已使用/未到使用时间/已过期/订单金额需有大于0元/订单金额需满N元/不适用于该店铺/不适用于该门店；valid 时无键）、
 * coupon（含 valid；金额/折扣字符串化）、itemIfall 布尔、itemList（Long 数组，全场 → []）、
 * storeList（**微信门店行对象数组**，29 键，非店名）、ifall 布尔。
 */
@Schema(name = "KaquanFrontNewCardRow", description = "结算选券行（字符串化白名单 + 可用性评估键）")
public class KaquanFrontNewCardRowDoc {

	@Schema(description = "用户券记录 ID（字符串）", example = "1001")
	public String id;

	@Schema(description = "用户 ID（字符串）", example = "101")
	public String user_id;

	@Schema(description = "公司 ID（字符串）", example = "38")
	public String company_id;

	@Schema(description = "券模板 ID（字符串）", example = "1")
	public String card_id;

	@Schema(description = "券码", example = "900123456789", nullable = true)
	public String code;

	@Schema(description = "来源类型（优先券模板 source_type）", example = "admin", nullable = true)
	public String source_type;

	@Schema(description = "券状态（字符串：1/2/4/10）", example = "1")
	public String status;

	@Schema(description = "卡券类型（本端点仅 discount/cash）", example = "cash")
	public String card_type;

	@Schema(description = "适用平台（缺省过滤 mall）", example = "mall")
	public String use_platform;

	@Schema(description = "有效期开始（yyyy-MM-dd 字符串；epoch≤0/null → null）", example = "2026-06-08", nullable = true)
	public String begin_date;

	@Schema(description = "有效期结束（yyyy-MM-dd 字符串）", example = "2026-07-08", nullable = true)
	public String end_date;

	@Schema(description = "领取时间（epoch 秒字符串）", example = "1780848000")
	public String get_date;

	@Schema(description = "券名称", example = "满减券")
	public String title;

	@Schema(description = "券颜色", example = "Color010")
	public String color;

	@Schema(description = "折扣（百分比原值字符串）", example = "0")
	public String discount;

	@Schema(description = "起用金额（分，字符串）", example = "10000")
	public String least_cost;

	@Schema(description = "减免金额（分，字符串）", example = "1000")
	public String reduce_cost;

	@Schema(description = "适用微信门店（库原值 all 或逗号串）", example = "all")
	public String rel_shops_ids;

	@ArraySchema(arraySchema = @Schema(description = "适用商品 token 数组（**恒数组**；空白/all → [\"all\"]）"))
	public List<String> rel_item_ids;

	@Schema(description = "适用店铺（库原值 all 或逗号串）", example = "all")
	public String rel_distributor_ids;

	@Schema(description = "核销来源（恒在，可 null）", nullable = true)
	public String consume_source;

	@Schema(description = "领取外部标识（恒在，可 null）", nullable = true)
	public String get_outer_str;

	@Schema(description = "核销门店名（恒在，可 null）", nullable = true)
	public String location_name;

	@Schema(description = "核销员工 openId（恒在，可 null）", nullable = true)
	public String staff_open_id;

	@Schema(description = "核销验证码（恒在，可 null）", nullable = true)
	public String verify_code;

	@Schema(description = "核销备注金额（恒在，可 null）", nullable = true)
	public String remark_amount;

	@Schema(description = "核销外部说明（恒在，可 null）", nullable = true)
	public String consume_outer_str;

	@Schema(description = "核销交易号（恒在，可 null）", nullable = true)
	public String trans_id;

	@Schema(description = "核销订单金额（恒在，可 null）", nullable = true)
	public String fee;

	@Schema(description = "核销订单原金额（恒在，可 null）", nullable = true)
	public String original_fee;

	@Schema(description = "核销门店 ID（恒在，可 null）", nullable = true)
	public String location_id;

	@Schema(description = "使用场景", example = "ONLINE")
	public String use_scenes;

	@Schema(description = "最高消费限额（分，字符串）", example = "99999900")
	public String most_cost;

	@Schema(description = "使用条件（库 JSON 原文串，不解析）", nullable = true)
	public String use_condition;

	@Schema(description = "是否好友赠送（**字符串 \"1\"/\"0\"**）", example = "0")
	public String is_give_by_friend;

	@Schema(description = "转赠前原券码（恒在，可 null）", nullable = true)
	public String old_code;

	@Schema(description = "赠送好友 openId（恒在，可 null）", nullable = true)
	public String friend_open_id;

	@Schema(description = "是否退回（字符串 \"1\"/\"0\"）", example = "0")
	public String is_return_back;

	@Schema(description = "是否群聊领取（字符串 \"1\"/\"0\"）", example = "0")
	public String is_chat_room;

	@Schema(description = "导购 ID（字符串）", example = "0")
	public String salesperson_id;

	@Schema(description = "导购企微 userid", nullable = true)
	public String salesperson_code;

	@Schema(description = "是否限次（字符串）", example = "0")
	public String use_limited;

	@Schema(description = "剩余次数（字符串）", example = "0")
	public String remain_times;

	@Schema(description = "商品适用范围（字符串：0 全场/1 商品/2 分类/3 标签/4 品牌）", example = "0")
	public String use_bound;

	@Schema(description = "适用分类（恒在，可 null）", nullable = true)
	public String rel_category_ids;

	@Schema(description = "适用范围说明", nullable = true)
	public String apply_scope;

	@Schema(description = "核销时间（epoch 秒字符串）", nullable = true)
	public String used_time;

	@Schema(description = "兑换锁定到期（epoch 秒字符串）", nullable = true)
	public String expired_time;

	@Schema(description = "活动名称（恒在，可 null）", nullable = true)
	public String activity_name;

	@Schema(description = "大润发券码（恒在，可 null）", nullable = true)
	public String dm_card_code;

	@Schema(description = "券说明（券模板 description）", nullable = true)
	public String description;

	@Schema(description = "来源 ID（优先券模板 source_id，字符串）", example = "0")
	public String source_id;

	@Schema(description = "是否当前可用（时间/金额门槛/店铺/门店综合判定；布尔）", example = "true")
	public Boolean valid;

	@Schema(description = "券摘要（card_id/title/code/card_type/valid 恒在；cash 加 least_cost/reduce_cost、discount 加 discount，均字符串化）")
	public CouponDoc coupon;

	@Schema(description = "是否全场商品（use_bound≤0 或 rel_item_ids=all → true）", example = "true")
	public Boolean itemIfall;

	@ArraySchema(arraySchema = @Schema(description = "参与金额门槛计算的商品 ID 数组（Long；全场 → []）"))
	public List<Long> itemList;

	@ArraySchema(arraySchema = @Schema(description = "适用微信门店行数组（**29 键门店对象**，非店名；all → 全部有效门店前 50）"),
			schema = @Schema(implementation = KaquanFrontWxShopRowDoc.class))
	public List<KaquanFrontWxShopRowDoc> storeList;

	@Schema(description = "是否全部门店（rel_shops_ids 为 all/空 → true）", example = "true")
	public Boolean ifall;

	@Schema(description = "状态标签（used/notstarted/overdue；进行中无本键）", example = "used")
	public String tagClass;

	@Schema(description = "不可用原因（已使用/未到使用时间/已过期/订单金额需有大于0元/订单金额需满N元/不适用于该店铺/不适用于该门店；valid=true 无本键）",
			example = "订单金额需满100元")
	public String invalid_desc;

	@Schema(name = "KaquanFrontNewCardCoupon", description = "结算选券摘要（含 valid）")
	public static class CouponDoc {

		@Schema(description = "券模板 ID（字符串）", example = "1")
		public String card_id;

		@Schema(description = "券名称", example = "满减券", nullable = true)
		public String title;

		@Schema(description = "券码", example = "900123456789", nullable = true)
		public String code;

		@Schema(description = "卡券类型", example = "cash")
		public String card_type;

		@Schema(description = "是否可用（与行 valid 同值）", example = "true")
		public Boolean valid;

		@Schema(description = "起用金额（分，字符串；**仅 cash**）", example = "10000")
		public String least_cost;

		@Schema(description = "减免金额（分，字符串；**仅 cash**）", example = "1000")
		public String reduce_cost;

		@Schema(description = "折扣（字符串；**仅 discount**）", example = "15")
		public String discount;
	}
}