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
 * 仅 OpenAPI 文档；H5 上传线下付款凭证参数失败信封（**HTTP 仍 200**，orders front DINGO_400：
 * BadRequestException → {"data":{message,status_code:400}}，无 code/msg/errors 键）。
 * 唯一可证文案（WxappOfflinePaymentUploadVoucherService.validateAndSerializeVoucherPic）：凭证图片缺少！
 * （voucher_pic null/空数组/JSON 解析失败/任一元素空白/序列化失败）。
 * 注意：修改凭证端点同文案走 ResourceException 嵌入 422，本上传端点为 BadRequestException 嵌入 400。
 */
@Schema(
		name = "OrdersFrontOfflineUploadVoucherParam400Envelope",
		description = "上传凭证参数失败信封（HTTP 200，data.status_code=400）")
public class OrdersFrontOfflineUploadVoucherParam400EnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontOfflineUploadVoucherParam400DataDoc data;

	@Schema(name = "OrdersFrontOfflineUploadVoucherParam400Data")
	public static class OrdersFrontOfflineUploadVoucherParam400DataDoc {

		@Schema(description = "错误文案，固定 凭证图片缺少！", example = "凭证图片缺少！")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}