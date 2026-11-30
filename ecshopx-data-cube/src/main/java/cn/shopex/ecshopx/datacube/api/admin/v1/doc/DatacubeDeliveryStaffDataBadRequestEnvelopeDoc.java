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

package cn.shopex.ecshopx.datacube.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；BadRequestException 平铺信封（**真实 HTTP 400**）。
 * 类级 @DingoResponse badRequest 缺省 NONE → {@code GlobalExceptionHandler.handleBadRequest} 走
 * {@code ResponseEntity.status(400).body(ApiResult.fail(400, message))}，NON_NULL data 省略。
 * 文案来源：pageSize 负数 →「pageSize 非法」（DeliveryStaffDataController.resolvePageSize:233）；
 * month/day 格式无效 →「非法日期参数」（AdminDeliveryStaffDataExportParamBuilder:141/152）；
 * company_id ≤0 →「参数company_id错误」（AdminDeliveryStaffDataListService:73）。
 * 区别于 year 非数值的类型不匹配（CompanysParamTypeMismatchEnvelope，参数类型错误: year）。
 */
@Schema(name = "DatacubeDeliveryStaffDataBadRequestEnvelope")
public class DatacubeDeliveryStaffDataBadRequestEnvelopeDoc {

	@Schema(description = "业务码，固定 400", example = "400")
	public Integer code;

	@Schema(description = "错误文案：pageSize 非法 / 非法日期参数 / 参数company_id错误", example = "非法日期参数")
	public String msg;
}