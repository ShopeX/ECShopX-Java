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


package cn.shopex.ecshopx.community.api.front.v1.chief.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；申请提交参数失败 data（BadRequest → DINGO_400 嵌入 400）：手机号不能为空（claims.mobile 与 members 回查均无）/ 参数错误（company_id 超 int）。
 */
@Schema(name = "CommunityApplySubmitParam400Data")
public class CommunityApplySubmitParam400DataDoc {

	@Schema(description = "错误文案（两种固定）", example = "手机号不能为空")
	public String message;

	@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
	public Integer status_code;
}
