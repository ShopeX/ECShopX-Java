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
 * 仅 OpenAPI 文档；批量变更POS账号状态业务失败信封（HTTP 仍 200）。
 * 证据：{@code PosStoreAccountStatusService.batch}（:50-93）：
 * action 非法/缺失 → 「状态无效」；ids 缺失/空/全无效 → 「请选择账号」；
 * 全 skipped（success 与 failed 均空）→ 「无可操作账号」。均 BadRequest 缺省 422。
 * 注意：逐 id 越权/离职不在此信封——越权进成功信封 failed 列表，离职进 skipped。
 */
@Schema(
		name = "CompanysPosAccountBatchStatusBizFailEnvelope",
		description = "批量变更POS账号状态业务失败（HTTP 200，data.status_code=422）")
public class CompanysPosAccountBatchStatusBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public CompanysPosAccountBatchStatusBizFailDataDoc data;

	@Schema(name = "CompanysPosAccountBatchStatusBizFailData")
	public static class CompanysPosAccountBatchStatusBizFailDataDoc {

		@Schema(description = "错误文案：状态无效 / 请选择账号 / 无可操作账号", example = "请选择账号")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}