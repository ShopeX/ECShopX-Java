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
 * 仅 OpenAPI 文档；旺店通配置 data（WdtErpSettingAdminService.getSetting）。
 * 数据源 **Redis 键 WdtErpSetting:{sha1(company_id)}**（保存端写入恒 6 键：is_open/sid/app_key/app_secret/shop_no/company_id，
 * 开启时另含 shop_id（旺店通店铺ID，Long））；键缺失/空/非法 JSON → {is_open:false}；正常整体透传。
 * **app_secret 明文返回（无掩码，实现如此）**。
 */
@Schema(name = "SystemLinkWdtErpSettingGetData")
public class SystemLinkWdtErpSettingGetDataDoc {

	@Schema(description = "是否开启旺店通对接（默认 false）", example = "true")
	public Boolean is_open;

	@Schema(description = "旺店通 sid（卖家账号；默认空串）", example = "wdt-sid-001")
	public String sid;

	@Schema(description = "接口 app_key（默认空串）", example = "wdt-ak-001")
	public String app_key;

	@Schema(description = "接口 app_secret（**明文返回**；默认空串）", example = "wdt-secret-abc123")
	public String app_secret;

	@Schema(description = "店铺编码（默认空串）", example = "SHOP-001")
	public String shop_no;

	@Schema(description = "公司ID（保存时写入）", example = "1")
	public Long company_id;

	@Schema(description = "旺店通店铺ID（**条件键**：开启保存时经店铺查询接口校验后写入）", example = "888")
	public Long shop_id;
}
