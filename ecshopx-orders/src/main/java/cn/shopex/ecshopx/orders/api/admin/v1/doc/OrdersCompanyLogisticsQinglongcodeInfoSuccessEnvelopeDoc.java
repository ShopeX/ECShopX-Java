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
 * 仅 OpenAPI 文档；青龙编码查询成功信封（**标准 ApiResult**，{@code ApiResult.ok(Map.of("qinglong_code",code))}，
 * CompanyRelLogisticsController.getQinglongcode）。data 恒 1 键 qinglong_code（字符串）。
 * 证据：{@code KdniaoQinglongSettingAdminService.getQinglongcode}（:65-69）从 Redis（key=kdniaoQingLongSetting:sha1(companyId)）读取，
 * 未设置（null）→ 空串。无显式入参（company_id 由 JWT 注入）。本方法无 BadRequest/Resource 路径（无 422 形态）。
 * 副作用：只读 Redis。@Activated(routeAlias="company.logistics.qinglongcode.info")。
 */
@Schema(name = "OrdersCompanyLogisticsQinglongcodeInfoSuccessEnvelope")
public class OrdersCompanyLogisticsQinglongcodeInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "青龙编码结果（恒 1 键）")
	public OrdersCompanyLogisticsQinglongcodeInfoDataDoc data;

	@Schema(name = "OrdersCompanyLogisticsQinglongcodeInfoData")
	public static class OrdersCompanyLogisticsQinglongcodeInfoDataDoc {

		@Schema(description = "青龙物流编码（未设置 → 空串）", example = "")
		public String qinglong_code;
	}
}