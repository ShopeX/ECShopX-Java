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
 * 仅 OpenAPI 文档；企业微信配置 agents.dianwu（店务应用；缺失自动补占位 + 服务端恒追加 3 键）。
 * h5_url=配置 dis-workwechat-h5-base-uri + ?company_id={companyId}；h5_host=base-uri 的 host[:port]；verify_file_name=最新校验文件 basename+.txt（无 → 空串）。
 */
@Schema(name = "WorkWechatConfigGetDianwu")
public class WorkWechatConfigGetDianwuDoc {

	@Schema(description = "店务应用 agent_id（未配置空串）", example = "")
	public String agent_id;

	@Schema(description = "店务应用 secret（未配置空串）", example = "")
	public String secret;

	@Schema(description = "店务 H5 入口（base-uri?company_id=当前公司）", example = "https://h5.example.com/workwechat?company_id=1")
	public String h5_url;

	@Schema(description = "店务 H5 host[:port]（base-uri 解析）", example = "h5.example.com")
	public String h5_host;

	@Schema(description = "最新域名校验文件名（basename+.txt；无 → 空串）", example = "")
	public String verify_file_name;
}
