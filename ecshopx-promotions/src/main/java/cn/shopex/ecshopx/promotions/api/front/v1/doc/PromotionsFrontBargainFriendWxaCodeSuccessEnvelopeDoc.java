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

package cn.shopex.ecshopx.promotions.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；砍价分享码成功信封（标准 ApiResult，promotions front
 * UserBargainsController.getBargainFriendWxaCode → UserBargainFriendWxaCodeService.getBargainFriendWxaCode）。
 *
 * <p>证据：data 恒 **1 键 base64Image**，值为 `data:image/jpg;base64,{base64}`
 * （**前缀源码写死 image/jpg，实际字节为微信 getwxacodeunlimit 返回的 PNG**）。
 * scene 固定 `uid={claims.user_id}&bid={bargain_id}`，page 固定 `boost/pages/flop/index`。
 *
 * <p>副作用：调用微信第三方接口生成小程序码（请求/响应写 INFO 日志）；无写库。
 */
@Schema(name = "PromotionsFrontBargainFriendWxaCodeSuccessEnvelope")
public class PromotionsFrontBargainFriendWxaCodeSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "砍价分享码（恒 1 键）")
	public PromotionsFrontBargainFriendWxaCodeDataDoc data;

	@Schema(name = "PromotionsFrontBargainFriendWxaCodeData")
	public static class PromotionsFrontBargainFriendWxaCodeDataDoc {

		@Schema(
				description =
						"小程序码 data URL（**前缀源码写死 data:image/jpg;base64,，实际字节为 PNG**）；"
								+ "scene=uid={claims.user_id}&bid={bargain_id}，page=boost/pages/flop/index",
				example = "data:image/jpg;base64,iVBORw0KGgo=")
		public String base64Image;
	}
}