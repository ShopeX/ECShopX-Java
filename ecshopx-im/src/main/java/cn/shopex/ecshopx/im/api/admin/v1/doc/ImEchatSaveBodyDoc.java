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

package cn.shopex.ecshopx.im.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存一洽配置请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code EChatController.saveInfo}：mergeInputLikeFlexibleResolver（application/json 时 query + body 合并，
 * body 覆盖同名键；非 JSON 仅取 body，null → 空 map）；company_id 取 JWT（null/≤0 → ForbiddenException「未激活」→ HTTP 200 包装 403）。
 * **仅读取 2 键**：is_open 经 normalizeIsOpen（null → "false"；Boolean → "true"/"false"；
 * **Number：doubleValue==0 → "true"，非 0 → "false"（0 为开启，注意反直觉）**；字符串严格等于 "true" → "true"，其余 → "false"）；
 * 归一后恒非空，服务层「开启状态必填」校验不可达。
 * echat_url 必填（null/空白 → BadRequestException「一洽客服链接地址必填」，类级 badRequest=DINGO_FIXED → HTTP 200 包装 422）。
 * {@code EChatConfigService.saveInfo}：payload {is_open,echat_url} 序列化写 Redis im:echat:{companyId}，返回 getInfo 结果。其余键不读取。
 */
@Schema(
		name = "ImEchatSaveBody",
		description = "保存一洽配置入参（echat_url 必填；is_open 可选归一；JSON 时同名 query 键被 body 覆盖）")
public class ImEchatSaveBodyDoc {

	@Schema(
			description =
					"开启状态（可选；归一为字符串 \"true\"/\"false\"：null → \"false\"；Boolean 原值；**Number 0 → \"true\"、非 0 → \"false\"**；"
							+ "字符串严格等于 \"true\" → \"true\"，其余 → \"false\"；缺省即关闭）",
			example = "true")
	public Object is_open;

	@Schema(
			description = "一洽客服链接地址（必填；null/空白 → 包装 422「一洽客服链接地址必填」（DINGO_FIXED）；原样存储）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "https://echat.example.com/chat")
	public Object echat_url;
}