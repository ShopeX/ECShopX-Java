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
 * 仅 OpenAPI 文档；上架小程序审核请求体（**标准 @RequestBody Map（JSON 对象）**；与 query 合并规则：**query 非空白优先**，否则 body 键）。
 * wxaAppId：目标小程序 appid（query 优先；须本公司 bind+未删除，否则 422 嵌入 400+400001「小程序未绑定，请重新绑定」）。
 * wxa_name：小程序名称（query 优先）。templateName：模板 key（query 存在即优先；缺省 **yykweishop**；不存在 → 422「选择的小程序模板不存在」/「小程序模板不存在」）。
 * templateOptions：**仅 body 且须 Map/List<Map>**（query 提供 → 422「模板参数格式错误」；List 形态逐元素 Map 合并；null → {}）；键值透传微信 ext_json。
 * 副作用：ecshopx.wechat.is-automatic-submit-review=true → 提交审核链；false → 仅上传代码链（modify_domain/commit/类目校验等）。
 */
@Schema(name = "WechatWxaUploadBody")
public class WechatWxaUploadBodyDoc {

	@Schema(description = "目标小程序 appid（query 同名优先；须本公司已绑定）", requiredMode = Schema.RequiredMode.REQUIRED, example = "wx1234567890abcdef")
	public String wxaAppId;

	@Schema(description = "小程序名称（query 同名优先）", example = "示例小程序")
	public String wxa_name;

	@Schema(description = "模板 key（query 存在即优先；缺省 yykweishop）", example = "yykweishop")
	public String templateName;

	@Schema(description = "模板参数（仅 body；Map 或 List<Map> 合并；query 提供 → 422「模板参数格式错误」；透传 ext_json）", example = "{\"extEnable\":true}")
	public Object templateOptions;
}
