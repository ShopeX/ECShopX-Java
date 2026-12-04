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
 * 仅 OpenAPI 文档；上传隐私指引文件 multipart 请求体（consumes=multipart/form-data；@RequestParam 双 part）。
 * wxaAppId：业务必填（null/空白 → 422「缺少小程序 appid」）；companyId>0 时校验本公司绑定（未绑定 → code=400001+status_code=400）。
 * file：必填非空（缺失/空 → 422「上传文件失败」）；扩展名须 txt（大小写不敏感，否则 422「仅支持txt」）；大小 >0 且 ≤100KB（>100KB → 422「大小不超过100kb」）。
 * 副作用：写临时目录 → 微信 OPEN_UPLOAD_PRIVACY_FILE 上传 → finally 递归删除临时目录；无本地持久写库。
 */
@Schema(name = "WechatWxaPrivacyExtFileBody")
public class WechatWxaPrivacyExtFileBodyDoc {

	@Schema(description = "小程序 appid（业务必填；须本公司已绑定）", requiredMode = Schema.RequiredMode.REQUIRED, example = "wx1234567890abcdef")
	public String wxaAppId;

	@Schema(description = "隐私指引 txt 文件（≤100KB；扩展名须 txt）", requiredMode = Schema.RequiredMode.REQUIRED, type = "string", format = "binary")
	public String file;
}
