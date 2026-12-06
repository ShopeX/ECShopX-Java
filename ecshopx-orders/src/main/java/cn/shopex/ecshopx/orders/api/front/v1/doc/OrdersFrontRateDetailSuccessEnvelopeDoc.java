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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 评价详情成功信封（标准 ApiResult，front WxappTradeRateController.getRateDetail）。
 * 证据：WxappTradeRateDetailService.getRateDetail:53-141 —— data 恒 **23 键**：
 * 评价行 19 键（item_spec_desc 与末尾覆写同键去重；is_reply/disabled/anonymous 为**布尔**，区别于创建端点 0/1；rate_pic null → 空串；star 域 Integer 可 null）
 * + avatar（微信 headimgurl，按 company_id+unionid 查会员微信信息，缺失 → 空串）
 * + username（昵称**脱敏**：≤4 码点原样，>4 取前 4 码点 + "***"；缺失/空白 → 空串）
 * + praise_num（Redis Hash ratePraise[rate_id]，缺失/非数字 → 0）
 * + reply_count（trade_rate_reply 按 rate_id 计数）
 * + item_spec_desc 覆写（null → 空串）。
 * **查无兜底**：selectById 查无 → data 恒 5 键 {avatar:"",username:"",praise_num:0,reply_count:0,item_spec_desc:""}
 * （见 OrdersFrontRateDetailEmptyEnvelope；注意 selectById 不带 company_id 条件，跨租户可读——代码现状）。
 * 副作用：无（只读 SELECT + Redis 读 + 会员微信信息读）。
 */
@Schema(name = "OrdersFrontRateDetailSuccessEnvelope")
public class OrdersFrontRateDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "评价详情（恒 23 键）")
	public OrdersFrontRateDetailDataDoc data;

	/** 评价详情 23 键。证据：getRateDetail:65-140。 */
	@Schema(name = "OrdersFrontRateDetailData")
	public static class OrdersFrontRateDetailDataDoc {

		@Schema(description = "评价自增 ID", example = "1")
		public Long rate_id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "商品 item ID", example = "1001")
		public Long item_id;

		@Schema(description = "商品 goods ID", example = "501")
		public Long goods_id;

		@Schema(description = "订单号（字符串）", example = "202612070001")
		public String order_id;

		@Schema(description = "评价用户 ID", example = "101")
		public Long user_id;

		@Schema(description = "评价图片（逗号拼接；null → 空串）", example = "https://example.com/rate/1.jpg")
		public String rate_pic;

		@Schema(description = "评价图片数", example = "1")
		public Integer rate_pic_num;

		@Schema(description = "评价内容", example = "质量很好，物流快")
		public String content;

		@Schema(description = "内容长度（UTF-8 字节数）", example = "27")
		public Integer content_len;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1765123200")
		public Integer updated;

		@Schema(description = "微信 unionid（可 null）", example = "oX1234567890")
		public String unionid;

		@Schema(description = "商品规格描述（null → 空串）", example = "红色")
		public String item_spec_desc;

		@Schema(description = "订单类型（normal/pointsmall）", example = "normal")
		public String order_type;

		@Schema(description = "是否已回复（布尔）", example = "false")
		public Boolean is_reply;

		@Schema(description = "是否屏蔽（布尔）", example = "false")
		public Boolean disabled;

		@Schema(description = "是否匿名（布尔）", example = "false")
		public Boolean anonymous;

		@Schema(description = "星级（域 Integer；创建 star=0 时为 null）", example = "5")
		public Integer star;

		@Schema(description = "评价者头像（微信 headimgurl；查无 → 空串）", example = "https://cdn.example.com/h.jpg")
		public String avatar;

		@Schema(description = "评价者昵称（**脱敏**：≤4 码点原样，>4 前 4 码点+***；缺失 → 空串）", example = "微信用户***")
		public String username;

		@Schema(description = "点赞数（Redis ratePraise；缺失/非数字 → 0）", example = "3")
		public Integer praise_num;

		@Schema(description = "回复数（trade_rate_reply 计数）", example = "1")
		public Integer reply_count;
	}

	/** 查无兜底形态。证据：getRateDetail:55-63（selectById 查无 → 恒 5 键空值对象）。 */
	@Schema(name = "OrdersFrontRateDetailEmptyEnvelope", description = "评价详情查无兜底信封（data 恒 5 键空值对象）")
	public static class OrdersFrontRateDetailEmptyEnvelopeDoc {

		@Schema(description = "业务码，成功固定 200", example = "200")
		public Integer code;

		@Schema(description = "提示文案，成功固定 success", example = "success")
		public String msg;

		@Schema(description = "查无兜底（恒 5 键）")
		public OrdersFrontRateDetailEmptyDataDoc data;
	}

	@Schema(name = "OrdersFrontRateDetailEmptyData", description = "查无兜底 data（恒 5 键：avatar/username 空串、praise_num/reply_count 0、item_spec_desc 空串）")
	public static class OrdersFrontRateDetailEmptyDataDoc {

		@Schema(description = "恒空串", example = "")
		public String avatar;

		@Schema(description = "恒空串", example = "")
		public String username;

		@Schema(description = "恒 0", example = "0")
		public Integer praise_num;

		@Schema(description = "恒 0", example = "0")
		public Integer reply_count;

		@Schema(description = "恒空串", example = "")
		public String item_spec_desc;
	}
}