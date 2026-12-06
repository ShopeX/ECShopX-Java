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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 评价列表成功信封（标准 ApiResult，front WxappTradeRateController.getRateList）。
 * 证据：WxappTradeRateListService.getRateList:58-172 ——
 * data 恒 2 键 {total_count,list}：item_id → 商品行解析 goods_id（order_type=pointsmall 查积分商城表），
 * 按 goods_id+company_id+disabled=false 查询，ORDER BY created DESC, star DESC, rate_pic_num DESC, content_len DESC；
 * total_count=过滤后全量计数；list 元素恒 **23 键**（评价行 19 键〔布尔归一〕+ avatar/username/praise_num/reply）。
 * username：user_id≤0 或会员 username 空白 → 匿名用户；否则 DataMasking.maskTruename（1 码点原样，n>1 → (n-1) 个 * + 末字符）。
 * reply 恒 1 键 {total_count}（回复计数）。
 * **空形态**：商品行查无/goods_id 缺失或非数字 → data=**[] 空数组**（见 OrdersFrontRateListEmptyEnvelope）。
 * 副作用：无（只读 SELECT + Redis 读 + 会员信息读）。
 */
@Schema(name = "OrdersFrontRateListSuccessEnvelope")
public class OrdersFrontRateListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "评价分页（恒 2 键）")
	public OrdersFrontRateListDataDoc data;

	@Schema(name = "OrdersFrontRateListData")
	public static class OrdersFrontRateListDataDoc {

		@Schema(description = "过滤后全量计数（非当前页行数）", example = "12")
		public Long total_count;

		@ArraySchema(
				schema = @Schema(implementation = OrdersFrontRateListRowDoc.class),
				arraySchema = @Schema(description = "评价行（每行恒 23 键；created/star/rate_pic_num/content_len 四键 DESC）"))
		public List<OrdersFrontRateListRowDoc> list;
	}

	/** 评价列表行 23 键。证据：getRateList:98-165。 */
	@Schema(name = "OrdersFrontRateListRow")
	public static class OrdersFrontRateListRowDoc {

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

		@Schema(description = "是否已回复（布尔）", example = "false")
		public Boolean is_reply;

		@Schema(description = "是否屏蔽（布尔；查询过滤恒 false）", example = "false")
		public Boolean disabled;

		@Schema(description = "是否匿名（布尔）", example = "false")
		public Boolean anonymous;

		@Schema(description = "星级（可 null）", example = "5")
		public Integer star;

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

		@Schema(description = "评价者头像（会员 avatar；缺失 → 空串）", example = "https://cdn.example.com/h.jpg")
		public String avatar;

		@Schema(
				description = "评价者用户名（user_id≤0/空白 → 匿名用户；否则脱敏：1 码点原样，n>1 → (n-1) 个 * + 末字符）",
				example = "**三")
		public String username;

		@Schema(description = "点赞数（Redis ratePraise；缺失/非数字 → 0）", example = "3")
		public Integer praise_num;

		@Schema(description = "回复计数（恒 1 键）")
		public OrdersFrontRateListReplyDoc reply;
	}

	@Schema(name = "OrdersFrontRateListReply", description = "回复计数（恒 total_count 1 键）")
	public static class OrdersFrontRateListReplyDoc {

		@Schema(description = "该评价回复总数", example = "1")
		public Integer total_count;
	}

	/** 空数组形态。证据：getRateList:66-83（商品查无/goods_id 缺失或非数字 → Collections.emptyList()）。 */
	@Schema(name = "OrdersFrontRateListEmptyEnvelope", description = "评价列表空数组信封（商品查无/goods_id 异常，data 恒 []）")
	public static class OrdersFrontRateListEmptyEnvelopeDoc {

		@Schema(description = "业务码，成功固定 200", example = "200")
		public Integer code;

		@Schema(description = "提示文案，成功固定 success", example = "success")
		public String msg;

		@Schema(description = "恒 [] 空数组", oneOf = {OrdersFrontRateListEmptyArrayDoc.class})
		public Object data;
	}

	@Schema(name = "OrdersFrontRateListEmptyArray", description = "**恒 []**（非对象）")
	public static class OrdersFrontRateListEmptyArrayDoc extends java.util.ArrayList<Object> {

		private static final long serialVersionUID = 1L;
	}
}