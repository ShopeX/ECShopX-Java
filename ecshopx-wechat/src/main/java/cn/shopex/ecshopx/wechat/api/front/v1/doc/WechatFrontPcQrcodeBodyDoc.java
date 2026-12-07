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

package cn.shopex.ecshopx.wechat.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；PC 二维码响应（**非 ApiResult：{"data":{"base64Image":...}}，无 code/msg**，
 * wechat front QrcodeController.getPcQrcode → PcQrcodeService.getPcQrcode）。
 *
 * <p>data 恒 1 键 base64Image（**data:image/jpg;base64,** 前缀 + 微信小程序码字节）。
 *
 * <p>**page 选择**：id 为真值（非 null/空串/"0"）且 pages 为 null/空串/"0" → **pages/item/espier-detail**；
 * 否则 pages 非 null 时**原样使用**（含空串与 "0"）；pages 为 null 且 id 非真值 → **pages/index**。
 *
 * <p>**scene**：cid={company_id}，并按 id/uid/dtid 顺序追加各自的真值参数（trim + URL 编码）。
 *
 * <p>**副作用**：调用微信 getwxacodeunlimit；只读 DB 校验绑定关系。
 */
@Schema(
		name = "WechatFrontPcQrcodeBody",
		description = "PC 二维码响应（裸 {data:{base64Image}}，无 code/msg）")
public class WechatFrontPcQrcodeBodyDoc {

	@Schema(description = "二维码图片（恒 1 键）")
	public WechatFrontPcQrcodeDataDoc data;

	@Schema(name = "WechatFrontPcQrcodeData", description = "二维码图片（base64Image）")
	public static class WechatFrontPcQrcodeDataDoc {

		@Schema(
				description = "小程序码图片（**data:image/jpg;base64,** 前缀 + Base64 字节）",
				example = "data:image/jpg;base64,iVBORw0KGgoAAAANSUhEUgAA")
		public String base64Image;
	}
}
