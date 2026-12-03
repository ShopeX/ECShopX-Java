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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；创建公司物流成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * CompanyRelLogisticsController.createCompanyLogistics:109）。data 恒 8 键。
 * 证据：{@code CompanyRelLogisticsAdminCreateService.createCompanyLogistics}（:72-81）INSERT company_rel_logistics 后回填：
 * id（自增）/corp_id/company_id（int）/corp_code/kuaidi_code/corp_name/distributor_id/supplier_id（supplier 会话=operator_id 否则 0）。
 * 失败（均嵌入 422）：company_id 无效 / 物流公司id必填 / 物流公司简称必填 / 快递鸟代码必填 / 快递100代码必填 / distributor_id 格式错误。
 * 副作用（@Transactional）：INSERT company_rel_logistics。@Activated(routeAlias="company.logistics.create")。
 */
@Schema(name = "OrdersCompanyLogisticsCreateSuccessEnvelope")
public class OrdersCompanyLogisticsCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新建公司物流关联（恒 8 键）")
	public OrdersCompanyLogisticsCreateDataDoc data;

	@Schema(name = "OrdersCompanyLogisticsCreateData")
	public static class OrdersCompanyLogisticsCreateDataDoc {

		@Schema(description = "关联主键 ID（自增回填）", example = "1")
		public Integer id;

		@Schema(description = "物流公司 ID", example = "1")
		public Integer corp_id;

		@Schema(description = "公司 ID（int）", example = "1")
		public Integer company_id;

		@Schema(description = "快递鸟代码", example = "SF")
		public String corp_code;

		@Schema(description = "快递100代码", example = "shunfeng")
		public String kuaidi_code;

		@Schema(description = "物流公司简称", example = "顺丰")
		public String corp_name;

		@Schema(description = "分销商/门店 ID（缺省 0）", example = "0")
		public Long distributor_id;

		@Schema(description = "供应商 ID（supplier 会话=operator_id，否则 0）", example = "0")
		public Long supplier_id;
	}
}