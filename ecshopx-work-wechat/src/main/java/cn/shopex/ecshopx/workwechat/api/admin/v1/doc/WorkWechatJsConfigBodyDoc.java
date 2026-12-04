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
 * 仅 OpenAPI 文档；JsSDK 请求体（@FlexibleBody(required=false) Map；**仅读 body.url，无 query 合并**）。
 * url：String 化 trim 后空白 → 422「当前页面url必填」；参与企微 JS-SDK 签名（jsapi_ticket&noncestr&timestamp&url 的 SHA1）。
 */
@Schema(name = "WorkWechatJsConfigBody")
public class WorkWechatJsConfigBodyDoc {

	@Schema(description = "当前页面完整 URL（必填；参与签名，须与前端页面地址一致）", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://h5.example.com/workwechat?company_id=1")
	public Object url;
}
