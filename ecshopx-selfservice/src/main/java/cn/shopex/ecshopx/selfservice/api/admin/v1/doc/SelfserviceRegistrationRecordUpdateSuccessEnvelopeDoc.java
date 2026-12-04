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
 * 仅 OpenAPI 文档；更新报名记录成功信封（标准 ApiResult）。
 * 副作用：UPDATE selfservice_registration_record（updated=now；remark 提供时一并更新；**方法无 @Transactional**）
 * + remark 提供时写多语言表（请求语言分表，COUNT 后 UPDATE/INSERT）。POST 触发 @ShopLog；@DataPass 审计。
 * @Activated(routeAlias="selfhelp.registrationRecord.update")。
 */
@Schema(name = "SelfserviceRegistrationRecordUpdateSuccessEnvelope")
public class SelfserviceRegistrationRecordUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 2 键）")
	public SelfserviceRegistrationRecordUpdateSuccessDataDoc data;
}
