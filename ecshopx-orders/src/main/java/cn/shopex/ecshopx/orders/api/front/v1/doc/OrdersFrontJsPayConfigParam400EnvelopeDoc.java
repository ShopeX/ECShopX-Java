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
 * 仅 OpenAPI 文档；H5 Js支付配置参数失败信封（**HTTP 仍 200**，orders front DINGO_400：
 * BadRequestException → {"data":{message,status_code:400}}，无 code/msg/errors 键）。
 * 唯一可达文案（OpenPlatformWoaFacade.getWoaAppForWxappOrderJsPay / buildWxappOrderJsPayConfig 二次校验）：
 * 当前账号未绑定公众号或小程序，请先授权绑定（公司未授权公众号 appid）。
 * （同方法「当前页面companyId必填」分支不可达：控制器已保证 company_id>0。）
 */
@Schema(
		name = "OrdersFrontJsPayConfigParam400Envelope",
		description = "Js支付配置参数失败信封（HTTP 200，data.status_code=400）")
public class OrdersFrontJsPayConfigParam400EnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontJsPayConfigParam400DataDoc data;

	@Schema(name = "OrdersFrontJsPayConfigParam400Data")
	public static class OrdersFrontJsPayConfigParam400DataDoc {

		@Schema(description = "错误文案，固定 当前账号未绑定公众号或小程序，请先授权绑定", example = "当前账号未绑定公众号或小程序，请先授权绑定")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}