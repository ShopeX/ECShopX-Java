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

package cn.shopex.ecshopx.chinaumspay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；业务失败 Dingo 信封（HTTP 200）。ResourceException 由
 * {@code DivisionControllerResourceExceptionAdvice}（bundle 内最高优先级 advice）统一写出
 * {@code {"data":{message,status_code:422}}}；ForbiddenException 在有 Dingo 注解的方法经
 * {@code GlobalExceptionHandler} 写出同构 403。
 */
@Schema(name = "ChinaumsBizFailEnvelope")
public class ChinaumsBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public ChinaumsBizFailDataDoc data;

	@Schema(name = "ChinaumsBizFailData")
	public static class ChinaumsBizFailDataDoc {

		@Schema(description = "错误文案（业务失败原因）", example = "导出有误,暂无数据导出")
		public String message;

		@Schema(description = "业务状态码（HTTP 仍为 200）：422 业务失败 / 403 未激活或越权", example = "422")
		public Integer status_code;
	}
}