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

package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；开通阿里通知模版缺参失败信封（**真实 HTTP 400**）：
 * template_id/scenes_name/is_open 为 required=true 的 @RequestParam，缺失 →
 * MissingServletRequestParameterException → GlobalExceptionHandler.handleMissingParam →
 * {@code {"code":400,"msg":"缺少参数: {name}"}}（标准 ApiResult，NON_NULL data 省略；不受 DingoResponse 影响）。
 */
@Schema(name = "PromotionsAliTemplateOpenMissingParamEnvelope")
public class PromotionsAliTemplateOpenMissingParamEnvelopeDoc {

	@Schema(description = "业务码，固定 400", example = "400")
	public Integer code;

	@Schema(description = "错误文案（参数名回填）：缺少参数: template_id / 缺少参数: scenes_name / 缺少参数: is_open", example = "缺少参数: template_id")
	public String msg;
}