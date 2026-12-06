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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 会员码成功信封（标准 ApiResult，front MembersController.getBarcode）。
 * 证据：{@code MemberBarcodeGenerateService.generateBarCode}——payload "MC_"+user_card_code →
 * 条形码/二维码 PNG Base64（前缀恒 data:image/jpg;base64,）；data 恒 2 键。
 * user_card_code 取 claims 优先（归一：String trim/Number 十进制串/Boolean true→"1"），claims 缺失回退 members 表。只读+生成，无写库。
 */
@Schema(name = "MembersFrontBarcodeSuccessEnvelope")
public class MembersFrontBarcodeSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "会员码图片（2 键）")
	public MembersFrontBarcodeDataDoc data;

	@Schema(name = "MembersFrontBarcodeData")
	public static class MembersFrontBarcodeDataDoc {

		@Schema(description = "条形码 PNG Base64 data URI（payload MC_{user_card_code}；前缀恒 data:image/jpg;base64,）",
				example = "data:image/jpg;base64,iVBORw0KGgo=")
		public String barcode_url;

		@Schema(description = "二维码 PNG Base64 data URI（同 payload）",
				example = "data:image/jpg;base64,iVBORw0KGgo=")
		public String qrcode_url;
	}
}
