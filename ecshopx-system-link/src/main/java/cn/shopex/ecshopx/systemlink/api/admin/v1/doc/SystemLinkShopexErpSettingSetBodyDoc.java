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


package cn.shopex.ecshopx.systemlink.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；shopexerp 配置保存请求体（**@FlexibleBody(required=false) Map，读取 node_id/is_open/openapi_flag/openapi_token/is_openapi_open 五键**，其余键忽略）。
 * 合并规则：JSON 请求 = 非空 query 单值 + body（body 覆盖同名 query）；非 JSON = body（无 body 时 query）。
 * is_open/is_openapi_open：**仅布尔 true 或字符串 "true"（大小写敏感）判开启**；node_id/openapi_flag/openapi_token toString+trim（缺省空串）。
 * **保存语义**：五键全量覆盖写（**不保留旧缓存其他键——与聚水潭保存不同**）。company_id 取 Operator JWT。
 */
@Schema(name = "SystemLinkShopexErpSettingSetBody")
public class SystemLinkShopexErpSettingSetBodyDoc {

	@Schema(description = "ERP 节点ID（trim；缺省空串）", example = "erp-node-01")
	public String node_id;

	@Schema(description = "是否开启 ERP 对接（布尔 true 或字符串 \"true\" → true；其余含缺省 → false）", example = "true")
	public Object is_open;

	@Schema(description = "openapi 标记（trim 原值；缺省空串）", example = "1")
	public String openapi_flag;

	@Schema(description = "openapi 令牌（trim；缺省空串；查询端明文返回）", example = "token-abc123")
	public String openapi_token;

	@Schema(description = "是否开启 openapi（真值判定同 is_open；缺省 false）", example = "true")
	public Object is_openapi_open;
}
