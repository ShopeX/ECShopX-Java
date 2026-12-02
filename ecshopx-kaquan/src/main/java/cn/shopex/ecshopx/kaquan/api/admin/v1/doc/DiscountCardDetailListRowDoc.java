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
 * 仅 OpenAPI 文档；卡券领取列表行（is_use 缺省/0 分支）。
 * 证据：{@code DiscountCardDetailListService.userDiscountToSnakeMap}（50 键）+
 * {@code buildUserDiscountListRow} 追加/覆盖 6 键（begin_date_str/end_date_str/use_all_items/status_msg/username/mobile），
 * 并覆盖 rel_shops_ids/rel_item_ids（CSV → 数组或 "all"）、use_condition（JSON 解析，失败回退原串）。共 56 固定键。
 * username/mobile 来自会员表（缺省「无」）；x-datapass-block 头/query 非空时脱敏
 * （{@code DataMasking.maskTruename}：保留末字前缀 *；{@code maskMobile}：前 3 位 + ****** + 第 10 位起；「无」不脱敏）。
 */
@Schema(name = "DiscountCardDetailListRow", description = "卡券领取列表行（kaquan_user_discount snake_case 50 键 + 展示层 6 键）")
public class DiscountCardDetailListRowDoc {

	@Schema(description = "用户卡券记录 ID", example = "1")
	public Long id;

	@Schema(description = "会员用户 ID（可为 null）", example = "10")
	public Long user_id;

	@Schema(description = "公司 ID", example = "38")
	public Long company_id;

	@Schema(description = "卡券模板 ID", example = "1")
	public Long card_id;

	@Schema(description = "券码", example = "C001")
	public String code;

	@Schema(description = "来源类型（实体默认 local）", example = "local")
	public String source_type;

	@Schema(description = "状态：1 未核销 / 2 已核销 / 3 已转赠 / 4、10 中间态 / 5、6 过期相关（status_msg 仅映射 1/2/3/5）", example = "1")
	public Integer status;

	@Schema(description = "卡券类型（cash/discount/money/gift/new_gift）", example = "cash")
	public String card_type;

	@Schema(description = "适用平台（mall/store）", example = "mall")
	public String use_platform;

	@Schema(description = "有效期开始（epoch 秒）", example = "1780848000")
	public Integer begin_date;

	@Schema(description = "有效期结束（epoch 秒）", example = "1783526400")
	public Integer end_date;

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

	@Schema(
			description = "适用门店（展示层覆盖：库内 CSV 非空且非 all → 字符串数组；否则 \"all\"）",
			example = "all")
	public Object rel_shops_ids;

	@Schema(
			description = "适用商品（展示层覆盖：库内 CSV 非空且非 all → 字符串数组；否则 \"all\"）",
			example = "all")
	public Object rel_item_ids;

	@Schema(description = "关联店铺（库内逗号包裹 CSV 原样返回）", example = ",1,2,")
	public String rel_distributor_ids;

	@Schema(description = "核销来源")
	public String consume_source;

	@Schema(description = "领取外部单号")
	public String get_outer_str;

	@Schema(description = "领取地点名")
	public String location_name;

	@Schema(description = "导购 open_id")
	public String staff_open_id;

	@Schema(description = "核销校验码（CRC32 十进制 10 位）", example = "0305419896")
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

	@Schema(
			description = "使用门槛（展示层覆盖：库内 JSON 串解析为对象/数组/标量；解析失败或空白回退原值）")
	public Object use_condition;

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

	@Schema(description = "关联分类 IDs（库内原样）")
	public String rel_category_ids;

	@Schema(description = "适用范围文案")
	public String apply_scope;

	@Schema(description = "核销时间（epoch 秒，实体默认 0）", example = "0")
	public Integer used_time;

	@Schema(description = "过期时间（epoch 秒，实体默认 0）", example = "0")
	public Integer expired_time;

	@Schema(description = "活动名（activity_name 过滤目标列）")
	public String activity_name;

	@Schema(description = "达摩 CRM 券码")
	public String dm_card_code;

	@Schema(description = "有效期开始（yyyy-MM-dd HH:mm:ss 系统时区格式化；begin_date null → null）", example = "2026-06-08 00:00:00")
	public String begin_date_str;

	@Schema(description = "有效期结束（yyyy-MM-dd HH:mm:ss 系统时区格式化；end_date null → null）", example = "2026-07-09 00:00:00")
	public String end_date_str;

	@Schema(description = "是否全场商品（rel_item_ids 为 all/空 → true，否则 false）", example = "true")
	public Boolean use_all_items;

	@Schema(description = "状态文案：1 未核销 / 2 已核销 / 3 已转赠 / 5 已过期 / 其他空串", example = "未核销")
	public String status_msg;

	@Schema(description = "会员姓名（members_info.username，缺省「无」；x-datapass-block 时保留末字前缀 *）", example = "张三")
	public String username;

	@Schema(description = "会员手机号（解密 mobile，回退 region_mobile，缺省「无」；x-datapass-block 时前 3 位+******+第 10 位起）", example = "13800000000")
	public String mobile;
}