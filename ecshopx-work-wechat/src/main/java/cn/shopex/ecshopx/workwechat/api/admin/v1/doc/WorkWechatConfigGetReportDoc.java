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
 * 仅 OpenAPI 文档；企业微信配置 agents.report（汇报应用；Redis 透传，未配置默认空串 3 键）。
 */
@Schema(name = "WorkWechatConfigGetReport")
public class WorkWechatConfigGetReportDoc {

	@Schema(description = "汇报应用 secret（未配置空串）", example = "")
	public String secret;

	@Schema(description = "回调 token（未配置空串）", example = "")
	public String token;

	@Schema(description = "回调 aes_key（未配置空串）", example = "")
	public String aes_key;
}
