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


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；开通开放平台并绑定小程序成功信封（标准 ApiResult）。
 * 副作用链：appid（JWT authorizer_appid → 回退本公司已绑定小程序）→ 微信 open/get 查已有 open_appid（异常静默）→ 无则 open/create；
 * 遍历本公司已绑定小程序（**verify_type_info 非 null 且非 -1 才处理**）：已绑同 open_appid 跳过；异 open_appid 先 open/unbind 再 open/bind。
 * @Activated(routeAlias="wechat.user.open")；POST 触发类级 @ShopLog；produces=application/json。
 */
@Schema(name = "WechatOpenCreateSuccessEnvelope")
public class WechatOpenCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public WechatOpenCreateDataDoc data;
}
