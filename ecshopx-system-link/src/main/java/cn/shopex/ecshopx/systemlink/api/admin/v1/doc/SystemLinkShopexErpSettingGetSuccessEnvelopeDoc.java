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


package cn.shopex.ecshopx.systemlink.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取 shopexerp 配置成功信封（**非 ApiResult：控制器直接返回 {"data":{...}}，无 code/msg 键**）。
 * **data 可为 null**（缓存 JSON 解析失败时）。只读 Redis，无写副作用。
 * mapping.name「获取shopexerp配置信息保存」为历史命名（实际为获取）。
 * @Activated(routeAlias="third.shopexerp.setting.get")；类级 @ShopLog。
 */
@Schema(name = "SystemLinkShopexErpSettingGetSuccessEnvelope")
public class SystemLinkShopexErpSettingGetSuccessEnvelopeDoc {

	@Schema(description = "配置（保存端恒 5 键；无缓存默认 2 键；**解析失败 → null**", nullable = true)
	public SystemLinkShopexErpSettingGetDataDoc data;
}
