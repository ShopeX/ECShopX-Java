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
 * 仅 OpenAPI 文档；员工认证业务失败 data（HTTP 200 嵌入 422，ResourceException → DINGO，无 code 键）。文案：企业ID必填 / 认证方式必填 / 员工ID必填 / 邮箱必填 / 手机号必填（controller 校验）/ 企业不存在（auth_type 不匹配）/ 已经是该企业员工，不需要重复绑定 / 企业员工验证失败（employee_id 非法或行无）/ 企业员工已绑定其他用户 / 其余运行时异常 message 透传。
 */
@Schema(name = "EmployeeAuthBizFailData")
public class EmployeeAuthBizFailDataDoc {

	@Schema(description = "错误文案", example = "企业不存在")
	public String message;

	@Schema(description = "嵌入状态码，固定 422", example = "422")
	public Integer status_code;
}
