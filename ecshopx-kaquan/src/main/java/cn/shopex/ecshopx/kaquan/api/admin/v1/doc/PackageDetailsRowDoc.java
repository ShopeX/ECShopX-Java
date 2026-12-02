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
 * 仅 OpenAPI 文档；获取卡券包详情 discount_cards 行（PackageController.getDetails）。
 * 证据：{@code CardPackageDetailQueryService.getDetails}——基础行 snakeCaseMapFrom 72 键
 * + get_num（领取计数）/takeEffect/give_num（包内发送数）/begin_day_type（仅 FIX_TERM/LONG）；
 * FIX_TERM/LONG 先重写 begin_date=now、end_date≤0 → now+fixed_term×86400，再统一格式化：
 * begin_date/end_date → yyyy-MM-dd HH:mm:ss 字符串，begin_time/end_time → epoch 字符串；
 * grade_ids/vip_grade_ids 空列表 → 空串；kq_status/receive/card_type/date_type 字符串化（null → 空串）；
 * get_limit null → 0；**send_end_time 回显 send_begin_time 值（源码如此）**；title/description 多语言覆盖。
 */
@Schema(name = "PackageDetailsRow", description = "券包内卡券行（snake_case 基础 72 键 + 详情展示层 4 键，部分条件存在）")
public class PackageDetailsRowDoc {

	@Schema(description = "卡券 ID", example = "1")
	public Long card_id;

	@Schema(description = "公司 ID", example = "38")
	public Long company_id;

	@Schema(description = "卡券类型（字符串化，null → 空串）", example = "cash")
	public String card_type;

	@Schema(description = "商户名称", nullable = true)
	public String brand_name;

	@Schema(description = "卡券商户 logo", nullable = true)
	public String logo_url;

	@Schema(description = "卡券名；多语言覆盖", example = "满减券")
	public String title;

	@Schema(description = "券颜色值", example = "Color010")
	public String color;

	@Schema(description = "卡券使用提醒", nullable = true)
	public String notice;

	@Schema(description = "卡券使用说明；多语言覆盖", example = "满100减10，全场通用")
	public String description;

	@Schema(description = "有效期类型（字符串化，null → 空串）", example = "DATE_TYPE_FIX_TIME_RANGE")
	public String date_type;

	@Schema(description = "有效期开始（yyyy-MM-dd HH:mm:ss 字符串；FIX_TERM/LONG 先重写为当前时间再格式化）", example = "2026-06-08 00:00:00")
	public String begin_date;

	@Schema(description = "有效期结束（yyyy-MM-dd HH:mm:ss 字符串；FIX_TERM/LONG 且原值≤0 → now+fixed_term×86400）", example = "2026-07-09 00:00:00")
	public String end_date;

	@Schema(description = "有效期开始（epoch 秒字符串）", example = "1780848000")
	public String begin_time;

	@Schema(description = "有效期结束（epoch 秒字符串）", example = "1783526400")
	public String end_time;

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

	@Schema(description = "每人限领数量（null → 0）", example = "1")
	public Integer get_limit;

	@Schema(description = "每人限核销数量", nullable = true)
	public Integer use_limit;

	@Schema(description = "领取页是否可分享（库原样字符串）", example = "false")
	public String can_share;

	@Schema(description = "是否可转赠（库原样字符串）", example = "false")
	public String can_give_friend;

	@Schema(name = "abstract", description = "封面摘要（库原样字符串）", nullable = true)
	public String abstract_;

	@Schema(description = "封面图片（库原样字符串）", nullable = true)
	public String icon_url_list;

	@Schema(description = "图文列表（库原样字符串）", nullable = true)
	public String text_image_list;

	@Schema(description = "使用时段限制（库原样字符串）", nullable = true)
	public String time_limit;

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

	@Schema(description = "适用平台（mall/store）", example = "mall")
	public String use_platform;

	@Schema(description = "卡券数量", example = "100")
	public Integer quantity;

	@Schema(description = "是否适用所有店铺（库原样）", example = "false")
	public String use_all_shops;

	@Schema(description = "适用门店（逗号包裹 CSV 原样）", example = ",")
	public String rel_shops_ids;

	@Schema(description = "核销场景（ONLINE/QUICK/SWEEP/SELF）", example = "ONLINE")
	public String use_scenes;

	@Schema(description = "自助核销验证码", example = "0")
	public Integer self_consume_code;

	@Schema(description = "是否前台直接领取（字符串化，null → 空串）", example = "1")
	public String receive;

	@Schema(description = "适用店铺（逗号包裹 CSV 原样）", example = ",1,2,")
	public String distributor_id;

	@Schema(description = "创建时间（epoch 秒）", example = "1780848000")
	public Integer created;

	@Schema(description = "更新时间（epoch 秒）", example = "1780848000")
	public Integer updated;

	@Schema(description = "最高消费限额（分）", example = "99999900")
	public Integer most_cost;

	@Schema(description = "适用范围：0 全场 / 1 指定商品 / 2 指定分类 / 3 指定标签 / 4 指定品牌 / 5 指定商品除外", example = "0")
	public Integer use_bound;

	@Schema(description = "商品标签 ID 数组（库 CSV 拆分）", example = "[]")
	public java.util.List<String> tag_ids;

	@Schema(description = "商品品牌 ID 数组（库 CSV 拆分）", example = "[]")
	public java.util.List<String> brand_ids;

	@Schema(description = "适用范围文案", nullable = true)
	public String apply_scope;

	@Schema(description = "优惠券模板 ID-第三方", nullable = true)
	public String card_code;

	@Schema(description = "优惠券规则 ID-第三方", nullable = true)
	public String card_rule_code;

	@Schema(description = "卡券状态（字符串化，null → 空串）", example = "0")
	public String kq_status;

	@Schema(description = "发放开始时间（epoch 秒，null → 0）", example = "0")
	public Integer send_begin_time;

	@Schema(description = "发放结束时间（**源码回显 send_begin_time 值**）", example = "0")
	public Integer send_end_time;

	@Schema(description = "兑换后锁定时间（小时）", example = "0")
	public Integer lock_time;

	@Schema(description = "添加者类型", nullable = true)
	public String source_type;

	@Schema(description = "添加者 ID", example = "0")
	public Long source_id;

	@Schema(description = "达摩 CRM 卡券 ID", nullable = true)
	public String dm_card_id;

	@Schema(description = "达摩 CRM 适用渠道", nullable = true)
	public String dm_use_channel;

	@Schema(description = "指定会员等级 ID 数组（库 CSV 拆分；空列表 → 空串 \"\"）", example = "[]")
	public Object grade_ids;

	@Schema(description = "指定付费会员等级 ID 数组（库 CSV 拆分；空列表 → 空串 \"\"）", example = "[]")
	public Object vip_grade_ids;

	@Schema(description = "券类型（mall/guide）", example = "mall")
	public String coupon_type;

	@Schema(description = "导购发放数量", example = "0")
	public Integer guide_issue_quantity;

	@Schema(description = "已领取数量（kaquan_user_discount 按 card_id 聚合计数）", example = "10")
	public Integer get_num;

	@Schema(description = "包内发送数量（card_package_items.give_num）", example = "1")
	public Integer give_num;

	@Schema(description = "生效文案（FIX_TERM/LONG → 领取后{当|N}天生效,{fixed_term}天有效；其他 → 空串）", example = "")
	public String takeEffect;

	@Schema(description = "原有效期开始值（仅 FIX_TERM/LONG 时存在；null → 0）", example = "0")
	public Integer begin_day_type;
}