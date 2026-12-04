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
 * 仅 OpenAPI 文档；获取聚水潭配置成功信封（**非 ApiResult：控制器直接返回 {"data":{...}}，无 code/msg 键**）。
 * 只读 Redis + 配置项，无写副作用。mapping.name「获取聚水潭配置信息保存」为历史命名（实际为获取）。
 * @Activated(routeAlias="third.jushuitan.setting.get")；类级 @ShopLog。
 */
@Schema(name = "SystemLinkJushuitanSettingGetSuccessEnvelope")
public class SystemLinkJushuitanSettingGetSuccessEnvelopeDoc {

	@Schema(description = "配置视图（is_open 恒有 + oauth_url/shop_callback_url 恒追加 + 缓存透传键）")
	public SystemLinkJushuitanSettingGetDataDoc data;
}
