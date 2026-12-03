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
 * 仅 OpenAPI 文档；设置青龙编码成功信封（**标准 ApiResult**，{@code ApiResult.ok(Map.of("status",true))}，
 * CompanyRelLogisticsController.setQinglongcode:517）。data 恒 1 键 status（boolean，固定 true）。
 * 证据：{@code KdniaoQinglongSettingAdminService.setQinglongcode}（:40-63）校验通过后写 Redis
 * （key=kdniaoQingLongSetting:sha1(companyId)，value=trim 后编码）；无 DB 写/异步/第三方调用。
 * @Activated(routeAlias="company.logistics.qinglongcode")。
 */
@Schema(name = "OrdersCompanyLogisticsQinglongcodeSetSuccessEnvelope")
public class OrdersCompanyLogisticsQinglongcodeSetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "设置结果（恒 1 键）")
	public OrdersCompanyLogisticsQinglongcodeSetDataDoc data;

	@Schema(name = "OrdersCompanyLogisticsQinglongcodeSetData")
	public static class OrdersCompanyLogisticsQinglongcodeSetDataDoc {

		@Schema(description = "设置成功标记，固定 true", example = "true")
		public Boolean status;
	}
}