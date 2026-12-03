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

/**
 * 仅 OpenAPI 文档；回复评价成功信封（**标准 ApiResult**，TradeRateController.replyTradeRate:119-121）。
 * data 恒 10 键（TradeRateAdminReplyService.replyTradeRate:70-81）：新插入 seller 回复行回显。
 * user_id 恒 null（seller 回复不设会员）；unionid 未设置 → null；role 恒 "seller"；
 * content_len=content UTF-8 字节数；created=当前 Unix 秒（**无 updated 键**，与详情回复行不同）。
 * 副作用（@Transactional）：UPDATE trade_rate SET is_reply=true（company_id+rate_id，0 行 → Resource「未查询到更新数据」嵌入 422 回滚）
 * + INSERT trade_rate_reply。**重复回复不拦截**（每次追加新 seller 行）。@ShopLog 非 GET 操作员日志。
 * @Activated(routeAlias="traderate.reply.put")。
 */
@Schema(name = "OrdersTradeRateReplySuccessEnvelope")
public class OrdersTradeRateReplySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新回复行回显（恒 10 键）")
	public OrdersTradeRateReplyDataDoc data;

	@Schema(name = "OrdersTradeRateReplyData", description = "seller 回复行（恒 10 键，无 updated）")
	public static class OrdersTradeRateReplyDataDoc {

		@Schema(description = "新回复 ID（自增回填）", example = "1")
		public Long reply_id;

		@Schema(description = "评价 ID", example = "1")
		public Long rate_id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "用户 ID（**恒 null**，seller 回复不设会员）", example = "null")
		public Long user_id;

		@Schema(description = "操作员 ID（JWT operator_id）", example = "1")
		public Long operator_id;

		@Schema(description = "回复内容（trim 后原文）", example = "感谢支持")
		public String content;

		@Schema(description = "回复内容长度（UTF-8 字节数）", example = "12")
		public Integer content_len;

		@Schema(description = "角色（恒 seller）", example = "seller")
		public String role;

		@Schema(description = "创建时间（当前 Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "unionid（未设置 → null）", example = "null")
		public String unionid;
	}
}