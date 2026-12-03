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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；评价详情成功信封（**标准 ApiResult**，TradeRateController.getTradeRateInfo:131）。
 * data 恒 3 键 rateInfo/itemInfo/userReply + 条件 replyInfo（TradeRateAdminDetailService.getTradeRateInfo:130-166）。
 * rateInfo 恒 20 键（rate_pic 逗号拆分数组〔null/空白 → []〕；is_reply/disabled/anonymous 布尔化；
 * username 会员 lookup〔user_id null/≤0/查无 → "匿名"〕）。
 * itemInfo 恒单元素数组：order_type=pointsmall → pointsmall_items 原始行 58 列 + total_fee/total_point（60 键）；
 * 否则 items 原始行 84 列 + total_fee（85 键）；**SELECT * resultType=map 键保持 snake_case**；
 * item_id null/查无 → 空行（仅覆盖键，值 null）。total_fee/total_point 取订单行（company_id+order_id+item_id），查无 null。
 * replyInfo 仅 is_reply=true 且 seller 回复查有时出现（11 基础键 + operator_name〔查无空串〕）。
 * userReply 恒数组（buyer 回复 created ASC LIMIT 100；每行 11 基础键 + username）。
 * 失败：查无/公司不符 → ResourceException「评价不存在或无权限」→ HTTP 200 + data.status_code=422；
 * rate_id 空白 → Resource「参数缺失」422；非数字 → BadRequest「参数格式错误」（方法级 DINGO_400 被 OrdersAdminV1ExceptionAdvice
 * 抢先接管，嵌入码缺省 → **仍 422**）。副作用：无（只读 lookup）；GET 不触发 @ShopLog。@Activated(routeAlias="traderate.details.get")。
 */
@Schema(name = "OrdersTradeRateDetailSuccessEnvelope")
public class OrdersTradeRateDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "评价详情（恒 3 键 + 条件 replyInfo）")
	public OrdersTradeRateDetailDataDoc data;

	@Schema(name = "OrdersTradeRateDetailData")
	public static class OrdersTradeRateDetailDataDoc {

		@Schema(description = "评价主体（恒 20 键）")
		public OrdersTradeRateInfoDoc rateInfo;

		@io.swagger.v3.oas.annotations.media.ArraySchema(
				schema =
						@Schema(
								oneOf = {
									OrdersTradeRateDetailItemRowDoc.class,
									OrdersTradeRateDetailPointsmallItemRowDoc.class
								}),
				arraySchema =
						@Schema(
								description =
										"商品行（**恒单元素数组**；普通商品 85 键 / pointsmall 60 键 / item_id null・查无 → 空行仅覆盖键）。"
												+ "元素按 order_type 二选一：OrdersTradeRateDetailItemRow（items 原始行 84 列 + total_fee）"
												+ " / OrdersTradeRateDetailPointsmallItemRow（pointsmall_items 原始行 58 列 + total_fee/total_point）。"
												+ "SELECT * resultType=map，键保持数据库 snake_case 原样"))
		public List<Object> itemInfo;

		@Schema(description = "【条件键：is_reply=true 且 seller 回复查有】商家回复（12 键）")
		public OrdersTradeRateSellerReplyDoc replyInfo;

		@Schema(description = "买家追评数组（created ASC，上限 100；每行 12 键；无 []）")
		public List<OrdersTradeRateBuyerReplyDoc> userReply;
	}

	/** rateInfo 恒 20 键。证据：getTradeRateInfo:69-99 + TradeRate 域。 */
	@Schema(name = "OrdersTradeRateInfo", description = "评价主体（恒 20 键）")
	public static class OrdersTradeRateInfoDoc {

		@Schema(description = "评价 ID", example = "1")
		public Long rate_id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "商品 ID（可 null）", example = "1")
		public Long item_id;

		@Schema(description = "产品 ID（可 null）", example = "1")
		public Long goods_id;

		@Schema(description = "订单号（字符串）", example = "202311010001")
		public String order_id;

		@Schema(description = "用户 ID（可 null）", example = "1")
		public Long user_id;

		@Schema(description = "评价图片数（可 null）", example = "0")
		public Integer rate_pic_num;

		@Schema(description = "评价内容（可 null）", example = "很好")
		public String content;

		@Schema(description = "评价内容长度（可 null）", example = "2")
		public Integer content_len;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Integer updated;

		@Schema(description = "unionid（可 null）", example = "")
		public String unionid;

		@Schema(description = "规格描述（可 null）", example = "红色 L")
		public String item_spec_desc;

		@Schema(description = "订单类型（缺省 normal；pointsmall 走积分商品行）", example = "normal")
		public String order_type;

		@Schema(description = "评价图片（逗号拆分 trim 去空；null/空白 → []）", example = "[]")
		public List<String> rate_pic;

		@Schema(description = "是否已回复（布尔化，null → false）", example = "false")
		public Boolean is_reply;

		@Schema(description = "是否屏蔽（布尔化，null → false）", example = "false")
		public Boolean disabled;

		@Schema(description = "是否匿名（布尔化，null → false）", example = "false")
		public Boolean anonymous;

		@Schema(description = "星级（可 null）", example = "5")
		public Integer star;

		@Schema(description = "会员用户名（user_id null/≤0/查无/空 → \"匿名\"）", example = "示例会员")
		public String username;
	}

	/** 回复基础 11 键。证据：replyBaseMap:171-185 + TradeRateReply 域。 */
	@Schema(name = "OrdersTradeRateReplyBase", description = "回复基础行（恒 11 键）")
	public static class OrdersTradeRateReplyBaseDoc {

		@Schema(description = "回复 ID", example = "1")
		public Long reply_id;

		@Schema(description = "评价 ID", example = "1")
		public Long rate_id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "用户 ID（可 null）", example = "1")
		public Long user_id;

		@Schema(description = "操作员 ID（可 null）", example = "0")
		public Long operator_id;

		@Schema(description = "回复内容（可 null）", example = "感谢支持")
		public String content;

		@Schema(description = "回复内容长度（可 null）", example = "4")
		public Integer content_len;

		@Schema(description = "角色（seller/buyer）", example = "seller")
		public String role;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Integer updated;

		@Schema(description = "unionid（可 null）", example = "")
		public String unionid;
	}

	/** 商家回复 12 键。证据：getTradeRateInfo:134-146。 */
	@Schema(name = "OrdersTradeRateSellerReply", description = "商家回复（11 基础键 + operator_name；条件键）")
	public static class OrdersTradeRateSellerReplyDoc {

		@Schema(description = "回复 ID", example = "1")
		public Long reply_id;

		@Schema(description = "评价 ID", example = "1")
		public Long rate_id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "用户 ID（可 null）", example = "0")
		public Long user_id;

		@Schema(description = "操作员 ID（可 null）", example = "1")
		public Long operator_id;

		@Schema(description = "回复内容（可 null）", example = "感谢支持")
		public String content;

		@Schema(description = "回复内容长度（可 null）", example = "4")
		public Integer content_len;

		@Schema(description = "角色（恒 seller）", example = "seller")
		public String role;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Integer updated;

		@Schema(description = "unionid（可 null）", example = "")
		public String unionid;

		@Schema(description = "操作员用户名（operator_id null/≤0/查无/字段 null → 空串）", example = "admin")
		public String operator_name;
	}

	/** 买家追评 12 键。证据：getTradeRateInfo:148-166。 */
	@Schema(name = "OrdersTradeRateBuyerReply", description = "买家追评行（11 基础键 + username）")
	public static class OrdersTradeRateBuyerReplyDoc {

		@Schema(description = "回复 ID", example = "2")
		public Long reply_id;

		@Schema(description = "评价 ID", example = "1")
		public Long rate_id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "用户 ID（可 null）", example = "1")
		public Long user_id;

		@Schema(description = "操作员 ID（可 null）", example = "0")
		public Long operator_id;

		@Schema(description = "追评内容（可 null）", example = "用了几天不错")
		public String content;

		@Schema(description = "追评内容长度（可 null）", example = "7")
		public Integer content_len;

		@Schema(description = "角色（恒 buyer）", example = "buyer")
		public String role;

		@Schema(description = "创建时间（Unix 秒）", example = "1700003600")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1700003600")
		public Integer updated;

		@Schema(description = "unionid（可 null）", example = "")
		public String unionid;

		@Schema(description = "会员用户名（user_id null/≤0/查无/空 → \"匿名\"）", example = "示例会员")
		public String username;
	}
}