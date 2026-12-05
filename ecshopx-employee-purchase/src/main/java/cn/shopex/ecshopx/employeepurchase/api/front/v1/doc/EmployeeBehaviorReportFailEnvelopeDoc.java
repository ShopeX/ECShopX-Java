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
 * 仅 OpenAPI 文档；口令行为上报业务失败信封（HTTP 200 嵌入 422；behavior_type 须为 scan 或 passphrase_verify / 公司ID必填 / 口令必填 / 活动不存在 / 企业不参与该活动）。
 */
@Schema(name = "EmployeeBehaviorReportFailEnvelope")
public class EmployeeBehaviorReportFailEnvelopeDoc {

	@Schema(description = "失败 data（嵌入 422）")
	public EmployeeActivityBizFailDataDoc data;
}
