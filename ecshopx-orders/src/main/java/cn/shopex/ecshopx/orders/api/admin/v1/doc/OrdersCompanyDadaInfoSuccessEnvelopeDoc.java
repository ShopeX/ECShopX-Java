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
 * 仅 OpenAPI 文档；达达同城配信息成功信封（**标准 ApiResult**，{@code ResponseEntity.ok(ApiResult.ok(data))}，
 * CompanyRelDadaController.getCompanyRelDadaInfo:258）。data 见 OrdersCompanyDadaInfoData（15 条件行键 + city_list/business_list 恒在 + error_message 条件键）。
 * **只读**：无 DB 写；副作用为 Redis 读/条件写（dada_city_list TTL 86400s）与条件第三方达达城市列表 API；GET 不触发 @ShopLog 操作员日志。
 * 城市列表链路异常**不产生失败响应**——catch 降级为成功信封（city_list=[]、is_open="0"、error_message）。
 * 本端点无 BadRequestException/ResourceException 逃逸路径 → 无嵌入 422；失败仅 @Activated(company.dada.info)（HTTP 200 嵌入 500）、
 * 真实 401（拦截器 Dingo / UnauthorizedException 包装 401001）、真实 403（拦截器）、真实 500（未捕获异常）。
 */
@Schema(name = "OrdersCompanyDadaInfoSuccessEnvelope")
public class OrdersCompanyDadaInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "达达同城配信息（行键条件 + 城市/类目字典恒在）")
	public OrdersCompanyDadaInfoDataDoc data;
}