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
 * 仅 OpenAPI 文档；分账失败重试成功信封，对应运行时
 * {@code ApiResult.ok(DivisionErrorLogResubmitService.resubmit(...))}（data 单键 status=更新行数）。
 */
@Schema(name = "ChinaumsDivisionResubmitSuccessEnvelope")
public class ChinaumsDivisionResubmitSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "重试受理结果（单键 status）")
	public ChinaumsDivisionResubmitDataDoc data;

	@Schema(name = "ChinaumsDivisionResubmitData")
	public static class ChinaumsDivisionResubmitDataDoc {

		@Schema(
				description = "更新行数（is_resubmit 0→2 等待执行的 UPDATE 影响行数；正常为 1，并发下可为 0）",
				example = "1")
		public Integer status;
	}
}