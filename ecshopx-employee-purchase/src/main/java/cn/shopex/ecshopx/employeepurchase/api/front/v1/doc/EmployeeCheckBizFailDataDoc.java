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
 * 仅 OpenAPI 文档；员工校验业务失败 data（HTTP 200 嵌入 422，ResourceException → DINGO，无 code 键）。文案：验证方式必填（controller）/ 请选择正确的验证方式 / 手机号必填 / 账号必填 / 密码必填 / 邮箱必填 / 验证码必填 / 验证码错误 / 未关联企业信息，请确认后再操作（活动企业空/无命中/邮箱后缀无企业）。
 */
@Schema(name = "EmployeeCheckBizFailData")
public class EmployeeCheckBizFailDataDoc {

	@Schema(description = "错误文案", example = "未关联企业信息，请确认后再操作")
	public String message;

	@Schema(description = "嵌入状态码，固定 422", example = "422")
	public Integer status_code;
}
