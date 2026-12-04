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


package cn.shopex.ecshopx.workwechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存企业微信配置 agents.customer（3 键均可缺席；缺席/null → 空串落库；值 String 化 trim）。
 */
@Schema(name = "WorkWechatConfigSetCustomer")
public class WorkWechatConfigSetCustomerDoc {

	@Schema(description = "客户联系 secret", example = "customer-secret")
	public Object secret;

	@Schema(description = "回调 token（空串落库；查询时空白随机回显）", example = "")
	public Object token;

	@Schema(description = "回调 aes_key（空串落库；查询时空白随机回显）", example = "")
	public Object aes_key;
}
