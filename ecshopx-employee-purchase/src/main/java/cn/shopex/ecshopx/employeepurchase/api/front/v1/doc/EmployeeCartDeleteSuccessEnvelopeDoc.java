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
 * 仅 OpenAPI 文档；H5 内购购物车删除成功信封（标准 ApiResult）。delCartData → EmployeePurchaseCartDeleteService.deleteByFilter
 * （DELETE employee_purchase_cart，company_id+user_id+enterprise_id+activity_id 等值，cart_id/item_id 可选等值）；data 恒 {status:true}。
 */
@Schema(name = "EmployeeCartDeleteSuccessEnvelope")
public class EmployeeCartDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果 data（恒 1 键）")
	public EmployeeCartDeleteData data;

	@Schema(name = "EmployeeCartDeleteData", description = "删除结果（恒 status=true，无匹配行也返回 true，幂等）")
	public static class EmployeeCartDeleteData {

		@Schema(description = "恒 true（Boolean.TRUE）", example = "true")
		public Boolean status;
	}
}
