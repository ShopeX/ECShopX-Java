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
 * 仅 OpenAPI 文档；免登录企业列表成功信封（标准 ApiResult）。方法级 @FrontNoAuth 公开（security=[]）；company_id 来自拦截器匿名解析（appid/authorizer-appid）。
 * 过滤：company_id + disabled=false + 可选 enterprise_sn 精确 / enterprise_id>0 精确；sort ASC, created DESC 分页。只读。
 */
@Schema(name = "EmployeeEnterpriseListSuccessEnvelope")
public class EmployeeEnterpriseListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表 data（2 固定键）")
	public EmployeeEnterpriseListData data;

	@Schema(name = "EmployeeEnterpriseListData", description = "企业分页列表（total_count/list）")
	public static class EmployeeEnterpriseListData {

		@Schema(description = "命中总数（分页 COUNT）", example = "1")
		public Long total_count;

		@Schema(description = "企业行列表（15 键行；无命中 []）")
		public java.util.List<EmployeeEnterpriseListRowDoc> list;
	}
}
