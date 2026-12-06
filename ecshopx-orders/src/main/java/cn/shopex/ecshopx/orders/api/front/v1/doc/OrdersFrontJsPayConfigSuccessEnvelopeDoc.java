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
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 Js支付配置成功信封（标准 ApiResult，front WxappOrderController.getJsPayConfig）。
 * 证据：WxappOrderJsPayConfigService → OfficialAccountDistributorJsSdkService.buildWxappOrderJsPayConfig:131-163 ——
 * data 恒 8 键（beta/debug/jsApiList/appId/nonceStr/timestamp/url/signature）。
 * jsapi_ticket：Redis wechat:mp:jssdk:jsapi_ticket:{sha1(appid)} 缓存 7000s，未命中调微信 getJsapiTicket 回填。
 * 副作用：Redis 读/写 ticket 缓存；未命中时第三方微信 API 调用；无 DB 写入。
 */
@Schema(name = "OrdersFrontJsPayConfigSuccessEnvelope")
public class OrdersFrontJsPayConfigSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "JS-SDK 配置（恒 8 键）")
	public OrdersFrontJsPayConfigDataDoc data;

	@Schema(name = "OrdersFrontJsPayConfigData")
	public static class OrdersFrontJsPayConfigDataDoc {

		@Schema(description = "恒 false", example = "false")
		public Boolean beta;

		@Schema(description = "恒 false", example = "false")
		public Boolean debug;

		@Schema(
				description = "JS 接口权限列表（恒 10 项：chooseImage/previewImage/checkJsApi/scanQRCode/hideOptionMenu/"
						+ "showOptionMenu/hideMenuItems/showMenuItems/hideAllNonBaseMenuItem/showAllNonBaseMenuItem）",
				example = "[\"chooseImage\",\"previewImage\",\"checkJsApi\",\"scanQRCode\",\"hideOptionMenu\",\"showOptionMenu\",\"hideMenuItems\",\"showMenuItems\",\"hideAllNonBaseMenuItem\",\"showAllNonBaseMenuItem\"]")
		public List<String> jsApiList;

		@Schema(description = "公众号 authorizer appid（公司授权绑定）", example = "wx1234567890abcdef")
		public String appId;

		@Schema(description = "随机字符串（16 位字母数字）", example = "a1B2c3D4e5F6g7H8")
		public String nonceStr;

		@Schema(description = "签名时间戳（Unix 秒）", example = "1765123200")
		public Long timestamp;

		@Schema(description = "入参 url 回显（trim 后；缺失 → 空串）", example = "https://m.example.com/order/pay?order_id=202612070001")
		public String url;

		@Schema(
				description = "JS-SDK 签名（SHA-1 hex：jsapi_ticket={ticket}&noncestr={nonceStr}&timestamp={timestamp}&url={url}）",
				example = "0f9de62fce790f9a083d5c99e95740ceb90c27ed")
		public String signature;
	}
}