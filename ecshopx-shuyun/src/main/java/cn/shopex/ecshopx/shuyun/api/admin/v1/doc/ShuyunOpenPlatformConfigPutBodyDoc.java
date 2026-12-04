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


package cn.shopex.ecshopx.shuyun.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；数云开放网关配置保存请求体（**@FlexibleBody(required=false) Map，仅读取 app_id/app_secret/access_token/enabled/is_enabled 五键**，其余键忽略）。
 * **补丁分类门控（按 body 键集合判定）**：
 * ① 凭据引导（仅 app_id/app_secret/enabled/is_enabled 子集且含 app_id 或 app_secret）→ 无记录时新建行；
 * ② 仅 access_token（可带 enabled/is_enabled）→ 须已有记录且库中 app_id/app_secret 齐全（各 422 文案）；
 * ③ 仅启用开关 → 须已有记录；④ 其他组合/空 body → 须已有记录（422「无配置记录，请先保存应用凭据。」）。
 * app_id trim 后非空白才更新；app_secret 非空白才更新（不 trim）；access_token 键存在：非空白 → 更新并置 is_over_due=0，空白/null → **清空 token**；
 * enabled 优先于 is_enabled（真值=布尔 true/非零/1/true/yes/on 忽略大小写）；置真须 token 有效（缺失/过期各 422）。
 * plat_code 恒置 OFFLINE；auth_value 空时回填配置项 shuyun auth-value。company_id 取 Operator JWT。
 */
@Schema(name = "ShuyunOpenPlatformConfigPutBody")
public class ShuyunOpenPlatformConfigPutBodyDoc {

	@Schema(description = "应用ID（trim 后非空白才更新；凭据引导补丁可新建记录）", example = "sy-app-001")
	public String app_id;

	@Schema(description = "应用密钥（非空白才更新，原文落库；查询仅返回掩码）", example = "secret-abcdef123456")
	public String app_secret;

	@Schema(description = "访问令牌（键存在：非空白 → 更新并置 is_over_due=0；空白/null → 清空；**单独补丁须库中凭据齐全**）",
			example = "token-xyz987654321")
	public String access_token;

	@Schema(description = "启用开关（优先于 is_enabled；真值 true/非零/1/true/yes/on；置真须有效 token，否则 422）", example = "true")
	public Object enabled;

	@Schema(description = "启用开关别名（enabled 键存在时忽略本键）", example = "1")
	public Object is_enabled;
}
