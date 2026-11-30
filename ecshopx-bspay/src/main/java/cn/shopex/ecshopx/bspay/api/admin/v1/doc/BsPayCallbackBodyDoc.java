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

package cn.shopex.ecshopx.bspay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；斗拱（BSPay）异步回调请求体（{@code BsPayCallbackOrchestratorService.handle}
 * 外层消费 resp_data/sign 两键；resp_data JSON 解析后按事件类型消费业务键，见 resp_data 说明）。
 * 验签：SHA256withRSA(sign Base64, resp_data 原文, 配置公钥)。
 */
@Schema(name = "BsPayCallbackBody", description = "斗拱回调入参（外层 2 键；业务数据在 resp_data JSON 字符串内）")
public class BsPayCallbackBodyDoc {

	@Schema(
			description =
					"业务数据 JSON 字符串（验签原文；解析失败报「回调数据无效」）。"
							+ "支付事件（pay.*）消费：req_seq_id 交易单号（必填）、trans_stat（S=成功其余失败）、"
							+ "out_trans_id 渠道流水、wx_response.bank_type；"
							+ "提现事件（withdraw.bspay）消费：req_seq_id 提现请求号、trans_status（S 成功/F 失败/P 处理中，"
							+ "其余忽略）、sub_resp_code/sub_resp_desc（失败原因）、hf_seq_id（日志）。"
							+ "其余上游键原样存入交易单 inital_response",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "{\"req_seq_id\":\"tx1\",\"trans_stat\":\"S\",\"out_trans_id\":\"demo-out-trans-id\"}")
	public String resp_data;

	@Schema(
			description =
					"RSA 签名（Base64；SHA256withRSA 对 resp_data 原文验签，失败报「签名验证失败」；"
							+ "示例为一次性演示密钥对生成，勿在任何环境使用）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example =
					"PFbm9xedmw91UMxlgGse2BtO///m5lpZPyyIf6+XHODTm1PIO5gcuX0zKwjHKtzxEoElrD5NQ0zVD0hG5l/uMYV2UvZzV0JaazUXaCw4lnDmeLFYOWgX6m+2/Jjif680fOvVoQ+Ckhx6jp1P/A8ZHxRpYoRGGOOYyc5ltUClqLy6MaRwJKEF9FxqyvvutIqCQ7VCL7jqqac/BVUWvM726tPJXMqcEvVX5f/VBgIpI6Rec2NtIIbRygqzAw3sPIqfLwg4zn75Ea/Mx4yIe0+VhiQnKXGfW9gcu5f5QhmtFHKbPP/Ef3egv90ZBKj7IKUHhbVhU+scOtIE9F7aqfH0Ng==")
	public String sign;
}