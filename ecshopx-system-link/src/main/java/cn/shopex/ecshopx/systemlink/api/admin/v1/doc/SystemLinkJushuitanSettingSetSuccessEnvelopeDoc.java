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
 * 仅 OpenAPI 文档；聚水潭配置保存成功信封（**非 ApiResult：控制器直接返回 {"data":{"status":true}}，无 code/msg 键**）。
 * 副作用：**Redis SET JushuitanSetting:{sha1(company_id)}**（is_open/shop_id 覆盖，旧缓存其余键保留；无过期时间）。
 * POST 触发 @ShopLog。@Activated(routeAlias="third.jushuitan.setting.set")。
 */
@Schema(name = "SystemLinkJushuitanSettingSetSuccessEnvelope")
public class SystemLinkJushuitanSettingSetSuccessEnvelopeDoc {

	@Schema(description = "结果（恒 1 键）")
	public SystemLinkJushuitanSettingSetSuccessDataDoc data;
}
