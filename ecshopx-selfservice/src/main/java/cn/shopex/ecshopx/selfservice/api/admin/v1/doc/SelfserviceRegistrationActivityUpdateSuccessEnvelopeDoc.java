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
 * 仅 OpenAPI 文档；更新报名活动成功信封（标准 ApiResult）。data=更新后实体恒 31 键（复用创建行 schema；updated=now，created 保留原值）。
 * 副作用（@Transactional）：UPDATE registration_activity + 多语言写表（**仅请求提供的 9 文本字段**，UPDATE 无行则 INSERT；
 * **UPDATE 语句 WHERE 不含 company_id（实现如此）**）+ rel_shop 差量重建 + 按 is_sms_notice 开关短信模板 registration_result_notice。
 * PUT 触发 @ShopLog。@Activated(routeAlias="selfhelp.registrationActivity.edit")。
 */
@Schema(name = "SelfserviceRegistrationActivityUpdateSuccessEnvelope")
public class SelfserviceRegistrationActivityUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后行（恒 31 键，形状与创建响应一致）")
	public SelfserviceRegistrationActivityCreateRowDoc data;
}
