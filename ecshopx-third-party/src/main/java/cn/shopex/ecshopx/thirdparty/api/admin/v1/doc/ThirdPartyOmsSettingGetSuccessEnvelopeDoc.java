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
 * 仅 OpenAPI 文档；获取 OMS 对接配置成功信封（**裸 {data:...}，无 code/msg**）。只读 Redis OmsSettingReidsId:{sha1(companyId)}。
 * data 形态：命中 JSON → 原样透传（对象/数组/标量均可）；键缺失/空串/「0」→ []；非法 JSON → null。
 * @Activated(routeAlias="third.oms.setting.get")；类级 @ShopLog。
 */
@Schema(name = "ThirdPartyOmsSettingGetSuccessEnvelope")
public class ThirdPartyOmsSettingGetSuccessEnvelopeDoc {

	@Schema(description = "配置（任意 JSON 透传；已证消费键见 ThirdPartyOmsSettingRow；未配置 []；非法 JSON null）",
			nullable = true,
			oneOf = {ThirdPartyOmsSettingRowDoc.class, java.util.List.class})
	public Object data;
}
