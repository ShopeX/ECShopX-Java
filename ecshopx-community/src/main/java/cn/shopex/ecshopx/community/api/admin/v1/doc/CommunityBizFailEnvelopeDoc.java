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

package cn.shopex.ecshopx.community.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；参数校验失败 Dingo 信封（HTTP 200），由
 * {@code CommunityActivityController} 控制器内 {@code @ExceptionHandler(BadRequestException)}
 * 优先写出：{data:{message,status_code,errors?}}；status_code 取嵌入码（缺省 422），
 * errors 为字段→校验规则数组（如 activity_id → [validation.required]）。
 */
@Schema(name = "CommunityBizFailEnvelope")
public class CommunityBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public CommunityBizFailDataDoc data;

	@Schema(name = "CommunityBizFailData")
	public static class CommunityBizFailDataDoc {

		@Schema(description = "错误文案（业务失败原因或「The given data was invalid.」）", example = "未查询到更新数据")
		public String message;

		@Schema(
				description = "业务状态码（HTTP 仍为 200）：422 业务失败/参数校验（缺省）/ 400 嵌入码 / 403 越权",
				example = "422")
		public Integer status_code;

		@Schema(
				description = "字段校验错误（仅 BadRequest 带 fieldErrors 时出现：字段名 → 规则数组）",
				example = "{\"activity_id\":[\"validation.required\"]}")
		public Map<String, List<String>> errors;
	}
}