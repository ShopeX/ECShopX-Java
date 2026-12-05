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
 * 仅 OpenAPI 文档；H5 卡券列表行基础键（DiscountCardWxappGetCardListService → DiscountCardKaquanListByItemIdQueryService）。
 * 证据：{@code DiscountCardsRowMapperService.snakeCaseMapFrom} 72 键（含 distributor_id，列表端后续由
 * {@code DiscountCardAppendDistributorIdForListService} 按 source_type 覆写为 Long）；
 * 查询服务覆写：tag_ids/brand_ids=库 CSV 原文串、time_limit=解码列表或 null、
 * begin_date/end_date 在 DATE_TYPE_FIX_TERM/DATE_TYPE_LONG 下按天数改写为 epoch（begin_time/end_time 仍为原始值）。
 * 金额/折扣为库存原值（分/百分比），can_share 等**不布尔化**（区别详情端）。
 * 列表行在此基础上追加 get_num/use_num/date_status/button_status/distributor_list/distributor_info 及登录态条件键，
 * 见 {@code KaquanFrontCardListRowDoc}（allOf 合并）。
 */
@Schema(name = "KaquanFrontCardListRowBase", description = "H5 卡券列表行基础 72 键（snake_case 库存原值；tag_ids/brand_ids 为 CSV 原文串）")
public class KaquanFrontCardListRowBaseDoc {

	@Schema(description = "卡券模板 ID", example = "1")
	public Long card_id;

	@Schema(description = "公司 ID（取 JWT）", example = "38")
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

	@Schema(description = "有效期类型：DATE_TYPE_FIX_TERM / DATE_TYPE_FIX_TIME_RANGE / DATE_TYPE_FIX_MONTH / DATE_TYPE_LONG / DATE_TYPE_SHORT", example = "DATE_TYPE_FIX_TIME_RANGE")
	public String date_type;

	@Schema(description = "有效期开始（Unix 秒；DATE_TYPE_FIX_TERM/DATE_TYPE_LONG 时改写为 now+原值天数*86400）", nullable = true, example = "1780848000")
	public Integer begin_date;

	@Schema(description = "有效期结束（Unix 秒；FIX_TERM/LONG 且原值≤0 时改写为 begin+fixed_term*86400，否则原值）", nullable = true, example = "1783526400")
	public Integer end_date;

	@Schema(description = "基础行=原始 begin_date 值（**不随 FIX_TERM 日期改写联动**，区别 begin_date）", example = "1780848000", nullable = true)
	public Integer begin_time;

	@Schema(description = "基础行=原始 end_date 值（**不随 FIX_TERM 日期改写联动**，区别 end_date）", example = "1780848000", nullable = true)
	public Integer end_time;

	@Schema(description = "有效期有效天数（领取后生效天数）", nullable = true)
	public Integer fixed_term;

	@Schema(description = "客服电话", nullable = true)
	public String service_phone;

	@Schema(description = "卡券顶部居中按钮文案", nullable = true)
	public String center_title;

	@Schema(description = "入口下方提示语", nullable = true)
	public String center_sub_title;

	@Schema(description = "顶部居中 URL", nullable = true)
	public String center_url;

	@Schema(description = "自定义外链入口名称", nullable = true)
	public String custom_url_name;

	@Schema(description = "自定义跳转 URL", nullable = true)
	public String custom_url;

	@Schema(description = "入口右侧提示语", nullable = true)
	public String custom_url_sub_title;

	@Schema(description = "营销场景入口名称", nullable = true)
	public String promotion_url_name;

	@Schema(description = "营销场景入口 URL", nullable = true)
	public String promotion_url;

	@Schema(description = "营销入口右侧提示语", nullable = true)
	public String promotion_url_sub_title;

	@Schema(description = "每人可领券数量限制", nullable = true)
	public Integer get_limit;

	@Schema(description = "每人可核销数量限制", nullable = true)
	public Integer use_limit;

	@Schema(description = "领取页面是否可分享（库值 \"1\"/\"true\"/1/true → true）", example = "false")
	public Boolean can_share;

	@Schema(description = "是否可转赠（同上布尔化）", example = "false")
	public Boolean can_give_friend;

	@Schema(name = "abstract", description = "封面摘要（库列 abstract 原样字符串）", nullable = true)
	public String abstract_;

	@Schema(description = "封面图片（库列 icon_url_list，字符串原样）", nullable = true)
	public String icon_url_list;

	@Schema(
			description =
					"图文列表：库中 JSON/PHP 序列化数组解码后原样透传（元素通常为 {image_url, text}），"
							+ "空或非法时为 null；元素键由创建方数据决定",
			nullable = true)
	public Object text_image_list;

	@Schema(description = "使用时段限制（PHP 序列化解码后的对象列表，元素含 type/begin_hour/begin_minute/end_hour/end_minute；原文空/解码空 → null）", example = "[{\"type\":\"MONDAY\",\"begin_hour\":\"9\",\"begin_minute\":\"0\",\"end_hour\":\"18\",\"end_minute\":\"0\"}]", nullable = true)
	public Object time_limit;

	@Schema(description = "兑换券兑换内容名称", nullable = true)
	public String gift;

	@Schema(description = "优惠券优惠详情", nullable = true)
	public String default_detail;

	@Schema(description = "折扣库存百分比原值（如 15 表示减 15%；**front 不换算折数**）", example = "0", nullable = true)
	public Integer discount;

	@Schema(description = "起用金额（**分，库存原值；front 不转元**）", example = "10000", nullable = true)
	public Integer least_cost;

	@Schema(description = "减免金额/兑换券起用金额（**分，库存原值；front 不转元**）", example = "1000", nullable = true)
	public Integer reduce_cost;

	@Schema(description = "团购券详情", nullable = true)
	public String deal_detail;

	@Schema(description = "指定可用商品类目（代金券专用）", nullable = true)
	public String accept_category;

	@Schema(description = "指定不可用商品类目（代金券专用）", nullable = true)
	public String reject_category;

	@Schema(description = "购买 xx 可用类型门槛（兑换用）", nullable = true)
	public String object_use_for;

	@Schema(description = "是否可与其他优惠共享：字符串 \"true\"/\"false\"（库值 \"1\"/1/true → \"true\"）", example = "false")
	public String can_use_with_other_discount;

	@Schema(description = "适用平台：mall 线上商城；store 门店", example = "mall")
	public String use_platform;

	@Schema(description = "卡券发行数量", example = "100")
	public Integer quantity;

	@Schema(
			description =
					"是否适用所有门店：字符串 \"true\"/\"false\"；注意库存字面 \"true\" 映射为 \"false\"，"
							+ "仅数值 1/\"1\"/布尔 true → \"true\"",
			example = "false")
	public String use_all_shops;

	@ArraySchema(arraySchema = @Schema(description = "适用门店 ID 列表（库逗号串拆分）"))
	public List<String> rel_shops_ids;

	@Schema(
			description = "核销场景：ONLINE / QUICK / SWEEP / SELF；库值为多场景逗号串时归一为 QUICK",
			example = "ONLINE")
	public String use_scenes;

	@Schema(description = "自助核销验证码", nullable = true)
	public Integer self_consume_code;

	@Schema(description = "是否前台直接领取（库值 \"1\"/1 → true）", example = "true")
	public Boolean receive;

	@Schema(description = "店铺归属（列表端由 source_type 推导覆写：distributor → source_id Long（非法 → null）；admin → 0；其他 → null；原库逗号串不透出）", example = "0", nullable = true)
	public Long distributor_id;

	@Schema(description = "创建时间（Unix 秒）")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）")
	public Integer updated;

	@Schema(description = "最高消费限额（**分，库存原值；front 不转元**）", example = "99999900", nullable = true)
	public Integer most_cost;

	@Schema(description = "适用范围：0 全场 / 1 指定商品 / 2 指定分类 / 3 指定标签 / 4 指定品牌 / 5 指定商品除外", example = "0")
	public Integer use_bound;

	@Schema(description = "标签 id 集合（**列表端为库 CSV 原文串**，如 ,1,2,；区别详情端拆分数组）", example = ",1,2,", nullable = true)
	public String tag_ids;

	@Schema(description = "品牌 id 集合（**列表端为库 CSV 原文串**；区别详情端拆分数组）", example = ",3,", nullable = true)
	public String brand_ids;

	@Schema(description = "适用范围原始串", nullable = true)
	public String apply_scope;

	@Schema(description = "第三方优惠券模板编码", nullable = true)
	public String card_code;

	@Schema(description = "第三方优惠券规则编码", nullable = true)
	public String card_rule_code;

	@Schema(description = "卡券状态：0 正常 / 2 关闭 / 10 初始化（new_gift 创建中）", example = "0")
	public Integer kq_status;

	@Schema(description = "发放开始时间（Unix 秒）", nullable = true)
	public Integer send_begin_time;

	@Schema(description = "发放结束时间（Unix 秒）", nullable = true)
	public Integer send_end_time;

	@Schema(description = "兑换商品后的锁定时间（小时）", example = "0")
	public Integer lock_time;

	@Schema(description = "添加者类型（如 distributor/admin）", nullable = true)
	public String source_type;

	@Schema(description = "添加者 ID（如店铺 ID）", example = "0")
	public Long source_id;

	@Schema(description = "达摩 CRM 卡券 ID", nullable = true)
	public String dm_card_id;

	@Schema(description = "达摩 CRM 适用渠道：offlineStore 线下门店；ThirdmicroMall 第三方商城", nullable = true)
	public String dm_use_channel;

	@ArraySchema(arraySchema = @Schema(description = "指定会员等级 ID 列表（CSV 归一；空串 → []）"))
	public List<String> grade_ids;

	@ArraySchema(arraySchema = @Schema(description = "指定付费会员等级 ID 列表（CSV 归一；空串 → []）"))
	public List<String> vip_grade_ids;

	@Schema(description = "券类型：mall 商城券；guide 导购专属券", example = "mall")
	public String coupon_type;

	@Schema(description = "导购发放数量", example = "0")
	public Integer guide_issue_quantity;
}
