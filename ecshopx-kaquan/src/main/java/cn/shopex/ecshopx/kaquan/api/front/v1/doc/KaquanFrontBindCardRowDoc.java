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
 * 仅 OpenAPI 文档；H5 等级绑定券列表行（front UserDiscountController.getCardListByBindType → buildBindCardList）。
 * 证据：{@code UserDiscountBindCardListQueryService.buildBindCardList}——基础行 snake_case 72 键 + 5 追加键
 * （get_num/use_num/date_status/takeEffect/give_num；title/description zh-CN 多语言覆盖）。
 * 绑定列表专属转换：begin_date/end_date 先 FIX_TERM/LONG epoch 改写再格式化 **yyyy-MM-dd HH:mm:ss 字符串**；
 * begin_time/end_time=epoch **字符串**；grade_ids/vip_grade_ids 空列表 → ""（双形态）；
 * kq_status/receive/card_type/date_type String.valueOf 字符串化（null → ""）；
 * **send_end_time 被 send_begin_time 覆写（源码行为，两键同值）**；get_limit null → 0；
 * distributor_id 库逗号串原值（不按 source_type 覆写）；tag_ids/brand_ids CSV 拆分数组。
 * 行键输出按 DISCOUNT_CARD_FIELD_ORDER 优先排序（give_num/takeEffect/card_id/title…）。
 * 派生自同源 KaquanFrontCardListRowBaseDoc（键集同为 mapper 72 键，语义按本端点改写）。
 */
@Schema(name = "KaquanFrontBindCardRowBase", description = "H5 等级绑定券行基础 72 键（日期格式化字符串/标量字符串化等绑定列表专属语义）")
public class KaquanFrontBindCardRowDoc {

	@Schema(description = "卡券模板 ID", example = "1")
	public Long card_id;

	@Schema(description = "公司 ID（取 JWT）", example = "38")
	public Long company_id;

	@Schema(description = "卡券类型（**字符串化**；cash/discount/new_gift/money；null → 空串）", example = "cash")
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

	@Schema(description = "有效期类型（**字符串化**；null → 空串）", example = "DATE_TYPE_FIX_TIME_RANGE")
	public String date_type;

	@Schema(description = "有效期开始（**yyyy-MM-dd HH:mm:ss 字符串**；FIX_TERM/LONG 先按天数改写 epoch 再格式化）", example = "2026-06-08 00:00:00")
	public String begin_date;

	@Schema(description = "有效期结束（**yyyy-MM-dd HH:mm:ss 字符串**；FIX_TERM/LONG 且原值≤0 → begin+fixed_term 天）", example = "2026-07-08 00:00:00")
	public String end_date;

	@Schema(description = "有效期开始 epoch（**字符串**，String.valueOf；null/非法 → 0）", example = "1780848000")
	public String begin_time;

	@Schema(description = "有效期结束 epoch（**字符串**）", example = "1783526400")
	public String end_time;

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

	@Schema(description = "每人限领（null → 0）", example = "1")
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

	@Schema(description = "是否可领取（**字符串化**；null → 空串）", example = "1")
	public String receive;

	@Schema(description = "店铺归属（**库逗号串原值透传**，形如首尾逗号包裹的 id 串；本端点不按 source_type 覆写）", example = ",9,", nullable = true)
	public String distributor_id;

	@Schema(description = "创建时间（Unix 秒）")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）")
	public Integer updated;

	@Schema(description = "最高消费限额（**分，库存原值；front 不转元**）", example = "99999900", nullable = true)
	public Integer most_cost;

	@Schema(description = "适用范围：0 全场 / 1 指定商品 / 2 指定分类 / 3 指定标签 / 4 指定品牌 / 5 指定商品除外", example = "0")
	public Integer use_bound;

	@ArraySchema(arraySchema = @Schema(description = "标签 ID 列表（CSV 拆分）"))
	public List<String> tag_ids;

	@ArraySchema(arraySchema = @Schema(description = "品牌 ID 列表（CSV 拆分）"))
	public List<String> brand_ids;

	@Schema(description = "适用范围原始串", nullable = true)
	public String apply_scope;

	@Schema(description = "第三方优惠券模板编码", nullable = true)
	public String card_code;

	@Schema(description = "第三方优惠券规则编码", nullable = true)
	public String card_rule_code;

	@Schema(description = "新兑换券状态（**String.valueOf 字符串化**；null → 空串）", example = "0")
	public String kq_status;

	@Schema(description = "发放开始时间（epoch 秒；null → 0）", example = "1780848000")
	public Integer send_begin_time;

	@Schema(description = "发放结束时间（**源码以 send_begin_time 覆写本键**，两键同值；null → 0）", example = "1780848000")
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

	@Schema(description = "指定会员等级（CSV 归一列表；**空列表改写为空串**，故双形态 List/String）", example = "")
	public Object grade_ids;

	@Schema(description = "指定付费会员等级（CSV 归一列表；**空列表改写为空串**，双形态 List/String）", example = "")
	public Object vip_grade_ids;

	@Schema(description = "券类型：mall 商城券；guide 导购专属券", example = "mall")
	public String coupon_type;

	@Schema(description = "导购发放数量", example = "0")
	public Integer guide_issue_quantity;
	@Schema(description = "已领取总数（kaquan_user_discount 计数；无则 0）", example = "3")
	public Integer get_num;

	@Schema(description = "已核销总数（status=2 计数；无则 0）", example = "1")
	public Integer use_num;

	@Schema(description = "日期状态：0 未知 / 1 未开始 / 2 进行中 / 3 已结束（按改写后 epoch 判定）", example = "2")
	public Integer date_status;

	@Schema(description = "生效说明（恒在；FIX_TERM/LONG → 领取后{N|当}天生效,{fixed_term}天有效；其余空串）", example = "领取后当天生效,30天有效")
	public String takeEffect;

	@Schema(description = "券包内赠送数量（card_package_items.give_num 按券聚合）", example = "1")
	public Integer give_num;

}
