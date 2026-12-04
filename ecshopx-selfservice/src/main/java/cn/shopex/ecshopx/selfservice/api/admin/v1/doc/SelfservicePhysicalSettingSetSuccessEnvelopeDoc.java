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
 * 仅 OpenAPI 文档；配置体测表单成功信封（标准 ApiResult）。
 * 副作用：**Redis SET settingPhysical:{company_id} = {temp_id,status} JSON（无过期时间，覆盖写）**；
 * **先写缓存后校验模板**——status 真值且 temp_id≠0 但模板不存在时抛 422，**缓存已写入不回滚（实现如此）**。
 * POST 触发 @ShopLog。@Activated(routeAlias="selfhelp.setting.physical.set")。
 */
@Schema(name = "SelfservicePhysicalSettingSetSuccessEnvelope")
public class SelfservicePhysicalSettingSetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "配置结果（恒 2 键 + 条件键 temp_name）")
	public SelfservicePhysicalSettingSetDataDoc data;
}
