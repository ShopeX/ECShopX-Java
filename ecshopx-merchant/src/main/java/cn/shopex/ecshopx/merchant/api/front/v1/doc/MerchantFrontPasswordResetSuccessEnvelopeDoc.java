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

package cn.shopex.ecshopx.merchant.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 重置商户登录密码成功信封（**非标准 ApiResult：恒仅 {data:...}，无 code/msg 键**）。
 * 证据：{@code MerchantWxappPasswordResetService.reset}——
 * **data 双形态**：申请 audit_status=2 且未禁用 → {mobile,password:"已短信通知"}（明文不回传，短信异步通知）；
 * 其他审核态/禁用 → **data=[]（空数组，软失败不报错）**。
 * 副作用：operators.password bcrypt 更新；短信重置通知入队；ECX-10617 会员 JWT 无申请行时自动新建（audit_status=1/disabled=true → 本端点恒返回 []）。
 */
@Schema(name = "MerchantFrontPasswordResetSuccessEnvelope", description = "重置商户密码成功（恒 {data}，无 code/msg）")
public class MerchantFrontPasswordResetSuccessEnvelopeDoc {

	@Schema(description = "**双形态**：审核通过且未禁用 → {mobile,password}；否则 []（空数组）",
			oneOf = {MerchantFrontPasswordResetDataDoc.class})
	public Object data;

	@Schema(name = "MerchantFrontPasswordResetData")
	public static class MerchantFrontPasswordResetDataDoc {

		@Schema(description = "主操作员手机号", example = "13800138000")
		public String mobile;

		@Schema(description = "不回传明文；固定提示已短信通知", example = "已短信通知")
		public String password;
	}
}
