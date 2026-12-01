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

package cn.shopex.ecshopx.form.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新成绩单真实 HTTP 400/401 失败信封（标准 ApiResult，NON_NULL，无 data 键）。
 * 证据：类级 @DingoResponse 仅 resource=DINGO（badRequest=NONE、unauthorized=false）：
 * BadRequestException → 真实 HTTP 400 + {code:400,msg}：「transcript_id 无效」/「缺少 evaluateItems，无法更新考评项」/
 * 「evaluateItems 须为数组」/「prop_id 格式无效」；
 * 方法内 JWT 属性缺失 → UnauthorizedException「未登录」→ 真实 HTTP 401 + {code:401,msg}。
 */
@Schema(
		name = "FormTranscriptUpdatePlainFailEnvelope",
		description = "真实 HTTP 400（参数/evaluateItems 校验）/ 401（未登录）标准 ApiResult（无 data）")
public class FormTranscriptUpdatePlainFailEnvelopeDoc {

	@Schema(description = "与真实 HTTP 状态一致：400 参数校验 / 401 未登录", example = "400")
	public Integer code;

	@Schema(
			description = "错误文案（transcript_id 无效 / 缺少 evaluateItems，无法更新考评项 / evaluateItems 须为数组 / prop_id 格式无效 / 未登录）",
			example = "缺少 evaluateItems，无法更新考评项")
	public String msg;
}