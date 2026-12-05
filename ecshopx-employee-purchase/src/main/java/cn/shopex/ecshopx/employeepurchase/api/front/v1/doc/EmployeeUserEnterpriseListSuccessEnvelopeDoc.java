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
 * 仅 OpenAPI 文档；用户企业列表成功信封（标准 ApiResult，**data 为行数组**非分页对象；无匹配 → []）。
 * 过滤：disabled query 0/1 生效（空串/0/非数字忽略）；distributor_id>0 两表等值；activity_id>0 → activity_enterprises 企业白名单（无行 → []）。只读。
 */
@Schema(name = "EmployeeUserEnterpriseListSuccessEnvelope")
public class EmployeeUserEnterpriseListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@io.swagger.v3.oas.annotations.media.ArraySchema(schema = @Schema(implementation = EmployeeUserEnterpriseRowDoc.class))
	public java.util.List<Object> data;
}
