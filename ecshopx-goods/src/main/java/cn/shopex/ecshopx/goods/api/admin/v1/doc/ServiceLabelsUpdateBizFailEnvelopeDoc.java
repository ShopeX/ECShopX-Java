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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；更新数值属性业务/参数失败包装信封（**HTTP 仍 200**）。
 * 证据：BadRequestException 经控制器局部 @ExceptionHandler → {"data":{message,status_code:422[,errors]}}；
 * ResourceException 经 {@code GoodsAdminV1ExceptionAdvice}（HIGHEST_PRECEDENCE）→ {"data":{message,status_code:422}}（无真实 400/422）。
 * 文案：更新会员数值属性出错.（路径 label_id 或 body 字段校验，**带 errors**：label_id → [validation.required]/[validation.integer]/[validation.min.numeric]；
 * label_name → [validation.required]；label_price → [validation.required]/[validation.numeric]/[validation.min.numeric]；
 * service_type → [validation.required]/[validation.in]）；company_id 缺失或无效（JWT readRequiredLong，无 errors）；
 * label_id={id}的会员数值属性不存在（行不存在）；请确认您的会员数值属性信息后再提交.（他公司）。
 */
@Schema(
		name = "ServiceLabelsUpdateBizFailEnvelope",
		description = "业务/参数失败包装信封（HTTP 200，data.status_code=422）")
public class ServiceLabelsUpdateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public ServiceLabelsUpdateBizFailDataDoc data;

	@Schema(name = "ServiceLabelsUpdateBizFailData")
	public static class ServiceLabelsUpdateBizFailDataDoc {

		@Schema(
				description =
						"错误文案：更新会员数值属性出错. / company_id 缺失或无效 / label_id={id}的会员数值属性不存在 / 请确认您的会员数值属性信息后再提交.",
				example = "更新会员数值属性出错.")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;

		@Schema(
				description =
						"字段错误（**条件键**：路径/body 校验失败时出现；label_id → [validation.required]/[validation.integer]/[validation.min.numeric]；"
								+ "label_name → [validation.required]；label_price → [validation.required]/[validation.numeric]/[validation.min.numeric]；"
								+ "service_type → [validation.required]/[validation.in]）",
				example = "{\"label_price\":[\"validation.numeric\"]}")
		public Map<String, List<String>> errors;
	}
}