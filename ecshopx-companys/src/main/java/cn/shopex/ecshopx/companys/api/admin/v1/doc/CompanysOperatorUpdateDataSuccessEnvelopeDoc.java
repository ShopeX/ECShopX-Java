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
 * 仅 OpenAPI 文档；更改用户名和头像成功信封，对应
 * {@code ApiResult.ok(Map.of("status", OperatorsCommandService.updateOperator(...)))}：data 恒 1 键 status。
 * status 为 UPDATE 后重读账号行经 {@code OperatorResponseAssembler.toStatusMap} 的恒 25 键
 * （与修改账号状态同形，复用 CompanysOperatorChangeStatusRow）。
 */
@Schema(name = "CompanysOperatorUpdateDataSuccessEnvelope")
public class CompanysOperatorUpdateDataSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新结果（恒 1 键 status）")
	public CompanysOperatorUpdateDataDataDoc data;

	@Schema(name = "CompanysOperatorUpdateDataData")
	public static class CompanysOperatorUpdateDataDataDoc {

		@Schema(description = "更新后的账号行（恒 25 键，CompanysOperatorChangeStatusRow）")
		public CompanysOperatorChangeStatusSuccessEnvelopeDoc.CompanysOperatorChangeStatusRowDoc status;
	}
}