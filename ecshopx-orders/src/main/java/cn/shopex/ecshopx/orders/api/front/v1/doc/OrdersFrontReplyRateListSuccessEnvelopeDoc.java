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
 * 仅 OpenAPI 文档；H5 回复列表成功信封（标准 ApiResult，front WxappTradeRateController.getReplyRateList）。
 * 证据：WxappTradeRateReplyListService.getReplyRateList:44-63 ——
 * data 恒 2 键 {total_count,list}：company_id+rate_id 过滤（rate_id 纯数字 Long 精确，否则字符串比较），
 * ORDER BY operator_id DESC, created DESC；total_count=过滤后全量计数（int 截断）。
 * **pageSize=0 → 只回计数**：{total_count,list:[]}（不查行）。
 * list 元素恒 **11 键**（回复行 10 键 + username：buyer 且 user_id>0 → 微信昵称脱敏〔≤4 码点原样，>4 前 4+***〕；
 * seller 且 operator_id>0 → 固定「管理员回复」；其余 → 空串）。
 * 副作用：无（只读 SELECT + 会员微信信息读）。
 */
@Schema(name = "OrdersFrontReplyRateListSuccessEnvelope")
public class OrdersFrontReplyRateListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "回复分页（恒 2 键）")
	public OrdersFrontReplyRateListDataDoc data;

	@Schema(name = "OrdersFrontReplyRateListData")
	public static class OrdersFrontReplyRateListDataDoc {

		@Schema(description = "过滤后全量计数（int 截断；pageSize=0 时仅本键有值）", example = "2")
		public Integer total_count;

		@ArraySchema(
				schema = @Schema(implementation = OrdersFrontReplyRateListRowDoc.class),
				arraySchema = @Schema(description = "回复行（每行恒 11 键；operator_id/created DESC；pageSize=0 → []）"))
		public List<OrdersFrontReplyRateListRowDoc> list;
	}

	/** 回复列表行 11 键。证据：buildRowMap:88-141。 */
	@Schema(name = "OrdersFrontReplyRateListRow")
	public static class OrdersFrontReplyRateListRowDoc {

		@Schema(description = "回复自增 ID", example = "1")
		public Long reply_id;

		@Schema(description = "评价 ID", example = "1")
		public Long rate_id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "用户 ID（buyer；seller=null）", example = "101")
		public Long user_id;

		@Schema(description = "操作员 ID（seller；buyer=null）", example = "1")
		public Long operator_id;

		@Schema(description = "回复内容", example = "感谢支持！")
		public String content;

		@Schema(description = "内容长度（UTF-8 字节数）", example = "15")
		public Integer content_len;

		@Schema(description = "角色（seller / buyer）", allowableValues = {"seller", "buyer"}, example = "buyer")
		public String role;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(description = "微信 unionid（buyer；seller=null）", example = "oX1234567890")
		public String unionid;

		@Schema(
				description = "展示用户名（buyer 且 user_id>0 → 微信昵称脱敏：≤4 码点原样，>4 前 4 码点+***；"
						+ "seller 且 operator_id>0 → 固定 管理员回复；其余 → 空串）",
				example = "微信用户***")
		public String username;
	}
}