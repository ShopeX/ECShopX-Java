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

import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersListTradeRowDoc;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 支付单详情成功信封（标准 ApiResult，front PaymentController.getTradeDetail）。
 * 证据：WxappPaymentTradeDetailService.getTradeDetail —— trade 按 trade_id+company_id+user_id **本人限定**查询：
 * 命中 → data=**50 键交易行**（与后台 OrdersListTradeRow 同键集，allOf 复用；**类型差量**：
 * time_start/time_expire 解析为 **Long epoch 或 null**（非数字/空白 → null）；
 * inital_request/inital_response **JSON 解码为任意 JSON 值或 null**（空白/解码失败 → null）——见差量段）；
 * 查无 → **data=[] 空数组**（成功返回，见 Empty 信封）。
 * claims.user_id 空白 → 按 "0" 查询（通常查无 → []）。副作用：无（只读 SELECT）。
 */
@Schema(name = "OrdersFrontTradeDetailSuccessEnvelope")
public class OrdersFrontTradeDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "交易行（50 键；allOf 第二段为类型差量说明：time_start/time_expire Long|null、inital_* JSON 解码|null）",
			allOf = {OrdersListTradeRowDoc.class, OrdersFrontTradeDetailDataDoc.class})
	public Object data;

	/** 类型差量段（键集与基底一致，仅 4 键类型覆写说明）。 */
	@Schema(
			name = "OrdersFrontTradeDetailData",
			description = "H5 支付单差量：4 键类型覆写（其余 46 键同 OrdersListTradeRow）")
	public static class OrdersFrontTradeDetailDataDoc {

		@Schema(description = "交易开始时间（**Long epoch 秒或 null**；存储字符串非纯数字/空白 → null）", example = "1765123200")
		public Long time_start;

		@Schema(description = "交易过期时间（**Long epoch 秒或 null**；同上）", example = "1765126800")
		public Long time_expire;

		@Schema(
				description = "初始请求（**JSON 解码为任意 JSON 值**；空白/解码失败 → null；键集由支付通道请求决定）",
				example = "{\"out_trade_no\":\"202612070001T1\",\"total_fee\":\"20500\"}")
		public Object inital_request;

		@Schema(
				description = "初始响应（**JSON 解码为任意 JSON 值**；空白/解码失败 → null；键集由支付通道响应决定）",
				example = "{\"return_code\":\"SUCCESS\",\"prepay_id\":\"wx201410272009395522657a690389285100\"}")
		public Object inital_response;
	}

	/** 查无空数组形态。 */
	@Schema(name = "OrdersFrontTradeDetailEmptyEnvelope", description = "支付单详情查无信封（data 恒 []）")
	public static class OrdersFrontTradeDetailEmptyEnvelopeDoc {

		@Schema(description = "业务码，成功固定 200", example = "200")
		public Integer code;

		@Schema(description = "提示文案，成功固定 success", example = "success")
		public String msg;

		@Schema(description = "恒 [] 空数组", oneOf = {OrdersFrontTradeDetailEmptyArrayDoc.class})
		public Object data;
	}

	@Schema(name = "OrdersFrontTradeDetailEmptyArray", description = "**恒 []**（trade_id+company+user 查无，非对象）")
	public static class OrdersFrontTradeDetailEmptyArrayDoc extends java.util.ArrayList<Object> {

		private static final long serialVersionUID = 1L;
	}
}