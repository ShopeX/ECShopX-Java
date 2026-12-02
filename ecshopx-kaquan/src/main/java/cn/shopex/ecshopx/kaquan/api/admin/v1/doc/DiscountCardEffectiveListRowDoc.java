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
 * 仅 OpenAPI 文档；获取有效卡券列表行（DiscountCardController.getEffectiveDiscountCardList）。
 * 证据：{@code DiscountCardEffectiveListService.query}——基础行 {@code DiscountCardsRowMapperService.snakeCaseMapFrom}（72 键）
 * + text_image_list/time_limit 解码覆盖 + 展示层 takeEffect（仅 FIX_TERM/LONG）/operationType/storeValue/storePop；
 * FIX_TIME_RANGE/SHORT 的 begin_time/end_time 取 begin_date/end_date。title/description 多语言覆盖。
 * 与「获取卡券列表」（card.list）不同：无 get_num/use_num/date_status/source_name/edit_btn/begin_day_type，
 * 不重写 begin_date/end_date，data 无 pagers 包装。
 */
@Schema(name = "DiscountCardEffectiveListRow", description = "有效卡券列表行（snake_case 基础 72 键 + 展示层 4 键，takeEffect 条件存在）")
public class DiscountCardEffectiveListRowDoc {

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

	@Schema(description = "有效期开始（epoch 秒；原样不重写）", example = "1780848000")
	public Integer begin_date;

	@Schema(description = "有效期结束（epoch 秒；有效过滤：FIX_TERM/LONG 且 0，或 >now）", example = "1783526400")
	public Integer end_date;

	@Schema(description = "有效期开始别名（FIX_TIME_RANGE/SHORT 展示层取 begin_date；其余保持 snake map 原值）", example = "1780848000")
	public Object begin_time;

	@Schema(description = "有效期结束别名（FIX_TIME_RANGE/SHORT 展示层取 end_date；其余保持 snake map 原值）", example = "1783526400")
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

	@Schema(description = "封面图片（库原样字符串）", nullable = true)
	public String icon_url_list;

	@Schema(description = "图文列表（库 JSON/PHP 序列化解码后原样透传；空/非法 → null）", nullable = true)
	public Object text_image_list;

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

	@Schema(description = "卡券状态：0 正常 / 2 关闭 / 10 初始化", example = "0")
	public Integer kq_status;

	@Schema(description = "发放开始时间（epoch 秒）", nullable = true)
	public Integer send_begin_time;

	@Schema(description = "发放结束时间（epoch 秒）", nullable = true)
	public Integer send_end_time;

	@Schema(description = "兑换后锁定时间（小时）", example = "0")
	public Integer lock_time;

	@Schema(description = "添加者类型（distributor/admin/staff 等）", nullable = true)
	public String source_type;

	@Schema(description = "添加者 ID（本端点按 JWT distributor_id 精确过滤 source_id）", example = "0")
	public Long source_id;

	@Schema(description = "达摩 CRM 卡券 ID", nullable = true)
	public String dm_card_id;

	@Schema(description = "达摩 CRM 适用渠道", nullable = true)
	public String dm_use_channel;

	@Schema(description = "指定会员等级 ID 数组（库 CSV 拆分）", example = "[]")
	public java.util.List<String> grade_ids;

	@Schema(description = "指定付费会员等级 ID 数组（库 CSV 拆分）", example = "[]")
	public java.util.List<String> vip_grade_ids;

	@Schema(description = "券类型（mall 商城券 / guide 导购专属券）", example = "mall")
	public String coupon_type;

	@Schema(description = "导购发放数量", example = "0")
	public Integer guide_issue_quantity;

	@Schema(description = "生效文案（仅 FIX_TERM/LONG 时存在）：领取后{当|begin_date}天生效,{fixed_term}天有效（fixed_term null → 空段）", example = "领取后当天生效,30天有效")
	public String takeEffect;

	@Schema(description = "展示常量，固定 increase", example = "increase")
	public String operationType;

	@Schema(description = "展示常量，固定 1", example = "1")
	public Integer storeValue;

	@Schema(description = "展示常量，固定 false", example = "false")
	public Boolean storePop;
}