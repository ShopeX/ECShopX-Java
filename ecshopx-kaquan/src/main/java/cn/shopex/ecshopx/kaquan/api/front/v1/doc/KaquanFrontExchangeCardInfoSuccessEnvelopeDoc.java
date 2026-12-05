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

package cn.shopex.ecshopx.kaquan.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 兑换券码信息成功信封（标准 ApiResult，front UserDiscountController.exchangeCardInfo）。
 * 证据：{@code UserDiscountExchangeCardInfoService.buildExchangeCardInfo}——券记录（id+company+user）查无 → 422 兑换券不存在；
 * card_type≠new_gift → 422 兑换券类型错误；status≠10（未锁定商品）→ 422 兑换券状态错误。
 * data 恒 4 键：distributor_info（getInfoSimple(rel_distributor_ids)：空白/非 Long/负数/查无 → **[]**，命中 → 73 键店铺行）、
 * code（crcCode10(券 code+rel_distributor_ids+rel_item_ids) 10 位校验码）、
 * barcode_url/qrcode_url（payload "excode:{user_card_id}-{code}" 的条形码/二维码 PNG Base64 data URI，**前缀恒 data:image/jpg;base64,**）。只读。
 */
@Schema(name = "KaquanFrontExchangeCardInfoSuccessEnvelope")
public class KaquanFrontExchangeCardInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "兑换券码信息（4 键）")
	public KaquanFrontExchangeCardInfoDataDoc data;

	@Schema(name = "KaquanFrontExchangeCardInfoData")
	public static class KaquanFrontExchangeCardInfoDataDoc {

		@Schema(description = "锁定店铺信息双形态：73 键店铺行（KaquanFrontDistributorApiRow）或 **[]**（未锁定店铺/非法/查无）",
				oneOf = {KaquanFrontDistributorApiRowDoc.class})
		public Object distributor_info;

		@Schema(description = "10 位核销校验码（crcCode10(券 code+店铺+商品)）", example = "1234567890")
		public String code;

		@Schema(description = "条形码 PNG Base64 data URI（payload excode:{user_card_id}-{code}；前缀恒 data:image/jpg;base64,）",
				example = "data:image/jpg;base64,iVBORw0KGgo=")
		public String barcode_url;

		@Schema(description = "二维码 PNG Base64 data URI（同 payload；前缀恒 data:image/jpg;base64,）",
				example = "data:image/jpg;base64,iVBORw0KGgo=")
		public String qrcode_url;
	}
}