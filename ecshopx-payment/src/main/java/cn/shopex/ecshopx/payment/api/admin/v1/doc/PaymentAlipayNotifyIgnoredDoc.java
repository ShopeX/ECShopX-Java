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

package cn.shopex.ecshopx.payment.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；支付宝异步通知忽略响应（**裸 JSON {"data":[]}，非 ApiResult**，
 * AlipayNotifyFacade.handle:71-75）：请求参数缺少 passback_params 键时直接返回，不做任何处理。
 */
@Schema(name = "PaymentAlipayNotifyIgnored")
public class PaymentAlipayNotifyIgnoredDoc {

	@Schema(description = "恒空数组（未处理标记）", example = "[]")
	public List<Object> data;
}