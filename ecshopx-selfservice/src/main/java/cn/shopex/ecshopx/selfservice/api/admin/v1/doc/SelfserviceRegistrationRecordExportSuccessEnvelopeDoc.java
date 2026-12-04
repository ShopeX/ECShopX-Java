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


package cn.shopex.ecshopx.selfservice.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；导出报名记录成功信封（**非 ApiResult：控制器直接返回 {"status":true}，无 code/msg/data 包装**）。
 * 副作用：校验通过后 **ASYNC Redis slow 队列 job:14:EspierBundle\\Jobs\\ExportFileJob**；
 * payload：type=selform_registration_record/company_id/operator_id（JWT，缺省 0）/supplier_id（operator_type=supplier 时=operator_id，否则 0）/
 * activity_id/mobile（提供时）/start_time+end_time（成对提供时）/datapass_block（原样字符串）/locale_language_tag。结果见导出记录。
 * @DataPass 审计；@Activated(routeAlias="selfhelp.registrationRecord.export")。
 */
@Schema(name = "SelfserviceRegistrationRecordExportSuccessEnvelope")
public class SelfserviceRegistrationRecordExportSuccessEnvelopeDoc {

	@Schema(description = "任务已受理，恒 true", example = "true")
	public Boolean status;
}
