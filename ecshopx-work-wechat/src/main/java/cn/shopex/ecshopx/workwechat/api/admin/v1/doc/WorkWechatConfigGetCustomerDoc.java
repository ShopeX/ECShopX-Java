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
 * 仅 OpenAPI 文档；企业微信配置 agents.customer（客户联系；Redis 透传 + 服务端补键）。
 * URL：恒追加 /workwechat/customer/notify/{corpid}，控制器再拼当前请求 host 前缀为绝对 URL；token/aes_key 空白 → **每次响应随机生成**（9-13 位字母数字 / 43 位，不回写 Redis）。
 */
@Schema(name = "WorkWechatConfigGetCustomer")
public class WorkWechatConfigGetCustomerDoc {

	@Schema(description = "客户联系 secret（未配置空串）", example = "")
	public String secret;

	@Schema(description = "回调 token（空白 → 随机 9-13 位字母数字，仅回显不落库）", example = "aB3xY9kQ2")
	public String token;

	@Schema(description = "回调 aes_key（空白 → 随机 43 位字母数字，仅回显不落库）", example = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMN012")
	public String aes_key;

	@Schema(description = "客户联系回调绝对 URL（host + /workwechat/customer/notify/{corpid}）", example = "https://admin.example.com/workwechat/customer/notify/ww1234567890abcdef")
	public String URL;
}
