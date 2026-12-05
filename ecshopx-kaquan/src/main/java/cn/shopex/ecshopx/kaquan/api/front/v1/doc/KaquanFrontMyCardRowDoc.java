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
 * 仅 OpenAPI 文档；H5 我的卡券列表行（front UserDiscountController.getMyUserCardList → UserDiscountMyUserCardListService）。
 * 证据：SQL {@code selectMyUserCardListPage}——SELECT DISTINCT kudc.*（kaquan_user_discount 49 列，camelToSnake 归一）
 * + kdc.description + kdc.source_id，**source_type 取券模板值**（card_template_source_type 覆写后移除该临时键）。
 * decorateRow：begin_date/end_date → **yyyy-MM-dd（Asia/Shanghai）字符串**（原值 null 则不写）；
 * tagClass（status=2 → used；否则 begin>now 且 end>now → notstarted；end<now → overdue；其余无本键）；
 * coupon 摘要（card_id 非 null 才写；title/code/card_type null → ""；cash 加 least_cost/reduce_cost；discount 加 discount **Integer**）；
 * 后置 distributor_id（source_type=distributor → source_id Long；admin → 0；其他 → null）与 distributor_info（0 → 平台自营占位 73 键；>0 命中 → 4 键简要；未命中 → {}）。
 */
@Schema(name = "KaquanFrontMyCardRow", description = "我的卡券行（用户券 49 列 + 模板/展示追加键）")
public class KaquanFrontMyCardRowDoc {

	@Schema(description = "用户券记录 ID", example = "1001")
	public Long id;

	@Schema(description = "用户 ID", example = "101")
	public Long user_id;

	@Schema(description = "公司 ID", example = "38")
	public Long company_id;

	@Schema(description = "券模板 ID", example = "1", nullable = true)
	public Long card_id;

	@Schema(description = "券码", example = "900123456789", nullable = true)
	public String code;

	@Schema(description = "来源类型（**取券模板 source_type**：admin/distributor 等）", example = "admin", nullable = true)
	public String source_type;

	@Schema(description = "券状态（1 未使用 / 2 已核销 / 4 部分使用 / 5·6 失效 / 10 兑换锁定）", example = "1", nullable = true)
	public Integer status;

	@Schema(description = "卡券类型（cash/discount/new_gift/gift/money）", example = "cash", nullable = true)
	public String card_type;

	@Schema(description = "适用平台（库值）", example = "mall", nullable = true)
	public String use_platform;

	@Schema(description = "有效期开始（**yyyy-MM-dd 字符串**，Asia/Shanghai）", example = "2026-06-08", nullable = true)
	public String begin_date;

	@Schema(description = "有效期结束（**yyyy-MM-dd 字符串**）", example = "2026-07-08", nullable = true)
	public String end_date;

	@Schema(description = "领取时间（epoch 秒）", example = "1780848000", nullable = true)
	public Integer get_date;

	@Schema(description = "券名称（用户券快照值）", example = "满减券", nullable = true)
	public String title;

	@Schema(description = "券颜色", example = "Color010", nullable = true)
	public String color;

	@Schema(description = "折扣（库存百分比原值）", example = "0", nullable = true)
	public Integer discount;

	@Schema(description = "起用金额（分）", example = "10000", nullable = true)
	public Integer least_cost;

	@Schema(description = "减免金额（分）", example = "1000", nullable = true)
	public Integer reduce_cost;

	@Schema(description = "适用微信门店（库原值：all 或逗号串）", example = "all", nullable = true)
	public String rel_shops_ids;

	@Schema(description = "适用商品（库原值：all 或逗号串）", example = "all", nullable = true)
	public String rel_item_ids;

	@Schema(description = "适用店铺（库原值：all 或 \",id,\" 串）", example = "all", nullable = true)
	public String rel_distributor_ids;

	@Schema(description = "核销来源（库值）", nullable = true)
	public String consume_source;

	@Schema(description = "领取外部标识（库值）", nullable = true)
	public String get_outer_str;

	@Schema(description = "核销门店名（库值）", nullable = true)
	public String location_name;

	@Schema(description = "核销员工 openId（库值）", nullable = true)
	public String staff_open_id;

	@Schema(description = "核销验证码（库值）", nullable = true)
	public String verify_code;

	@Schema(description = "核销备注金额（库值字符串）", nullable = true)
	public String remark_amount;

	@Schema(description = "核销外部说明（如 买单核销 / 用户自助核销）", nullable = true)
	public String consume_outer_str;

	@Schema(description = "核销关联交易号（库值）", nullable = true)
	public String trans_id;

	@Schema(description = "核销订单金额（库值字符串）", nullable = true)
	public String fee;

	@Schema(description = "核销订单原金额（库值字符串）", nullable = true)
	public String original_fee;

	@Schema(description = "核销门店 ID（库值字符串）", nullable = true)
	public String location_id;

	@Schema(description = "使用场景（SELF/SWEEP/ONLINE 等）", example = "ONLINE", nullable = true)
	public String use_scenes;

	@Schema(description = "最高消费限额（分）", example = "99999900", nullable = true)
	public Integer most_cost;

	@Schema(description = "使用条件（库 JSON 原文串，本端点不解析）", nullable = true)
	public String use_condition;

	@Schema(description = "是否好友赠送（布尔）", example = "false", nullable = true)
	public Boolean is_give_by_friend;

	@Schema(description = "转赠前原券码（库值）", nullable = true)
	public String old_code;

	@Schema(description = "赠送好友 openId（库值）", nullable = true)
	public String friend_open_id;

	@Schema(description = "是否退回（布尔）", example = "false", nullable = true)
	public Boolean is_return_back;

	@Schema(description = "是否群聊领取（布尔）", example = "false", nullable = true)
	public Boolean is_chat_room;

	@Schema(description = "导购 ID（库值）", example = "0", nullable = true)
	public Long salesperson_id;

	@Schema(description = "导购企微 userid（库值）", nullable = true)
	public String salesperson_code;

	@Schema(description = "是否限次使用（库值）", nullable = true)
	public Integer use_limited;

	@Schema(description = "剩余可用次数（库值）", nullable = true)
	public Integer remain_times;

	@Schema(description = "商品适用范围（0 全场/1 指定商品/2 分类/3 标签/4 品牌）", example = "0", nullable = true)
	public Integer use_bound;

	@Schema(description = "适用分类（库逗号串原值）", nullable = true)
	public String rel_category_ids;

	@Schema(description = "适用范围说明（库值）", nullable = true)
	public String apply_scope;

	@Schema(description = "核销时间（epoch 秒）", nullable = true)
	public Integer used_time;

	@Schema(description = "兑换锁定到期时间（epoch 秒）", nullable = true)
	public Integer expired_time;

	@Schema(description = "活动名称（库值）", nullable = true)
	public String activity_name;

	@Schema(description = "大润发券码（库值）", nullable = true)
	public String dm_card_code;

	@Schema(description = "券说明（**券模板 description**，LEFT JOIN 取值；模板缺失 → null）", nullable = true)
	public String description;

	@Schema(description = "来源 ID（**券模板 source_id**；配合 source_type 推导 distributor_id）", example = "0", nullable = true)
	public Long source_id;

	@Schema(description = "状态标签（status=2 → used；未开始 → notstarted；已过期 → overdue；进行中无本键）", example = "used")
	public String tagClass;

	@Schema(description = "券摘要（card_id 非 null 才写；title/code/card_type null → 空串；cash 加金额分；discount 加 discount Integer）")
	public CouponDoc coupon;

	@Schema(description = "店铺归属（source_type=distributor → source_id Long（非法 → null）；admin → 0；其他 → null）", example = "0", nullable = true)
	public Long distributor_id;

	@Schema(description = "店铺信息：distributor_id=0 → 平台自营占位 73 键；>0 命中 → 4 键简要；未命中 → {}",
			oneOf = {KaquanFrontDistributorSelfInfoDoc.class, KaquanFrontDistributorBriefDoc.class})
	public Object distributor_info;

	@Schema(name = "KaquanFrontMyCardCoupon", description = "我的卡券摘要（类型条件键）")
	public static class CouponDoc {

		@Schema(description = "券模板 ID（原值 null 时无本键）", example = "1")
		public Long card_id;

		@Schema(description = "券名称（null → 空串）", example = "满减券")
		public String title;

		@Schema(description = "券码（null → 空串）", example = "900123456789")
		public String code;

		@Schema(description = "卡券类型（null → 空串）", example = "cash")
		public String card_type;

		@Schema(description = "起用金额（分；**仅 cash 且原值非 null**）", example = "10000")
		public Integer least_cost;

		@Schema(description = "减免金额（分；**仅 cash 且原值非 null**）", example = "1000")
		public Integer reduce_cost;

		@Schema(description = "折扣（**仅 discount 且原值非 null**；Integer 百分比原值）", example = "15")
		public Integer discount;
	}
}