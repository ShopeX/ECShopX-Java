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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 Js支付配置业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 唯一可证文案（OfficialAccountDistributorJsSdkService.fetchMpJsapiTicket）：微信接口调用失败
 * （getJsapiTicket 抛 WxErrorException/返回空白/其他异常）。
 * **嵌入 400**：当前账号未绑定公众号或小程序，请先授权绑定（OpenPlatformWoaFacade，见 Param400 信封）。
 */
@Schema(
		name = "OrdersFrontJsPayConfigBizFailEnvelope",
		description = "Js支付配置业务失败信封（HTTP 200，data.status_code=422）")
public class OrdersFrontJsPayConfigBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontJsPayConfigBizFailDataDoc data;

	@Schema(name = "OrdersFrontJsPayConfigBizFailData")
	public static class OrdersFrontJsPayConfigBizFailDataDoc {

		@Schema(description = "错误文案，固定 微信接口调用失败", example = "微信接口调用失败")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}