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
import java.util.List;

/**
 * 仅 OpenAPI 文档；批量变更POS账号状态成功信封，对应
 * {@code ApiResult.ok(PosStoreAccountStatusService.batch(...))}（:50-93）：
 * data 恒 3 键 success/skipped/failed（**部分失败仍走成功信封**）。
 * 逐 id 处理：越权（ForbiddenException）→ failed[{id,reason}]；
 * 同状态 → skipped；离职 → 非离职（BadRequest 含「离职」）→ skipped；
 * 其他 BadRequest → failed。三列表全空 → 422 请选择账号；
 * success 与 failed 均空（全 skipped）→ 422 无可操作账号。
 * 副作用：入选账号 status/updated 逐行更新。
 */
@Schema(name = "CompanysPosAccountBatchStatusSuccessEnvelope")
public class CompanysPosAccountBatchStatusSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "批量结果（恒 3 键；部分失败仍为成功信封）")
	public CompanysPosAccountBatchStatusDataDoc data;

	@Schema(name = "CompanysPosAccountBatchStatusData")
	public static class CompanysPosAccountBatchStatusDataDoc {

		@Schema(description = "变更成功的账号 id 列表", example = "[1,2]")
		public List<Long> success;

		@Schema(description = "跳过的账号 id 列表（同状态幂等 / 离职账号不可恢复）", example = "[3]")
		public List<Long> skipped;

		@Schema(description = "失败的账号列表（越权等逐 id 原因）")
		public List<CompanysPosAccountBatchStatusFailedRowDoc> failed;
	}

	@Schema(name = "CompanysPosAccountBatchStatusFailedRow")
	public static class CompanysPosAccountBatchStatusFailedRowDoc {

		@Schema(description = "账号 id", example = "4")
		public Long id;

		@Schema(description = "失败原因（如：无访问权限；null 归「失败」）", example = "无访问权限")
		public String reason;
	}
}