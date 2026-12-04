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
 * 仅 OpenAPI 文档；达摩 CRM 配置保存请求体（@FlexibleBody(required=false) Map + mergeInputLikeFlexibleResolver）。
 * jsonLike（Content-Type 含 application/json）→ query/表单参数与 body 合并（body 同名覆盖）；否则 body 优先，body null 用参数表。
 * ent_sign/app_key/app_secret **键存在且非 null 必填**（缺失 → 422「缺少参数 {名}」）；保存值 String.valueOf 后 trim。
 * is_open：Boolean 原样；其余仅字符串「true」→ true（缺省 false）。url 可选（trim，缺省空串）。未知键忽略。
 * 副作用：Redis SET DmCrmSetting:{sha1(companyId)}（7 键 JSON：is_open/ent_sign/app_key/app_secret/encodeAESKey=app_secret 原文/url/company_id，无 TTL）。
 */
@Schema(name = "ThirdPartyDmCrmSettingSetBody")
public class ThirdPartyDmCrmSettingSetBodyDoc {

	@Schema(description = "企业标识（必填，保存时 trim；缺失/null → 422「缺少参数 ent_sign」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "shopex-demo")
	public String ent_sign;

	@Schema(description = "应用 key（必填，保存时 trim；缺失/null → 422「缺少参数 app_key」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "dm-app-key")
	public String app_key;

	@Schema(description = "应用密钥（必填，保存时 trim；缺失/null → 422「缺少参数 app_secret」；同时原文写入 encodeAESKey）", requiredMode = Schema.RequiredMode.REQUIRED, example = "dm-app-secret")
	public String app_secret;

	@Schema(description = "是否开启（Boolean 原样；其余仅「true」→ true；缺省 false）", example = "true")
	public Object is_open;

	@Schema(description = "回调/接口地址（可选，trim，缺省空串）", example = "https://dm.example.com/api")
	public String url;
}
