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


package cn.shopex.ecshopx.wsugc.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取积分设置成功信封（标准 ApiResult）。
 * data 多态：无行 → []；命中 → 键值 Map（固定可证键见 WsugcPointSettingGetData；点号键名原样）。
 * 只读 setting 表（company_id+type，id 倒序）；GET 不触发类级 @ShopLog。
 * @Activated(routeAlias="ugc.setting.point.getSetting")；类级 DINGO/DINGO_422（unauthorized 未开）。
 */
@Schema(name = "WsugcPointSettingGetSuccessEnvelope")
public class WsugcPointSettingGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "无行 → []；命中 → 键值 Map（键见 WsugcPointSettingGetData，点号键名原样）")
	public Object data;
}
