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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 保存浏览业务失败信封（**HTTP 仍 200**，MembersFrontV1ExceptionAdvice：
 * ResourceException 携带 fieldErrors → {"data":{message,status_code:422,errors}}，无 code/msg 键）。
 * 唯一分支（MembersController.saveBrowseHistory）：item_id body 与 query 双缺 →
 * message=参数错误、errors={"item_id":["validation.required"]}。
 * **其余失败均为 200 data.status=false 软失败**（见 MembersFrontBrowseHistorySaveSuccessEnvelope）；
 * 鉴权失败 → 真实 401/403（MembersFrontUnauthorizedDingoEnvelope / MembersFrontDisabled403Envelope）。
 */
@Schema(
		name = "MembersFrontBrowseHistorySaveBizFailEnvelope",
		description = "保存浏览业务失败信封（HTTP 200，data.status_code=422，errors 恒 item_id）")
public class MembersFrontBrowseHistorySaveBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontBrowseHistorySaveBizFailDataDoc data;

	@Schema(name = "MembersFrontBrowseHistorySaveBizFailData")
	public static class MembersFrontBrowseHistorySaveBizFailDataDoc {

		@Schema(description = "错误文案，固定 参数错误", example = "参数错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;

		@Schema(description = "字段错误（**动态键 Map**：本端点恒仅一键 item_id → [validation.required]，"
				+ "证据 MembersController.saveBrowseHistory 的 Map.of(\"item_id\", List.of(\"validation.required\"))）",
				example = "{\"item_id\":[\"validation.required\"]}")
		public MembersFrontBrowseHistorySaveFieldErrorsDoc errors;
	}

	@Schema(name = "MembersFrontBrowseHistorySaveFieldErrors",
			description = "字段错误映射（运行期 Map<String,List<String>>，本端点键集恒 {item_id}）")
	public static class MembersFrontBrowseHistorySaveFieldErrorsDoc {

		@Schema(description = "item_id 校验错误码列表（恒 [validation.required]）",
				example = "[\"validation.required\"]")
		public List<String> item_id;
	}
}
