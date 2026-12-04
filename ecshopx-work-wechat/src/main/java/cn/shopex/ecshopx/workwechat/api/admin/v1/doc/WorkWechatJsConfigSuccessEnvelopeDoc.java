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


package cn.shopex.ecshopx.workwechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；JsSDK 成功信封（标准 ApiResult）。
 * 副作用：企微 gettoken + get_jsapi_ticket（ticket Redis 缓存 7000 秒，键 sha1(corpid|agentId)）；无 DB 写。
 * @Activated(routeAlias="workwechat.distributor.js.config")；POST 触发类级 @ShopLog；类级 DINGO/DINGO_422/unauthorized=true。
 */
@Schema(name = "WorkWechatJsConfigSuccessEnvelope")
public class WorkWechatJsConfigSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "wx.config 参数（恒 9 键）")
	public WorkWechatJsConfigDataDoc data;
}
