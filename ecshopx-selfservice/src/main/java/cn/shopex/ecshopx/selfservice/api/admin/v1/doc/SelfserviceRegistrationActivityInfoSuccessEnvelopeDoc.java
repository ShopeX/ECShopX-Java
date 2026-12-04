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
 * 仅 OpenAPI 文档；获取报名活动详情成功信封（标准 ApiResult）。data 三形态：
 * 详情对象（34 键 + 条件键 member_level_list）；activity_id 解析为 0 → {enterprise_list:[],distributor_list:[]}；
 * 活动不存在/跨租户（ECX-10916）→ []。只读，无写库/异步/第三方副作用。
 * @Activated(routeAlias="selfhelp.registrationActivity.info")。
 */
@Schema(name = "SelfserviceRegistrationActivityInfoSuccessEnvelope")
public class SelfserviceRegistrationActivityInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "详情对象 / 空信息对象（id=0）/ []（不存在或跨租户）",
			oneOf = {SelfserviceRegistrationActivityInfoDetailDoc.class, SelfserviceRegistrationActivityInfoEmptyDoc.class, java.util.List.class})
	public Object data;
}
