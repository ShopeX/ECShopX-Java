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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取用户可用优惠券列表行（UserDiscountController.getUserCardList）。
 * 证据：{@code UserDiscountMapper.xml selectNewUserCardListPage}——SELECT DISTINCT kudc.*（kaquan_user_discount 50 列）
 * + kdc.description/card_template_source_type/card_template_source_id（3 联接键），共 53 SQL 键；
 * {@code AdminUserCardListFacadeService.buildList} 追加 valid/locked/coupon，begin_date/end_date>0 时格式化为 yyyy-MM-dd 字符串；
 * {@code UserDiscountCardValidCheckService.apply}（操作员购物车非空时）按匹配金额/least_cost/use_bound=5 排除/店铺归属置 valid=false，
 * 并把 rel_item_ids CSV 串转为数组。coupon 内 cash 含 least_cost/reduce_cost，discount 含 discount。
 */
@Schema(name = "UserDiscountUserCardListRow", description = "用户可用优惠券行（kudc.* 50 列 + 3 联接键 + valid/locked/coupon）")
public class UserDiscountUserCardListRowDoc {

	@Schema(description = "用户卡券记录 ID", example = "1")
	public Long id;

	@Schema(description = "会员用户 ID", example = "10")
	public Long user_id;

	@Schema(description = "公司 ID", example = "38")
	public Long company_id;

	@Schema(description = "卡券模板 ID", example = "1")
	public Long card_id;

	@Schema(description = "券码", example = "C001")
	public String code;

	@Schema(description = "来源类型（实体默认 local）", example = "local")
	public String source_type;

	@Schema(description = "状态（本端点过滤 IN(1,4)；4 → locked=true）", example = "1")
	public Integer status;

	@Schema(description = "卡券类型（本端点过滤 discount/cash）", example = "cash")
	public String card_type;

	@Schema(description = "适用平台（本端点过滤 mall）", example = "mall")
	public String use_platform;

	@Schema(description = "有效期开始（>0 时格式化为 yyyy-MM-dd 字符串，否则保持 epoch 秒整型）", example = "2026-06-08")
	public Object begin_date;

	@Schema(description = "有效期结束（>0 时格式化为 yyyy-MM-dd 字符串，否则保持 epoch 秒整型）", example = "2026-07-09")
	public Object end_date;

	@Schema(description = "领取时间（epoch 秒）", example = "1780848000")
	public Integer get_date;

	@Schema(description = "卡券名", example = "满减券")
	public String title;

	@Schema(description = "券颜色值", example = "Color010")
	public String color;

	@Schema(description = "折扣券打折额度（存库值 = 100 - 折扣×10）", example = "0")
	public Integer discount;

	@Schema(description = "起用金额（分）", example = "10000")
	public Integer least_cost;

	@Schema(description = "减免金额（分）", example = "1000")
	public Integer reduce_cost;

	@Schema(description = "适用门店（库 CSV 原样）", example = "all")
	public String rel_shops_ids;

	@Schema(description = "适用商品（库 CSV 原样；操作员购物车非空且非 all 时转为字符串数组）", example = "all")
	public Object rel_item_ids;

	@Schema(description = "关联店铺（库原样；all 或 \",id,\" CSV）", example = "all")
	public String rel_distributor_ids;

	@Schema(description = "核销来源")
	public String consume_source;

	@Schema(description = "领取外部单号")
	public String get_outer_str;

	@Schema(description = "领取地点名")
	public String location_name;

	@Schema(description = "导购 open_id")
	public String staff_open_id;

	@Schema(description = "核销校验码")
	public String verify_code;

	@Schema(description = "备注金额（字符串）")
	public String remark_amount;

	@Schema(description = "核销外部单号")
	public String consume_outer_str;

	@Schema(description = "交易号")
	public String trans_id;

	@Schema(description = "实付金额（字符串）")
	public String fee;

	@Schema(description = "原始金额（字符串）")
	public String original_fee;

	@Schema(description = "地点 ID（字符串）")
	public String location_id;

	@Schema(description = "核销场景（ONLINE/QUICK/SWEEP/SELF）", example = "ONLINE")
	public String use_scenes;

	@Schema(description = "最高消费限额（分）", example = "99999900")
	public Integer most_cost;

	@Schema(description = "使用门槛（库原样字符串）")
	public String use_condition;

	@Schema(description = "是否好友转赠", example = "false")
	public Boolean is_give_by_friend;

	@Schema(description = "转赠前旧券码")
	public String old_code;

	@Schema(description = "转赠好友 open_id")
	public String friend_open_id;

	@Schema(description = "是否退回", example = "false")
	public Boolean is_return_back;

	@Schema(description = "是否群聊领取", example = "false")
	public Boolean is_chat_room;

	@Schema(description = "业务员 ID")
	public Long salesperson_id;

	@Schema(description = "业务员编码")
	public String salesperson_code;

	@Schema(description = "是否限用", example = "0")
	public Integer use_limited;

	@Schema(description = "剩余可用次数", example = "1")
	public Integer remain_times;

	@Schema(description = "适用范围：0 全场 / 1 指定商品 / 2 指定分类 / 3 指定标签 / 4 指定品牌 / 5 指定商品除外", example = "0")
	public Integer use_bound;

	@Schema(description = "关联分类 IDs（库原样）")
	public String rel_category_ids;

	@Schema(description = "适用范围文案")
	public String apply_scope;

	@Schema(description = "核销时间（epoch 秒）", example = "0")
	public Integer used_time;

	@Schema(description = "过期时间（epoch 秒）", example = "0")
	public Integer expired_time;

	@Schema(description = "活动名")
	public String activity_name;

	@Schema(description = "达摩 CRM 券码")
	public String dm_card_code;

	@Schema(description = "卡券使用说明（联接 kaquan_discount_cards.description）", example = "满100减10，全场通用")
	public String description;

	@Schema(description = "模板添加者类型（联接 kaquan_discount_cards.source_type）", example = "admin")
	public String card_template_source_type;

	@Schema(description = "模板添加者 ID（联接 kaquan_discount_cards.source_id）", example = "0")
	public Long card_template_source_id;

	@Schema(description = "是否可用（金额门槛/购物车匹配/店铺归属校验失败 → false）", example = "true")
	public Boolean valid;

	@Schema(description = "是否锁定（status=4 → true）", example = "false")
	public Boolean locked;

	@Schema(description = "券摘要（cash 含 least_cost/reduce_cost；discount 含 discount）")
	public CouponDoc coupon;

	@Schema(name = "UserDiscountUserCardListCoupon", description = "券摘要")
	public static class CouponDoc {

		@Schema(description = "卡券模板 ID", example = "1")
		public Object card_id;

		@Schema(description = "卡券名", example = "满减券")
		public Object title;

		@Schema(description = "券码", example = "C001")
		public Object code;

		@Schema(description = "卡券类型（cash/discount）", example = "cash")
		public Object card_type;

		@Schema(description = "是否可用（随行 valid 同步置 false）", example = "true")
		public Boolean valid;

		@Schema(description = "起用金额（分；仅 cash）", example = "10000")
		public Object least_cost;

		@Schema(description = "减免金额（分；仅 cash）", example = "1000")
		public Object reduce_cost;

		@Schema(description = "折扣额度（仅 discount）", example = "0")
		public Object discount;
	}
}