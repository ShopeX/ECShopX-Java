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


package cn.shopex.ecshopx.employeepurchase.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 内购选中态成功信封（标准 ApiResult）。EmployeePurchaseCartCheckStatusService：五元组定位行（LIMIT 1），不存在或当前态==目标态 → 0；否则 UPDATE is_checked 返回行数。
 */
@Schema(name = "EmployeeCartCheckStatusSuccessEnvelope")
public class EmployeeCartCheckStatusSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新结果 data（恒 1 键）")
	public EmployeeCartCheckStatusData data;

	@Schema(name = "EmployeeCartCheckStatusData", description = "更新结果（status=受影响行数；行不存在/状态一致 → 0）")
	public static class EmployeeCartCheckStatusData {

		@Schema(description = "受影响行数（0=行不存在或状态已一致；1=已更新）", example = "1")
		public Integer status;
	}
}
