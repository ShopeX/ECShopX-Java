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


package cn.shopex.ecshopx.companys.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；企业微信小程序登录请求体（**@FlexibleBody required=true**：非 JSON CT 参数全空 → 嵌入 400 请求体不能为空；JSON CT 非法 JSON → 真实 500 handleException 兜底）。
 * appname 必填（空白 → 400 缺少name参数，登录失败!）；code 必填（企业微信 jscode；空白 → 400 导购登陆失败！）。
 */
@Schema(name = "CompanysWorkWechatLoginBody")
public class CompanysWorkWechatLoginBodyDoc {

	@Schema(description = "小程序名（必填非空白）", requiredMode = Schema.RequiredMode.REQUIRED, example = "guide_mini")
	public String appname;

	@Schema(description = "企业微信登录 jscode（必填）", requiredMode = Schema.RequiredMode.REQUIRED, example = "wx_jscode_xxx")
	public String code;
}
