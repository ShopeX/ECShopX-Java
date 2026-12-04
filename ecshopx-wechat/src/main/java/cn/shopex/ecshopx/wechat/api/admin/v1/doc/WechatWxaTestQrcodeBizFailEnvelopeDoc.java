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
 * 仅 OpenAPI 文档；体验二维码参数/微信失败信封（HTTP 仍 200）：
 * BadRequestException / ResourceException（无嵌入码）→ 方法级 DINGO/DINGO_422 {"data":{message,status_code:422}}（无 code 键）。
 * 注意：本端点微信 WxErrorException 走 toResource → 嵌入 422（**不映射真实 401**，与 datacube 系不同）。
 */
@Schema(name = "WechatWxaTestQrcodeBizFailEnvelope")
public class WechatWxaTestQrcodeBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public WechatWxaTestQrcodeBizFailDataDoc data;
}
