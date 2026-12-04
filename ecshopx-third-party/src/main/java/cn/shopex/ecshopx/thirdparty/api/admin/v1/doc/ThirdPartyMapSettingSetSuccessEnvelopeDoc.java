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
 * 仅 OpenAPI 文档；更新第三方地图配置成功信封（**裸 {data:...}，无 code/msg**）。data 两形态：
 * 正常 → 更新/新增后行（toColumnMap 恒 8 键）；**事务内非 Resource 异常 → 回滚且 data=[]（仍 HTTP 200）**。
 * @Activated(routeAlias="third.map.setting.set")；POST 触发类级 @ShopLog。
 */
@Schema(name = "ThirdPartyMapSettingSetSuccessEnvelope")
public class ThirdPartyMapSettingSetSuccessEnvelopeDoc {

	@Schema(description = "更新后行（恒 8 键）或 []（内部异常回滚）",
			oneOf = {ThirdPartyMapSettingRowDoc.class, java.util.List.class})
	public Object data;
}
