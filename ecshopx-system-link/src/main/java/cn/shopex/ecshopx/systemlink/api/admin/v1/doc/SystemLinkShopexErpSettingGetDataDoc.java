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
 * 仅 OpenAPI 文档；shopexerp 配置 data（ThirdShopexErpSettingAdminService.getShopexErpSetting）。
 * 数据源 Redis（ShopexErpSettingRedisAccessor，保存端点写入恒 5 键：node_id/is_open/openapi_flag/openapi_token/is_openapi_open）。
 * 键缺失/空白 → 默认 {is_open:false,node_id:""}；**缓存 JSON 解析失败 → data=null（仍 HTTP 200）**；正常整体透传。
 * **openapi_token 明文返回（无掩码，实现如此）**。
 */
@Schema(name = "SystemLinkShopexErpSettingGetData")
public class SystemLinkShopexErpSettingGetDataDoc {

	@Schema(description = "ERP 节点ID（默认空串）", example = "erp-node-01")
	public String node_id;

	@Schema(description = "是否开启 ERP 对接（默认 false）", example = "true")
	public Boolean is_open;

	@Schema(description = "openapi 标记（保存端 trim 原值；默认空串）", example = "1")
	public String openapi_flag;

	@Schema(description = "openapi 令牌（**明文返回**；默认空串）", example = "token-abc123")
	public String openapi_token;

	@Schema(description = "是否开启 openapi（默认 false；仅保存过的缓存含本键）", example = "true")
	public Boolean is_openapi_open;
}
