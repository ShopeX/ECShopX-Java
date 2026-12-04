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
 * 仅 OpenAPI 文档；删除报名活动成功信封（标准 ApiResult）。data 双形态：
 * 删除成功 → {status:true}；activity_id 缺失/宽松假值/解析后≤0 → **[]（空数组，无操作亦算成功）**。
 * 副作用（@Transactional）：租户校验 selectCount(activity_id+company_id) 后 DELETE registration_activity 单行；
 * **不删除多语言表与 rel_shop 关联行**；外键约束冲突（DataIntegrityViolationException）→ 422「无法删除该活动」。
 * POST 触发 @ShopLog。@Activated(routeAlias="selfhelp.registrationActivity.delete")。
 */
@Schema(name = "SelfserviceRegistrationActivityDeleteSuccessEnvelope")
public class SelfserviceRegistrationActivityDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除成功恒 1 键 {status:true}；activity_id 缺失/假值/≤0 → []（空数组）",
			oneOf = {SelfserviceRegistrationActivityDeleteSuccessDataDoc.class, java.util.List.class})
	public Object data;
}
