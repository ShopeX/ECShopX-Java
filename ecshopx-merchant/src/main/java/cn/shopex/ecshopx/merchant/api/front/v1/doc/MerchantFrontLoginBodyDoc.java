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
 * 仅 OpenAPI 文档；H5 商家登录入参（front MerchantController.login，@FlexibleBody Map）。
 * **不走 merge**：3 键 body containsKey 优先（null 也占用）→ query 回退；Origin 头覆写 origin。
 * company_id 空值形态（null/false/0/""/"0"）时经 Origin 域名解析补齐；仍空 → 422 企业 ID 不能为空。
 * mobile 须中国手机号；vcode 为 merchant_login 场景短信码（一次性消费）。
 */
@Schema(name = "MerchantFrontLoginBody", description = "商家登录入参（mobile/vcode 必填；company_id 可经 Origin 补齐）")
public class MerchantFrontLoginBodyDoc {

	@Schema(description = "手机号（必填；缺失 → 422 手机号不能为空；非中国手机号 → 422 请输入正确的手机号）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "13800138000")
	public Object mobile;

	@Schema(description = "短信验证码（必填；merchant_login 场景；缺失 → 422 短信验证码不能为空；不匹配 → 422 短信验证码错误，命中消费一次性）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "123456")
	public Object vcode;

	@Schema(description = "公司 ID（空值形态 null/false/0/\"\"/\"0\" 时经 Origin 域名解析补齐；仍空/非正整数 → 422 企业 ID 不能为空）",
			example = "1")
	public Object company_id;
}
