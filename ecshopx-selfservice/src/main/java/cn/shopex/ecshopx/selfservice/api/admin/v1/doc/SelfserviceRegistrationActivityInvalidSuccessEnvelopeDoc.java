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
 * 仅 OpenAPI 文档；过期报名活动（作废）成功信封（标准 ApiResult）。data 双形态：
 * {status:影响行数} 或 **[]（activity_id 缺失/空白/非严格整数/≤0 → 无操作仍成功）**。
 * 副作用：UPDATE registration_activity **仅 set end_time = now-3600（提前一小时过期）**，不改 updated/其他字段；
 * 租户校验（ECX-10926）selectOne(activity_id+company_id) 不通过 → 422「无权访问该报名活动」。
 * 方法名 restoreData 为历史命名，实际语义是作废。POST 触发 @ShopLog。@Activated(routeAlias="selfhelp.registrationActivity.invalid")。
 */
@Schema(name = "SelfserviceRegistrationActivityInvalidSuccessEnvelope")
public class SelfserviceRegistrationActivityInvalidSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "{status:影响行数}；activity_id 缺失/非法/≤0 → []（空数组）",
			oneOf = {SelfserviceRegistrationActivityInvalidSuccessDataDoc.class, java.util.List.class})
	public Object data;
}
