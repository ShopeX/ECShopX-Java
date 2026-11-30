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

package cn.shopex.ecshopx.aftersales.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取线下退款银行信息成功信封，对应运行时 {@code ApiResult.ok(Object)}
 * （data 命中为已审核线下转账支付记录 24 键对象（见 RefundOfflineBankRow），查无/订单号非数字为空数组 []，
 * 两种形态见 examples）。
 */
@Schema(name = "RefundOfflineBankSuccessEnvelope")
public class RefundOfflineBankSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description =
					"已审核线下转账支付记录：命中为 24 键对象（见 RefundOfflineBankRow）；查无/订单号非数字为空数组 []（见 empty example）")
	public RefundOfflineBankRowDoc data;
}