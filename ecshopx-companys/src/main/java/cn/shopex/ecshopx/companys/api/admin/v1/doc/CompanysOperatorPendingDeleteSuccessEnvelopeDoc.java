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
 * 仅 OpenAPI 文档；管理员挂单数据删除成功信封，对应
 * {@code ApiResult.ok(OperatorPendingOrderService.deletePendingByFilter(...))}：data 恒 1 键 status=true。
 * DELETE 命中 0 行（含 -1 占位）亦返回 true，无失败分支。
 */
@Schema(name = "CompanysOperatorPendingDeleteSuccessEnvelope")
public class CompanysOperatorPendingDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果（恒 1 键，CompanysOperatorPendingDeleteData）")
	public CompanysOperatorPendingDeleteDataDoc data;

	@Schema(name = "CompanysOperatorPendingDeleteData")
	public static class CompanysOperatorPendingDeleteDataDoc {

		@Schema(description = "删除是否成功，固定 true（命中 0 行亦返回 true）", example = "true")
		public Boolean status;
	}
}