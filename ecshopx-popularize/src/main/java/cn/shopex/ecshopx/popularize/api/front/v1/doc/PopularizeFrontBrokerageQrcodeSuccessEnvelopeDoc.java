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
 * 仅 OpenAPI 文档；推广二维码成功信封（标准 ApiResult，popularize front BrokerageController.getBrokerageQrcode →
 * BrokerageShareQrcodeService.getBrokerageQrcode）。
 * 证据：data 恒 **2 键** {share_qrcode,share_uir}（**share_uir 为源码拼写**，非 share_uri）：
 * share_qrcode=data:image/png;base64 二维码（200x200，内容=share_uir）；
 * share_uir=配置基址（brokerage_type=item → uriItem，否则 uri）+ "?user_id={claims.user_id}&{全部请求参数 http_build_query}&scene={urlencode(query)}"。
 * 请求参数**全量透传**进链接（query 键序保留；数组/Map 展开 key[i]/key[k]；布尔 true→1/false→空串）；
 * brokerage_type 为唯一语义键（选基址），其余键无固定契约（动态透传，样例见 example）。
 * 副作用：无（内存二维码生成）。
 */
@Schema(name = "PopularizeFrontBrokerageQrcodeSuccessEnvelope")
public class PopularizeFrontBrokerageQrcodeSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "推广二维码（恒 2 键）")
	public PopularizeFrontBrokerageQrcodeDataDoc data;

	@Schema(name = "PopularizeFrontBrokerageQrcodeData")
	public static class PopularizeFrontBrokerageQrcodeDataDoc {

		@Schema(description = "二维码图片（data:image/png;base64；200x200；内容为 share_uir）", example = "data:image/png;base64,iVBORw0KGgo=")
		public String share_qrcode;

		@Schema(
				description = "推广链接（**键名 share_uir 为源码拼写**；基址+user_id+全部请求参数+scene urlencode）",
				example = "https://m.example.com/pages/share?user_id=101&item_id=1001&scene=user_id%3D101%26item_id%3D1001")
		public String share_uir;
	}
}