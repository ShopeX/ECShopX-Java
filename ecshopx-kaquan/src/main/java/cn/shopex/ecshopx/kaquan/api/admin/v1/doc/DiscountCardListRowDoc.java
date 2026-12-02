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
 * 仅 OpenAPI 文档；获取卡券列表行（DiscountCardController.getDiscountCardList）。
 * 证据：{@code DiscountCardAdminListService.query}——基础行 {@code DiscountCardsRowMapperService.snakeCaseMapFrom}（72 键）
 * + 追加 get_num/use_num（领取/核销聚合计数）、time_limit 解码（列表或 null）、date_status（0 未知/1 未开始/2 进行中/3 已结束）、
 * source_name（source_type=distributor 时店铺名，否则空串）、operationType/storeValue/storePop/edit_btn 展示常量；
 * date_type=DATE_TYPE_FIX_TERM/DATE_TYPE_LONG 时另追加 begin_day_type/takeEffect，且 begin_date 重写为当前时间、
 * end_date≤0 时重写为 now+fixed_term×86400；DATE_TYPE_LONG 的 begin_time/end_time 置 null，
 * DATE_TYPE_FIX_TIME_RANGE/DATE_TYPE_SHORT 的 begin_time/end_time 取（重写后）begin_date/end_date。
 * grade_ids/vip_grade_ids 空列表 → 空串；tag_ids/brand_ids 空列表 → null；title/description 多语言覆盖。
 */
@Schema(name = "DiscountCardListRow", description = "卡券列表行（snake_case 基础 72 键 + 列表展示层 10 键，部分条件存在）")
public class DiscountCardListRowDoc {

	@Schema(description = "卡券 ID", example = "1")
	public Long card_id;

	@Schema(description = "公司 ID", example = "38")
	public Long company_id;

	@Schema(description = "卡券类型：cash 代金券 / discount 折扣券 / money 现金券 / gift 兑换券 / new_gift 兑换券(新)", example = "cash")
	public String card_type;

	@Schema(description = "商户名称", nullable = true)
	public String brand_name;

	@Schema(description = "卡券商户 logo", nullable = true)
	public String logo_url;

	@Schema(description = "卡券名；存在 zh-CN 多语言分表值时被覆盖", example = "满减券")
	public String title;

	@Schema(description = "券颜色值", example = "Color010")
	public String color;

	@Schema(description = "卡券使用提醒", nullable = true)
	public String notice;

	@Schema(description = "卡券使用说明；存在 zh-CN 多语言分表值时被覆盖", example = "满100减10，全场通用")
	public String description;

	@Schema(description = "有效期类型（DATE_TYPE_FIX_TERM / DATE_TYPE_FIX_TIME_RANGE / DATE_TYPE_FIX_MONTH / DATE_TYPE_LONG / DATE_TYPE_SHORT）", example = "DATE_TYPE_FIX_TIME_RANGE")
	public String date_type;

	@Schema(description = "有效期开始（epoch 秒；FIX_TERM/LONG 展示层重写为当前时间）", example = "1780848000")
	public Integer begin_date;

	@Schema(description = "有效期结束（epoch 秒；FIX_TERM/LONG 且原值≤0 时重写为 now+fixed_term×86400）", example = "1783526400")
	public Integer end_date;

	@Schema(description = "有效期开始别名（FIX_TIME_RANGE/SHORT 取重写后 begin_date；LONG 置 null；FIX_TERM 保持原 begin_date 值）", example = "1780848000")
	public Object begin_time;

	@Schema(description = "有效期结束别名（FIX_TIME_RANGE/SHORT 取重写后 end_date；LONG 置 null；FIX_TERM 保持原 end_date 值）", example = "1783526400")
	public Object end_time;

	@Schema(description = "有效期有效天数", nullable = true)
	public Integer fixed_term;

	@Schema(description = "客服电话", nullable = true)
	public String service_phone;

	@Schema(description = "卡券顶部居中按钮文案", nullable = true)
	public String center_title;

	@Schema(description = "入口下方提示语", nullable = true)
	public String center_sub_title;

	@Schema(description = "顶部居中 URL", nullable = true)
	public String center_url;

	@Schema(description = "自定义外链入口名", nullable = true)
	public String custom_url_name;

	@Schema(description = "自定义跳转 URL", nullable = true)
	public String custom_url;

	@Schema(description = "自定义入口右侧提示语", nullable = true)
	public String custom_url_sub_title;

	@Schema(description = "营销场景入口名", nullable = true)
	public String promotion_url_name;

	@Schema(description = "营销场景入口 URL", nullable = true)
	public String promotion_url;

	@Schema(description = "营销入口右侧提示语", nullable = true)
	public String promotion_url_sub_title;

	@Schema(description = "每人限领数量", nullable = true)
	public Integer get_limit;

	@Schema(description = "每人限核销数量", nullable = true)
	public Integer use_limit;

	@Schema(description = "领取页是否可分享（库原样字符串）", example = "false")
	public String can_share;

	@Schema(description = "是否可转赠（库原样字符串）", example = "false")
	public String can_give_friend;

	@Schema(name = "abstract", description = "封面摘要（库原样字符串）", nullable = true)
	public String abstract_;

	@Schema(description = "封面图片（库内 JSON 序列化字符串原样返回）", nullable = true)
	public String icon_url_list;

	@Schema(description = "图文列表（库内 JSON 序列化字符串原样返回）", nullable = true)
	public String text_image_list;

	@Schema(description = "使用时段限制（库 JSON/PHP 序列化解码为对象数组；空/非法 → null）", nullable = true)
	public Object time_limit;

	@Schema(description = "兑换券兑换内容名称", nullable = true)
	public String gift;

	@Schema(description = "优惠券优惠详情", nullable = true)
	public String default_detail;

	@Schema(description = "折扣券打折额度（存库值 = 100 - 折扣×10）", example = "0")
	public Integer discount;

	@Schema(description = "起用金额（分）", example = "10000")
	public Integer least_cost;

	@Schema(description = "减免金额（分）", example = "1000")
	public Integer reduce_cost;

	@Schema(description = "团购券详情", nullable = true)
	public String deal_detail;

	@Schema(description = "指定可用商品类目-代金券专用", nullable = true)
	public String accept_category;

	@Schema(description = "指定不可用商品类目-代金券专用", nullable = true)
	public String reject_category;

	@Schema(description = "购买 xx 可用类型门槛-仅兑换", nullable = true)
	public String object_use_for;

	@Schema(description = "是否可与其他优惠共享（\"true\"/\"false\"）", example = "false")
	public String can_use_with_other_discount;

	@Schema(description = "适用平台（mall 商城 / store 门店）", example = "mall")
	public String use_platform;

	@Schema(description = "卡券数量", example = "100")
	public Integer quantity;

	@Schema(description = "是否适用所有店铺（库原样：\"1\"/\"false\"/\"true\"）", example = "false")
	public String use_all_shops;

	@Schema(description = "适用门店（逗号包裹 CSV 字符串原样）", example = ",")
	public String rel_shops_ids;

	@Schema(description = "核销场景（ONLINE / QUICK / SWEEP / SELF）", example = "ONLINE")
	public String use_scenes;

	@Schema(description = "自助核销验证码", example = "0")
	public Integer self_consume_code;

	@Schema(description = "是否前台直接领取（库原样 \"1\"/\"0\"/\"true\"）", example = "1")
	public String receive;

	@Schema(description = "适用店铺（逗号包裹 CSV 字符串原样）", example = ",1,2,")
	public String distributor_id;

	@Schema(description = "创建时间（epoch 秒；列表按此 DESC 排序）", example = "1780848000")
	public Integer created;

	@Schema(description = "更新时间（epoch 秒）", example = "1780848000")
	public Integer updated;

	@Schema(description = "最高消费限额（分）", example = "99999900")
	public Integer most_cost;

	@Schema(description = "适用范围：0 全场 / 1 指定商品 / 2 指定分类 / 3 指定标签 / 4 指定品牌 / 5 指定商品除外", example = "0")
	public Integer use_bound;

	@Schema(description = "商品标签 ID 数组（库 CSV 拆分；空列表 → null）", nullable = true)
	public Object tag_ids;

	@Schema(description = "商品品牌 ID 数组（库 CSV 拆分；空列表 → null）", nullable = true)
	public Object brand_ids;

	@Schema(description = "适用范围文案", nullable = true)
	public String apply_scope;

	@Schema(description = "优惠券模板 ID-第三方", nullable = true)
	public String card_code;

	@Schema(description = "优惠券规则 ID-第三方", nullable = true)
	public String card_rule_code;

	@Schema(description = "卡券状态：0 正常 / 2 关闭 / 10 初始化（status 过滤目标列）", example = "0")
	public Integer kq_status;

	@Schema(description = "发放开始时间（epoch 秒）", nullable = true)
	public Integer send_begin_time;

	@Schema(description = "发放结束时间（epoch 秒）", nullable = true)
	public Integer send_end_time;

	@Schema(description = "兑换后锁定时间（小时）", example = "0")
	public Integer lock_time;

	@Schema(description = "添加者类型（distributor/admin/staff 等）", nullable = true)
	public String source_type;

	@Schema(description = "添加者 ID（如店铺 ID）", example = "0")
	public Long source_id;

	@Schema(description = "达摩 CRM 卡券 ID", nullable = true)
	public String dm_card_id;

	@Schema(description = "达摩 CRM 适用渠道", nullable = true)
	public String dm_use_channel;

	@Schema(description = "指定会员等级 ID 数组（库 CSV 拆分；空列表 → 空串 \"\"）", example = "[]")
	public Object grade_ids;

	@Schema(description = "指定付费会员等级 ID 数组（库 CSV 拆分；空列表 → 空串 \"\"）", example = "[]")
	public Object vip_grade_ids;

	@Schema(description = "券类型（mall 商城券 / guide 导购专属券；is_guide 过滤目标列）", example = "mall")
	public String coupon_type;

	@Schema(description = "导购发放数量", example = "0")
	public Integer guide_issue_quantity;

	@Schema(description = "已领取数量（kaquan_user_discount 按 card_id 聚合计数）", example = "10")
	public Integer get_num;

	@Schema(description = "已核销数量（kaquan_user_discount status=2 聚合计数）", example = "3")
	public Integer use_num;

	@Schema(description = "日期状态：0 未知 / 1 未开始 / 2 进行中 / 3 已结束（按展示层 begin/end_date 推算）", example = "2")
	public Integer date_status;

	@Schema(description = "原有效期开始值（仅 date_type=DATE_TYPE_FIX_TERM/DATE_TYPE_LONG 时存在；null → 0）", example = "0")
	public Integer begin_day_type;

	@Schema(description = "生效文案（仅 FIX_TERM/LONG 时存在）：领取后{当|N}天生效,{fixed_term}天有效", example = "领取后当天生效,30天有效")
	public String takeEffect;

	@Schema(description = "添加者名称（source_type=distributor 时店铺名，否则空串）", example = "")
	public String source_name;

	@Schema(description = "展示常量，固定 increase", example = "increase")
	public String operationType;

	@Schema(description = "展示常量，固定 1", example = "1")
	public Integer storeValue;

	@Schema(description = "展示常量，固定 false", example = "false")
	public Boolean storePop;

	@Schema(description = "编辑按钮：source_id 与请求 distributor_id 解析值相等 → Y；不等且 source_type=staff 且请求店铺为 0 → Y；否则 N", example = "Y")
	public String edit_btn;
}