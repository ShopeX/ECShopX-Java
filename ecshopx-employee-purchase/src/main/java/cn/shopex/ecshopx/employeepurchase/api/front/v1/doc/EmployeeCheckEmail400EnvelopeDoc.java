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
 * 仅 OpenAPI 文档；邮箱格式失败（HTTP 200 嵌入 400，BadRequestException(请填写正确的邮箱) → DINGO_400；email 无 @）。复用 EmployeeAuthEmail400Data 形态。
 */
@Schema(name = "EmployeeCheckEmail400Envelope")
public class EmployeeCheckEmail400EnvelopeDoc {

	@Schema(description = "错误 data（嵌入 400）")
	public EmployeeAuthEmail400DataDoc data;
}
