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
import java.util.ArrayList;

/**
 * 仅 OpenAPI 文档；H5 获取线下付款凭证空数组成功信封（**data 恒 []**）。
 * 证据：WxappOfflinePaymentUploadVoucherService.getOfflineVoucher —— order_id 非 Long（NumberFormatException）/
 * normal_orders 查无（company_id+order_id）/ 非本人（order.user_id≠claims.user_id）/ offline_payment 行查无
 * → Collections.emptyList() → {code:200,msg:"success",data:[]}。
 */
@Schema(name = "OrdersFrontOfflineVoucherEmptyEnvelope", description = "获取凭证空数组成功信封（查无/非本人，data 恒 []）")
public class OrdersFrontOfflineVoucherEmptyEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "恒 [] 空数组", oneOf = {OrdersFrontOfflineVoucherEmptyArrayDoc.class})
	public Object data;

	@Schema(name = "OrdersFrontOfflineVoucherEmptyArray", description = "**恒 []**（非对象）")
	public static class OrdersFrontOfflineVoucherEmptyArrayDoc extends ArrayList<Object> {

		private static final long serialVersionUID = 1L;
	}
}