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
 * 仅 OpenAPI 文档；提交审核请求体（@FlexibleBody(required=false) Map）。
 * wxaAppId/wxa_name：query 非空白优先，否则 body（trim；null/空白 → 空串）。wxaAppId 非空且非 0 时校验本公司绑定（未绑定 → 400001+400）。
 * templateName：**query containsKey 即优先（可 null）**，否则 body 键（String 化 trim）；**无默认值**（与上架端点缺省 yykweishop 不同）；模板查无 → 422「选择的小程序模板不存在」。
 * templateOptions：仅 body 且须 Map/List<Map>（query 非空白提供 → 422「模板参数格式错误」；null → {}）；**本端点合并结果未被使用（@SuppressWarnings unused，代码原样），不影响提交 payload**。
 * 副作用：weapp 行 audit_status=2 预写库 + 微信 modify_domain（failOnWechatErrcode=true）+ getcategory + submit_audit（errcode>0 且 ≠85009 → 嵌入 400；**无事务回滚**）。
 */
@Schema(name = "WechatWxaSubmitReviewBody")
public class WechatWxaSubmitReviewBodyDoc {

	@Schema(description = "目标小程序 appid（query 非空白优先；非空且非 0 须本公司已绑定；空白/0 跳过绑定校验但后续微信调用可能失败）", example = "wx1234567890abcdef")
	public String wxaAppId;

	@Schema(description = "小程序名称（query 非空白优先；用于审核 payload）", example = "示例小程序")
	public String wxa_name;

	@Schema(description = "模板 key（query containsKey 即优先；无默认值；查无 → 422「选择的小程序模板不存在」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "yykweishop")
	public String templateName;

	@Schema(description = "模板参数（仅 body；Map 或 List<Map>；query 提供 → 422；本端点合并结果未使用）", example = "{\"extEnable\":true}")
	public Object templateOptions;
}
