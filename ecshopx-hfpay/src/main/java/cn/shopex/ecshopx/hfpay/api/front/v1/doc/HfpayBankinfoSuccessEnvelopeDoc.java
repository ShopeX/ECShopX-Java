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

package cn.shopex.ecshopx.hfpay.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取单条银行卡信息成功信封（标准 ApiResult）。getBankCardAsResponseData：company（+登录 user_id 可选 +distributor_id 非空白须 Long 否则嵌入 400 distributor_id 参数格式错误）等值，updated_at DESC,id DESC LIMIT 1；无行 → data=[]。只读。
 */
@Schema(name = "HfpayBankinfoSuccessEnvelope")
public class HfpayBankinfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "双形态：银行卡行（13 键）或 **空数组 []**（无匹配）",
			oneOf = {HfpayFrontBankCardRowDoc.class})
	public Object data;
}
