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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；申请查看敏感数据成功信封，对应
 * {@code ApiResult.ok(Map.of("status", bool, "message", str))}：data 恒 2 键。
 * **时间冲突也走成功信封**：status=false、message=冲突 HTML 文案（重复申请/已开通分节，含 <br /> 与日期时间段）。
 */
@Schema(name = "CompanysDataPassApplySuccessEnvelope")
public class CompanysDataPassApplySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "申请结果（恒 {status,message} 两键；冲突时 status=false + HTML 文案）")
	public CompanysDataPassApplyDataDoc data;

	@Schema(name = "CompanysDataPassApplyData")
	public static class CompanysDataPassApplyDataDoc {

		@Schema(description = "申请是否受理（true 已插入待审批；false 时间冲突未插入）", example = "true")
		public Boolean status;

		@Schema(
				description = "结果文案（成功恒空串；冲突为 HTML：「申请权限开通时间重复…」/「该时间段权限已开通…」+ 重复日期与时间段明细）",
				example = "")
		public String message;
	}
}