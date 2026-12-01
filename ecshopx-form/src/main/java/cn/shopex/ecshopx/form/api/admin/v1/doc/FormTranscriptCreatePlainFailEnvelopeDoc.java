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
 * 仅 OpenAPI 文档；创建成绩单真实 HTTP 400/401 失败信封（标准 ApiResult，NON_NULL，无 data 键）。
 * 证据：类级 @DingoResponse 仅 resource=DINGO（badRequest=NONE、unauthorized=false）：
 * BadRequestException（「成绩单名称必填！」/「模板必填」，嵌入码 411 被忽略）→
 * {@code GlobalExceptionHandler.handleBadRequest} 真实 HTTP 400 + {code:400,msg}；
 * UnauthorizedException（「未登录」，JWT 属性缺失）→ handleUnauthorized 真实 HTTP 401 + {code:401,msg}。
 */
@Schema(
		name = "FormTranscriptCreatePlainFailEnvelope",
		description = "真实 HTTP 400（参数必填）/ 401（未登录）标准 ApiResult（无 data）")
public class FormTranscriptCreatePlainFailEnvelopeDoc {

	@Schema(description = "与真实 HTTP 状态一致：400 参数必填 / 401 未登录", example = "400")
	public Integer code;

	@Schema(description = "错误文案（成绩单名称必填！ / 模板必填 / 未登录）", example = "成绩单名称必填！")
	public String msg;
}