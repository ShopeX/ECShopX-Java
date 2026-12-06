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
 * 仅 OpenAPI 文档；H5 评价回复成功信封（标准 ApiResult，front WxappTradeRateController.replyRate）。
 * 证据：WxappTradeRateReplyRateService.replyRate —— data 恒 **10 键**新建回复行：
 * seller 分支 user_id/unionid=null、operator_id=入参；buyer 分支 operator_id=null、user_id/unionid=claims。
 * 副作用（@Transactional）：INSERT trade_rate_reply；**seller 分支**先 UPDATE trade_rate.is_reply=true
 * （0 行 → 422 未查询到更新数据）；buyer 分支不更新 is_reply。无异步/第三方。
 */
@Schema(name = "OrdersFrontReplyRateSuccessEnvelope")
public class OrdersFrontReplyRateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新建回复行（恒 10 键）")
	public OrdersFrontReplyRateDataDoc data;

	@Schema(name = "OrdersFrontReplyRateData")
	public static class OrdersFrontReplyRateDataDoc {

		@Schema(description = "回复自增 ID（INSERT 回填）", example = "1")
		public Long reply_id;

		@Schema(description = "评价 ID", example = "1")
		public Long rate_id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "用户 ID（buyer=claims；**seller=null**）", example = "101")
		public Long user_id;

		@Schema(description = "操作员 ID（seller=入参；**buyer=null**）", example = "1")
		public Long operator_id;

		@Schema(description = "回复内容（原样）", example = "感谢支持！")
		public String content;

		@Schema(description = "内容长度（UTF-8 字节数）", example = "15")
		public Integer content_len;

		@Schema(description = "角色（seller / buyer）", allowableValues = {"seller", "buyer"}, example = "buyer")
		public String role;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(description = "微信 unionid（buyer=claims；**seller=null**）", example = "oX1234567890")
		public String unionid;
	}
}