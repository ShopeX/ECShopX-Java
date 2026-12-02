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
import java.util.List;

/**
 * 仅 OpenAPI 文档；添加优惠券成功信封（标准 ApiResult，DiscountCardController.createDiscountCard）。
 * data 固定 {status: 行Map}；行 Map 由 {@code DiscountCardsRowMapperService.snakeCaseMapFrom} 生成——
 * 创建事务提交前按自增 card_id 重查 {@code kaquan_discount_cards} 行（{@code DiscountStandardCardCreateService.createKaquan} /
 * {@code DiscountNewGiftCardCreateService.createKaquan} 末尾 selectById + toSnakeCaseMap），72 个固定键，逐键映射实体列。
 * begin_time/end_time 为 begin_date/end_date 的别名（同值）；tag_ids/brand_ids/grade_ids/vip_grade_ids 由逗号包裹 CSV 拆为字符串数组；
 * time_limit/text_image_list/icon_url_list 为库内 JSON 序列化字符串原样返回。
 * 副作用（事务）：插入 discount_cards 行（created/updated 写入）；rel_items 写入；new_gift 另写 rel_member_tags；
 * title/description 同步多语言表（缺省写空串）；afterCommit 派发 EVENT_COUPON_ADD（标准，event:283）或 EVENT_COUPON_ADD_NEW_GIFT（new_gift，event:284）；
 * 类级 @ShopLog 于非 GET 完成后写操作员日志。
 */
@Schema(name = "DiscountCardCreateSuccessEnvelope")
public class DiscountCardCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "创建结果")
	public DiscountCardCreateDataDoc data;

	@Schema(name = "DiscountCardCreateData")
	public static class DiscountCardCreateDataDoc {

		@Schema(description = "创建后的卡券完整行（snake_case，72 固定键）")
		public DiscountCardCreateRowDoc status;
	}

	@Schema(name = "DiscountCardCreateRow", description = "创建后重查的 kaquan_discount_cards 行（DiscountCardsRowMapperService.snakeCaseMapFrom）")
	public static class DiscountCardCreateRowDoc {

		@Schema(description = "卡券 ID（自增主键）", example = "434")
		public Long card_id;

		@Schema(description = "公司 ID（取 JWT company_id）", example = "38")
		public Long company_id;

		@Schema(description = "卡券类型：cash 代金券 / discount 折扣券 / money 现金券 / gift 兑换券 / new_gift 兑换券(新)", example = "cash")
		public String card_type;

		@Schema(description = "商户名称（创建路径不写该列，返回实体默认 null）")
		public String brand_name;

		@Schema(description = "卡券商户 logo（创建路径不写该列）")
		public String logo_url;

		@Schema(description = "卡券名", example = "满减券")
		public String title;

		@Schema(description = "券颜色值", example = "Color010")
		public String color;

		@Schema(description = "卡券使用提醒（创建路径不写该列）")
		public String notice;

		@Schema(description = "卡券使用说明", example = "满100减10，全场通用")
		public String description;

		@Schema(description = "有效期类型（DATE_TYPE_FIX_TERM / DATE_TYPE_FIX_TIME_RANGE / DATE_TYPE_FIX_MONTH / DATE_TYPE_LONG / DATE_TYPE_SHORT）", example = "DATE_TYPE_FIX_TIME_RANGE")
		public String date_type;

		@Schema(description = "有效期开始时间（epoch 秒）", example = "1780848000")
		public Integer begin_date;

		@Schema(description = "有效期结束时间（epoch 秒）", example = "1783526400")
		public Integer end_date;

		@Schema(description = "有效期开始时间（begin_date 别名，同值）", example = "1780848000")
		public Integer begin_time;

		@Schema(description = "有效期结束时间（end_date 别名，同值）", example = "1783526400")
		public Integer end_time;

		@Schema(description = "有效期有效天数", example = "0")
		public Integer fixed_term;

		@Schema(description = "客服电话", example = "4000000000")
		public String service_phone;

		@Schema(description = "卡券顶部居中按钮文案（创建路径不写该列）")
		public String center_title;

		@Schema(description = "入口下方提示语（创建路径不写该列）")
		public String center_sub_title;

		@Schema(description = "顶部居中 URL（创建路径不写该列）")
		public String center_url;

		@Schema(description = "自定义外链入口名", example = "更多优惠")
		public String custom_url_name;

		@Schema(description = "自定义跳转 URL", example = "https://example.com/promo")
		public String custom_url;

		@Schema(description = "自定义入口右侧提示语", example = "点击查看")
		public String custom_url_sub_title;

		@Schema(description = "营销场景入口名（创建路径不写该列）")
		public String promotion_url_name;

		@Schema(description = "营销场景入口 URL（创建路径不写该列）")
		public String promotion_url;

		@Schema(description = "营销入口右侧提示语（创建路径不写该列）")
		public String promotion_url_sub_title;

		@Schema(description = "每人限领数量", example = "1")
		public Integer get_limit;

		@Schema(description = "每人限核销数量", example = "1")
		public Integer use_limit;

		@Schema(description = "领取页是否可分享（创建路径不写该列，实体默认 false）", example = "false")
		public String can_share;

		@Schema(description = "是否可转赠（创建路径不写该列，实体默认 false）", example = "false")
		public String can_give_friend;

		@Schema(name = "abstract", description = "封面摘要（库内字符串原样返回）", example = "全场满减")
		public String abstract_;

		@Schema(description = "封面图片（库内 JSON 序列化字符串原样返回）", example = "[\"https://cdn.example.com/a.png\"]")
		public String icon_url_list;

		@Schema(description = "图文列表（库内 JSON 序列化字符串原样返回）")
		public String text_image_list;

		@Schema(description = "使用时段限制（库内 JSON 序列化字符串原样返回）", example = "[{\"type\":\"MONDAY\"}]")
		public String time_limit;

		@Schema(description = "兑换券兑换内容名称")
		public String gift;

		@Schema(description = "优惠券优惠详情", example = "满100减10")
		public String default_detail;

		@Schema(description = "折扣券打折额度（存库值 = 100 - 折扣×10，如 8.5 折 → 15）", example = "0")
		public Integer discount;

		@Schema(description = "起用金额（分）", example = "10000")
		public Integer least_cost;

		@Schema(description = "减免金额（分）", example = "1000")
		public Integer reduce_cost;

		@Schema(description = "团购券详情")
		public String deal_detail;

		@Schema(description = "指定可用商品类目-代金券专用")
		public String accept_category;

		@Schema(description = "指定不可用商品类目-代金券专用")
		public String reject_category;

		@Schema(description = "购买 xx 可用类型门槛-仅兑换")
		public String object_use_for;

		@Schema(description = "是否可与其他优惠共享（\"true\"/\"false\"）", example = "false")
		public String can_use_with_other_discount;

		@Schema(description = "适用平台（mall 商城 / store 门店）", example = "mall")
		public String use_platform;

		@Schema(description = "卡券数量", example = "100")
		public Integer quantity;

		@Schema(description = "是否适用所有店铺（\"1\" 全部 / \"false\" 指定）", example = "false")
		public String use_all_shops;

		@Schema(description = "适用门店（逗号包裹 CSV 字符串，如 \",1,2,\"；空为 \",\"）", example = ",")
		public String rel_shops_ids;

		@Schema(description = "核销场景（ONLINE / QUICK / SWEEP / SELF）", example = "ONLINE")
		public String use_scenes;

		@Schema(description = "自助核销验证码", example = "0")
		public Integer self_consume_code;

		@Schema(description = "是否前台直接领取（\"1\"/\"0\"）", example = "1")
		public String receive;

		@Schema(description = "适用店铺（逗号包裹 CSV 字符串，如 \",1,2,\"；空为 \",\"）", example = ",1,2,")
		public String distributor_id;

		@Schema(description = "创建时间（epoch 秒；本次创建写入）", example = "1780848000")
		public Integer created;

		@Schema(description = "更新时间（epoch 秒；本次创建写入）", example = "1780848000")
		public Integer updated;

		@Schema(description = "最高消费限额（分）", example = "99999900")
		public Integer most_cost;

		@Schema(description = "适用范围：0 全场 / 1 指定商品 / 2 指定分类 / 3 指定标签 / 4 指定品牌 / 5 指定商品除外", example = "0")
		public Integer use_bound;

		@Schema(description = "商品标签 ID 数组（库内 CSV 拆分）", example = "[]")
		public List<String> tag_ids;

		@Schema(description = "商品品牌 ID 数组（库内 CSV 拆分）", example = "[]")
		public List<String> brand_ids;

		@Schema(description = "适用范围文案（分类/标签/品牌名拼接；其余模式为空串）", example = "")
		public String apply_scope;

		@Schema(description = "优惠券模板 ID-第三方", example = "TPL001")
		public String card_code;

		@Schema(description = "优惠券规则 ID-第三方", example = "RULE001")
		public String card_rule_code;

		@Schema(description = "卡券状态：0 正常 / 2 关闭 / 10 初始化（new_gift 创建固定 10）", example = "0")
		public Integer kq_status;

		@Schema(description = "发放开始时间（epoch 秒）")
		public Integer send_begin_time;

		@Schema(description = "发放结束时间（epoch 秒）")
		public Integer send_end_time;

		@Schema(description = "兑换后锁定时间（小时）", example = "0")
		public Integer lock_time;

		@Schema(description = "添加者类型（标准分支取 JWT operator_type，缺省 admin）", example = "admin")
		public String source_type;

		@Schema(description = "添加者 ID（标准分支取 JWT distributor_id，缺省 0）", example = "0")
		public Long source_id;

		@Schema(description = "达摩 CRM 卡券 ID（创建路径不写该列）")
		public String dm_card_id;

		@Schema(description = "达摩 CRM 适用渠道（创建路径不写该列）")
		public String dm_use_channel;

		@Schema(description = "指定会员等级 ID 数组（库内 CSV 拆分）", example = "[]")
		public List<String> grade_ids;

		@Schema(description = "指定付费会员等级 ID 数组（库内 CSV 拆分）", example = "[]")
		public List<String> vip_grade_ids;

		@Schema(description = "券类型（mall 商城券 / guide 导购专属券）", example = "mall")
		public String coupon_type;

		@Schema(description = "导购发放数量", example = "0")
		public Integer guide_issue_quantity;
	}
}