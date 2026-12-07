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

package cn.shopex.ecshopx.promotions.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；砍价详情成功信封（标准 ApiResult，promotions front
 * UserBargainsController.getUserBargain → UserBargainGetUserBargainService.getUserBargain）。
 *
 * <p>证据：{@code data} 键数**随分支变化**：
 * <ul>
 *   <li>**未参与**（promotions_user_bargains 无 (company_id,bargain_id,user_id) 行）：
 *       **只有 2 键** {@code bargain_info} + {@code user_bargain_info=[]}，**提前返回**，
 *       无 user_info / bargain_log / bargain_order。</li>
 *   <li>**已参与**：bargain_info + user_bargain_info(14 键对象) + user_info + bargain_log；
 *       {@code bargain_order} 为**条件键**（见下）。</li>
 * </ul>
 *
 * <p>{@code bargain_order} 有**三种形态**：
 * <ol>
 *   <li>is_ordered=true 但 normal_orders 查无 → **布尔 false**；</li>
 *   <li>is_ordered=true 且命中 normal_orders → **2 键快照** {order_id, order_status}；</li>
 *   <li>入参 {@code has_order=true} 且 bargain_orders 有记录 → **38 键完整订单**，
 *       **覆盖**上面的快照或 false（该分支在方法末尾执行）。</li>
 * </ol>
 *
 * <p>{@code bargain_info} = {@code toBargainListRow} 23 键 + {@code left_micro_second}
 * = **24 键**；{@code item_intro} 在能按 (item_id,company_id) 查到 items.intro 时被覆盖；
 * title/ad_pic 按请求语言覆盖。**本端点不过滤活动时间，is_expired 可为 true**。
 *
 * <p>**与「参与砍价」POST 的关键差异**：本端点 {@code user_bargain_info} 的 id/金额/时间戳
 * **保持原生数值类型**（POST 的 {@code toUserBargainRow} 会全部转字符串）。
 *
 * <p>副作用：无（只读 SELECT）。
 */
@Schema(
		name = "PromotionsFrontUserBargainDetailSuccessEnvelope",
		description = "砍价详情成功信封（未参与仅 2 键；已参与 4–5 键，bargain_order 三形态）")
public class PromotionsFrontUserBargainDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "砍价详情")
	public PromotionsFrontUserBargainDetailDataDoc data;

	@Schema(
			name = "PromotionsFrontUserBargainDetailData",
			description = "砍价详情（未参与时只有 bargain_info 与 user_bargain_info=[]）")
	public static class PromotionsFrontUserBargainDetailDataDoc {

		@Schema(description = "活动信息（恒存在，24 键）")
		public PromotionsFrontUserBargainInfoDoc bargain_info;

		@Schema(
				description = "当前用户的参与记录（**未参与时为空数组 []**，否则为 14 键对象）",
				oneOf = {PromotionsFrontUserBargainRowDoc.class, List.class})
		public Object user_bargain_info;

		@Schema(
				description =
						"**条件键（仅已参与）**：发起人微信用户信息（12 键）；"
								+ "无 wechat 关联或用户行 → **空数组 []**",
				oneOf = {PromotionsFrontUserBargainWechatUserDoc.class, List.class})
		public Object user_info;

		@Schema(description = "**条件键（仅已参与）**：助力记录聚合（total_count 恒在；list 仅 total_count>0 时出现）")
		public PromotionsFrontUserBargainLogPageDoc bargain_log;

		@Schema(
				description =
						"**条件键，三形态**：is_ordered=true 但 normal_orders 查无 → **布尔 false**；"
								+ "命中 normal_orders → **2 键快照 {order_id,order_status}**；"
								+ "入参 has_order=true 且 bargain_orders 有记录 → **38 键完整订单（覆盖前两者）**",
				oneOf = {
					Boolean.class,
					PromotionsFrontUserBargainOrderSnapshotDoc.class,
					PromotionsFrontUserBargainOrderDoc.class
				})
		public Object bargain_order;
	}

	/** bargain_info：{@code BargainPromotionCreateService.toBargainListRow} 23 键 + left_micro_second。 */
	@Schema(name = "PromotionsFrontUserBargainInfo", description = "砍价活动信息（24 键）")
	public static class PromotionsFrontUserBargainInfoDoc {

		@Schema(description = "砍价活动 ID", example = "12")
		public Long bargain_id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "活动名称（**按请求语言多语言覆盖**，命中才覆盖）", example = "双十一砍价")
		public String title;

		@Schema(description = "广告图（**按请求语言多语言覆盖**）", example = "https://cdn.example.com/ad.jpg")
		public String ad_pic;

		@Schema(description = "商品名称", example = "示例商品")
		public String item_name;

		@Schema(description = "商品图片（**DB 字符串列原样**，非数组）", example = "https://cdn.example.com/item.jpg")
		public String item_pics;

		@Schema(
				description =
						"商品详情：活动行为空时，若 item_id 可解析为正 long 且 items 表命中则**用 items.intro 覆盖**"
								+ "（查不到则保留活动行原值）",
				example = "商品介绍")
		public String item_intro;

		@Schema(description = "市场价（**分**）", example = "19900")
		public Integer mkt_price;

		@Schema(description = "购买价（**分**）", example = "9900")
		public Integer price;

		@Schema(description = "购买限制数量", example = "1")
		public Integer limit_num;

		@Schema(description = "已购买数量（缺省 0）", example = "0")
		public Integer order_num;

		@Schema(description = "砍价规则文案（DB cutdown_rules 列，可 null）", example = "邀请好友助力砍价")
		public String bargain_rules;

		@Schema(
				description = "砍价金额区间（DB cutdown_range JSON：数组→数组，非空对象→对象，空/null → **[]**）",
				example = "[]")
		public Object bargain_range;

		@Schema(description = "助力人数区间（DB people_range JSON Map；空 → null）")
		public PromotionsFrontBargainListSuccessEnvelopeDoc.PromotionsFrontBargainPeopleRangeDoc people_range;

		@Schema(description = "底价（**分**，缺省 0）", example = "100")
		public Integer min_price;

		@Schema(description = "开始时间（Unix 秒）", example = "1765296000")
		public Long begin_time;

		@Schema(description = "结束时间（Unix 秒）", example = "1765555200")
		public Long end_time;

		@Schema(description = "分享文案", example = "快来帮我砍价")
		public String share_msg;

		@Schema(description = "翻牌图片 URL 数组（DB help_pics JSON；空 → []）")
		@ArraySchema(
				arraySchema = @Schema(description = "翻牌图片 URL 数组（DB help_pics JSON；空 → []）"),
				schema = @Schema(type = "string", implementation = String.class, example = "https://cdn.example.com/flop1.jpg"))
		public List<String> help_pics;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒；可 null）", example = "1765123200")
		public Integer updated;

		@Schema(description = "是否过期（end_time < now；end_time 为 null → false）。**本端点不过滤时间，可为 true**", example = "false")
		public Boolean is_expired;

		@Schema(description = "商品 ID（**字符串列原样**）", example = "1001")
		public String item_id;

		@Schema(
				description = "距结束**毫秒**（(end_time - now) * 1000；**已过期为负数**；end_time 为 null 时按 0 计算）",
				example = "3600000")
		public Long left_micro_second;
	}

	/** user_bargain_info：{@code userBargainRowToMap} 14 键，**原生类型**（不转字符串）。 */
	@Schema(
			name = "PromotionsFrontUserBargainRow",
			description = "用户砍价参与记录（14 键，数值/布尔保持原生类型；未参与时该字段为 []）")
	public static class PromotionsFrontUserBargainRowDoc {

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "公众号 appid", example = "wx0987654321fedcba")
		public String authorizer_appid;

		@Schema(description = "小程序 appid", example = "wx1234567890abcdef")
		public String wxa_appid;

		@Schema(description = "砍价活动 ID", example = "12")
		public Long bargain_id;

		@Schema(description = "发起人用户 ID", example = "102")
		public Long user_id;

		@Schema(description = "商品名称", example = "示例商品")
		public String item_name;

		@Schema(description = "市场价（**分**）", example = "19900")
		public Integer mkt_price;

		@Schema(description = "购买价（**分**）", example = "9900")
		public Integer price;

		@Schema(description = "可砍次数（生成时的槽位总数）", example = "5")
		public Integer cutprice_num;

		@Schema(
				description =
						"砍价槽位（DB cutprice_range JSON：数组→数组，对象→对象，空/null → null）。"
								+ "**写入端为 [{cut,used}] 数组**：cut 为该刀金额（分），used 0 未用 / 1 已用。"
								+ "**非法 JSON 或非数组/对象 → 嵌入 422「数据解析失败」**",
				example = "[{\"cut\":1960,\"used\":1},{\"cut\":1960,\"used\":0}]")
		public Object cutprice_range;

		@Schema(description = "已砍总金额（**分**）", example = "1960")
		public Integer cutdown_amount;

		@Schema(description = "是否已下单", example = "false")
		public Boolean is_ordered;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1765123200")
		public Integer updated;
	}

	/** user_info：{@code MemberAccountService.getWechatUserInfo} → wechatUserToMap 11 键 + user_id。 */
	@Schema(
			name = "PromotionsFrontUserBargainWechatUser",
			description = "发起人微信用户信息（12 键；无关联或无用户行时该字段为 []）")
	public static class PromotionsFrontUserBargainWechatUserDoc {

		@Schema(description = "公司 ID（取自 wechat 关联行）", example = "38")
		public Long company_id;

		@Schema(description = "公众号 appid", example = "wx0987654321fedcba")
		public String authorizer_appid;

		@Schema(description = "微信 openid", example = "oABC1234567890")
		public String open_id;

		@Schema(description = "微信 unionid", example = "uABC1234567890")
		public String unionid;

		@Schema(description = "微信昵称", example = "微信昵称")
		public String nickname;

		@Schema(description = "微信头像", example = "https://cdn.example.com/h.jpg")
		public String headimgurl;

		@Schema(description = "邀请人 ID（缺省 0）", example = "0")
		public Integer inviter_id;

		@Schema(description = "来源（缺省 default）", example = "default")
		public String source_from;

		@Schema(description = "是否待迁移（缺省 false）", example = "false")
		public Boolean need_transfer;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Long created;

		@Schema(description = "更新时间（Unix 秒）", example = "1765123200")
		public Long updated;

		@Schema(
				description = "会员用户 ID（按 unionid 反查 wechat 关联；**查无关联时为空串 \"\"**）",
				example = "102")
		public Object user_id;
	}

	/** bargain_log：total_count 恒在，list 仅 total_count>0 时写入。 */
	@Schema(
			name = "PromotionsFrontUserBargainLogPage",
			description = "助力记录聚合（total_count 恒在；**list 为条件键，仅 total_count>0 时出现**）")
	public static class PromotionsFrontUserBargainLogPageDoc {

		@Schema(description = "助力记录总数（按 bargain_id + user_id，**不带 company_id 条件**）", example = "2")
		public Integer total_count;

		@Schema(description = "**条件键（仅 total_count>0）**：助力记录（created DESC，**不分页，全量返回**）")
		@ArraySchema(
				arraySchema = @Schema(description = "助力记录（created DESC，不分页）"),
				schema = @Schema(implementation = PromotionsFrontBargainLogSuccessEnvelopeDoc.PromotionsFrontBargainLogRowDoc.class))
		public List<PromotionsFrontBargainLogSuccessEnvelopeDoc.PromotionsFrontBargainLogRowDoc> list;
	}

	/** bargain_order 形态②：normal_orders 快照，2 键。 */
	@Schema(name = "PromotionsFrontUserBargainOrderSnapshot", description = "普通订单快照（2 键）")
	public static class PromotionsFrontUserBargainOrderSnapshotDoc {

		@Schema(description = "订单 ID", example = "7001")
		public Long order_id;

		@Schema(description = "订单状态", example = "NOT_PAY")
		public String order_status;
	}

	/** bargain_order 形态③：{@code bargainOrderEntityToSnakeMap} 38 键。 */
	@Schema(name = "PromotionsFrontUserBargainOrder", description = "砍价订单完整行（38 键，has_order=true 时覆盖快照）")
	public static class PromotionsFrontUserBargainOrderDoc {

		@Schema(description = "订单 ID", example = "7001")
		public Long order_id;

		@Schema(description = "订单标题", example = "示例商品")
		public String title;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "下单用户 ID", example = "102")
		public Long user_id;

		@Schema(description = "砍价活动 ID", example = "12")
		public Long bargain_id;

		@Schema(description = "商品名称", example = "示例商品")
		public String item_name;

		@Schema(description = "商品单价（**字符串列原样**）", example = "9900")
		public String item_price;

		@Schema(description = "商品图片（**字符串列原样**）", example = "https://cdn.example.com/item.jpg")
		public String item_pics;

		@Schema(description = "购买数量", example = "1")
		public Long item_num;

		@Schema(description = "运费模板 ID", example = "1")
		public Integer templates_id;

		@Schema(description = "下单手机号", example = "13800000000")
		public String mobile;

		@Schema(description = "商品总额（**字符串列原样**）", example = "9900")
		public String item_fee;

		@Schema(description = "订单总额（分）", example = "9900")
		public Long total_fee;

		@Schema(description = "运费（分，缺省 0）", example = "0")
		public Integer freight_fee;

		@Schema(description = "订单状态", example = "NOT_PAY")
		public String order_status;

		@Schema(description = "订单类型（缺省 bargain）", example = "bargain")
		public String order_type;

		@Schema(description = "订单来源", example = "wxapp")
		public String order_source;

		@Schema(description = "收货人", example = "张三")
		public String receiver_name;

		@Schema(description = "收货手机号", example = "13800000000")
		public String receiver_mobile;

		@Schema(description = "收货邮编", example = "200000")
		public String receiver_zip;

		@Schema(description = "收货省", example = "上海市")
		public String receiver_state;

		@Schema(description = "收货市", example = "上海市")
		public String receiver_city;

		@Schema(description = "收货区", example = "黄浦区")
		public String receiver_district;

		@Schema(description = "收货详细地址", example = "示例路 1 号")
		public String receiver_address;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer create_time;

		@Schema(description = "更新时间（Unix 秒）", example = "1765123200")
		public Integer update_time;

		@Schema(description = "自动取消时间（**字符串列原样**）", example = "1765209600")
		public String auto_cancel_time;

		@Schema(description = "来源 ID", example = "0")
		public Long source_id;

		@Schema(description = "监控 ID", example = "0")
		public Long monitor_id;

		@Schema(description = "订单备注", example = "")
		public String remark;

		@Schema(description = "会员优惠（分，缺省 0）", example = "0")
		public Integer member_discount;

		@Schema(description = "优惠券优惠（分，缺省 0）", example = "0")
		public Integer coupon_discount;

		@Schema(
				description = "优惠券优惠明细（DB JSON：数组→数组，对象→对象，空/null → **[]**；非法 → 嵌入 422「数据解析失败」）",
				example = "[]")
		public Object coupon_discount_desc;

		@Schema(
				description = "会员优惠明细（DB JSON：数组→数组，对象→对象，空/null → **[]**；非法 → 嵌入 422「数据解析失败」）",
				example = "[]")
		public Object member_discount_desc;

		@Schema(description = "币种（缺省 CNY）", example = "CNY")
		public String fee_type;

		@Schema(description = "汇率（缺省 1.0）", example = "1.0")
		public Float fee_rate;

		@Schema(description = "币种符号（缺省 ￥）", example = "￥")
		public String fee_symbol;

		@Schema(description = "第三方参数（**字符串列原样**）", example = "")
		public String third_params;
	}
}