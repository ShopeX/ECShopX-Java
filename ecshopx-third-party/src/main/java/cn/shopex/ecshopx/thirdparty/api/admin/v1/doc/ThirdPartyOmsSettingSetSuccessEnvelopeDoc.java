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
 * 仅 OpenAPI 文档；OMS 对接配置保存成功信封（**裸 {data:{status:true}}，无 code/msg**）。
 * 副作用：Redis SET OmsSettingReidsId:{sha1(companyId)}（config 归一化文本，无 TTL，无 DB 写入）。
 * @Activated(routeAlias="third.oms.setting.set")；POST 触发类级 @ShopLog；produces=application/json。
 */
@Schema(name = "ThirdPartyOmsSettingSetSuccessEnvelope")
public class ThirdPartyOmsSettingSetSuccessEnvelopeDoc {

	@Schema(description = "结果（恒 1 键）")
	public ThirdPartyOmsSettingSetDataDoc data;
}
