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


package cn.shopex.ecshopx.thirdparty.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；达摩 CRM 配置行（DmCrmSettingAdminService.setSetting 写入 Redis 的恒 7 键 JSON，getSetting readValue 原样透传）。
 * Redis 键 DmCrmSetting:{sha1(companyId)}；未配置/「0」/空白 → 仅 {is_open:false}（其余键缺失）；非法 JSON → data=null。
 * encodeAESKey 恒等于写入时的 app_secret 原文；url 缺省空串；company_id 为写入时 JWT 公司ID。
 */
@Schema(name = "ThirdPartyDmCrmSettingRow")
public class ThirdPartyDmCrmSettingRowDoc {

	@Schema(description = "是否开启（保存时 Boolean 或字符串「true」→ true，其余 false；未配置恒 false）", example = "true")
	public Boolean is_open;

	@Schema(description = "企业标识（保存时 trim；未配置时缺失）", example = "shopex-demo")
	public String ent_sign;

	@Schema(description = "应用 key（保存时 trim；未配置时缺失）", example = "dm-app-key")
	public String app_key;

	@Schema(description = "应用密钥（保存时 trim；未配置时缺失）", example = "dm-app-secret")
	public String app_secret;

	@Schema(description = "AES 密钥（**恒等于写入时 app_secret 原文**；未配置时缺失）", example = "dm-app-secret")
	public String encodeAESKey;

	@Schema(description = "回调/接口地址（保存时 trim，缺省空串；未配置时缺失）", example = "https://dm.example.com/api")
	public String url;

	@Schema(description = "公司ID（写入时 JWT 值；未配置时缺失）", example = "1")
	public Long company_id;
}
