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
 * 仅 OpenAPI 文档；尝试发布请求体（@FlexibleBody(required=false) Map；走上架同款 merge：wxaAppId/wxa_name query 非空白优先、templateName query 存在即优先缺省 yykweishop、templateOptions 仅 body Map/List<Map>）。
 * **本端点仅使用 wxaAppId**（其余 merge 键被解析但不使用；templateOptions query 非空白仍会 422「模板参数格式错误」）。
 * wxaAppId：缺失/空白/字符串0 → 422「wxaAppId 不能为空」；未绑定本公司 → code=400001+status_code=400。
 */
@Schema(name = "WechatWxaTryReleaseBody")
public class WechatWxaTryReleaseBodyDoc {

	@Schema(description = "目标小程序 appid（query 非空白优先；业务必填；须本公司已绑定）", requiredMode = Schema.RequiredMode.REQUIRED, example = "wx1234567890abcdef")
	public String wxaAppId;
}
