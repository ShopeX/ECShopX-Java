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

package cn.shopex.ecshopx.popularize.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；推广员码成功信封（标准 ApiResult，popularize front PromoterController.getPromoterQrcode →
 * PromoterFrontGetPromoterQrcodeService.getPromoterQrcode）。
 *
 * <p>证据：data 恒 **1 键 {qrcode}**（字符串）：
 * <ul>
 *   <li>claims.wxapp_appid 缺失/空白 → **直接返回空串 ""**（不调用微信，不报错）</li>
 *   <li>否则调用微信 getwxacodeunlimit（scene=`uid={claims.user_id}`，page=path 或 pages/index），
 *       返回 **`data:image/jpg;base64,{base64}`**（**源码写死 image/jpg 前缀，实际字节为微信返回的 PNG**）</li>
 * </ul>
 *
 * <p>副作用：调用微信第三方接口（请求/响应写 INFO 日志）；无写库。
 */
@Schema(name = "PopularizeFrontPromoterQrcodeSuccessEnvelope")
public class PopularizeFrontPromoterQrcodeSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "推广员码（恒 1 键）")
	public PopularizeFrontPromoterQrcodeDataDoc data;

	@Schema(name = "PopularizeFrontPromoterQrcodeData")
	public static class PopularizeFrontPromoterQrcodeDataDoc {

		@Schema(
				description =
						"小程序码 data URL（**前缀源码写死 data:image/jpg;base64,，实际字节为 PNG**）；"
								+ "claims.wxapp_appid 缺失/空白时为空串 \"\"",
				example = "data:image/jpg;base64,iVBORw0KGgo=")
		public String qrcode;
	}
}