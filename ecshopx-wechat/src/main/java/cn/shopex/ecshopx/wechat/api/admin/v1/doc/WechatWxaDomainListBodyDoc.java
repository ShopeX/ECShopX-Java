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
 * 仅 OpenAPI 文档；获取域名请求体（@FlexibleBody(required=false) Map；body 非 null 值优先，否则 query/表单参数）。
 * wxaAppId：trim 后须本公司 bind+未删除（空白/未绑定 → **BadRequest「小程序未绑定，请重新绑定」嵌入 400001**——嵌入码为业务码语义但落 status_code，代码原样）。
 * templateName：trim 可选（模板 key_name 查 domain；无行 → 环境 fallback）。未知键忽略。
 */
@Schema(name = "WechatWxaDomainListBody")
public class WechatWxaDomainListBodyDoc {

	@Schema(description = "小程序 appid（trim；须本公司已绑定）", requiredMode = Schema.RequiredMode.REQUIRED, example = "wx1234567890abcdef")
	public String wxaAppId;

	@Schema(description = "模板 key（可选 trim；查本地 domain 结构）", example = "yykweishop")
	public String templateName;
}
