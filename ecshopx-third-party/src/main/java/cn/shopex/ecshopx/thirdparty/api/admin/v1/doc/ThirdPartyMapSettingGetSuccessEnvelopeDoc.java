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
 * 仅 OpenAPI 文档；获取第三方地图配置成功信封（**裸 {data:{total_count,list}}，无 code/msg**）。
 * **GET 可能有写副作用**：公司无配置且无默认行、平台 amap key/secret 齐备时 INSERT amap 默认行。
 * @Activated(routeAlias="third.map.setting.get")；类级 @ShopLog。
 */
@Schema(name = "ThirdPartyMapSettingGetSuccessEnvelope")
public class ThirdPartyMapSettingGetSuccessEnvelopeDoc {

	@Schema(description = "分页形状结果（恒 2 键）")
	public ThirdPartyMapSettingGetDataDoc data;
}
