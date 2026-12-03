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
 * 仅 OpenAPI 文档；闪送配置信息成功信封（**标准 ApiResult**，{@code ResponseEntity.ok(ApiResult.ok(data))}，
 * CompanyRelShansongController.getInfo:70-76）。data 见 OrdersCompanyShansongInfoData
 * （行存在时 10 行键 + business_list；行不存在时仅 business_list）。
 * **只读**：SELECT company_rel_shansong LIMIT 1（CompanyRelShansongAdminSaveService.getInfo:115-127）；
 * 无 DB 写/异步/第三方调用。
 * 本端点无 BadRequestException/ResourceException 逃逸路径 → 无嵌入 422；失败仅 @Activated(company.shansong.info.get)
 * （HTTP 200 嵌入 500）、真实 401（拦截器 Dingo / UnauthorizedException 包装 401001）、真实 403（拦截器）、真实 500（未捕获异常）。
 */
@Schema(name = "OrdersCompanyShansongInfoSuccessEnvelope")
public class OrdersCompanyShansongInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "闪送配置信息（行键条件 + 类目字典恒在）")
	public OrdersCompanyShansongInfoDataDoc data;
}