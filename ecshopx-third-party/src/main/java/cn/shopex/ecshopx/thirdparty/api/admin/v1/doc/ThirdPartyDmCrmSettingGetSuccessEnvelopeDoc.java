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


package cn.shopex.ecshopx.thirdparty.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取达摩 CRM 配置成功信封（**裸 {data:...}，无 code/msg**）。只读 Redis，无写副作用。
 * data 三形态：已配置恒 7 键 / 未配置仅 {is_open:false} / 存储非法 JSON → null。
 * @Activated(routeAlias="third.dmcrm.setting.get")；类级 @ShopLog。mapping.name 历史误名「获取达摩CRM配置信息保存」，实为查询。
 */
@Schema(name = "ThirdPartyDmCrmSettingGetSuccessEnvelope")
public class ThirdPartyDmCrmSettingGetSuccessEnvelopeDoc {

	@Schema(description = "配置（已配置恒 7 键；未配置仅 is_open=false；非法 JSON → null）",
			nullable = true)
	public ThirdPartyDmCrmSettingRowDoc data;
}
