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


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；小程序配置保存请求体（@FlexibleBody(required=false) Map；body 非 null 值优先，否则 query/表单参数）。
 * auto_publish：必填——Boolean → 1/0；数字仅 0/1；字符串 trim 仅「0」「1」（null/其他 → 422「自动发布参数错误」）。
 * authorizer_appsecret：可选（String.valueOf trim；null → 空串**覆盖清空**）。未知键忽略。
 * **不校验 JWT/company 归属**：selectById(appid) 存在即更新（跨公司可写，代码原样）。副作用：UPDATE wechat_auth auto_publish/appsecret/updated_at。
 */
@Schema(name = "WechatWxaSaveConfigBody")
public class WechatWxaSaveConfigBodyDoc {

	@Schema(description = "自动发布（必填：Boolean/数字0/1/字符串「0」「1」；其他 → 422「自动发布参数错误」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
	public Object auto_publish;

	@Schema(description = "appsecret（可选；trim；null → 空串覆盖）", example = "demo-appsecret")
	public String authorizer_appsecret;
}
