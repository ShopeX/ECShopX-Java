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
 * 仅 OpenAPI 文档；邮箱验证码发送 data（恒 1 键 status Boolean=SMTP 发送结果；发送异常被 gateway 捕获 → false 仍 HTTP 200）。
 */
@Schema(name = "EmployeeEmailVcodeData")
public class EmployeeEmailVcodeDataDoc {

	@Schema(description = "发送结果（SMTP 成功 true；异常 false）", example = "true")
	public Boolean status;
}
