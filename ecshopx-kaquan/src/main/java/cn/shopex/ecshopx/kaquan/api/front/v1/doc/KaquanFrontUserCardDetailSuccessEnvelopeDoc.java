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
 * 仅 OpenAPI 文档；H5 用户券详情成功信封（标准 ApiResult，front UserDiscountController.getUserDiscountDetail）。
 * 证据：{@code UserDiscountGetCardDetailService.build}——data 恒 4 键 detail/shop_list/card_info/card_code。
 * **无命中 → 四键全部 []**；命中取首条（status ASC, end_date ASC LIMIT 100 的第一行）：
 * detail=19 键用户券记录；shop_list=微信门店分页 5 键（companyName 可被微信主体名覆写）；
 * card_info=券模板全量详情 83 键（loadDetailForUserCard，与 /wxapp/getCardDetail 同加载器且**保留 user_tag_ids**；
 * card_id≤0 时 → {}）；card_code=SWEEP 场景 3 键（barcode_url/qrcode_url PNG Base64 data URI，payload CQ_{券码}；code 券码原文），
 * **非 SWEEP → {}**（card_id≤0 亦 {}）。只读。
 */
@Schema(name = "KaquanFrontUserCardDetailSuccessEnvelope")
public class KaquanFrontUserCardDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "用户券详情（4 键；无命中时四键均 []）")
	public KaquanFrontUserCardDetailDataDoc data;

	@Schema(name = "KaquanFrontUserCardDetailData")
	public static class KaquanFrontUserCardDetailDataDoc {

		@Schema(description = "用户券记录 19 键（KaquanFrontUserCardRecord）；无命中 → []",
				oneOf = {KaquanFrontUserCardRecordDoc.class})
		public Object detail;

		@Schema(description = "微信门店分页 5 键（KaquanFrontWxShopList）；无命中 → []",
				oneOf = {KaquanFrontWxShopListDoc.class})
		public Object shop_list;

		@Schema(description = "券模板全量详情 83 键（KaquanFrontCardDetailData，保留 user_tag_ids）；card_id≤0 → {}；无命中 → []",
				oneOf = {KaquanFrontCardDetailDataDoc.class})
		public Object card_info;

		@Schema(description = "扫码券码信息：SWEEP → 3 键（barcode_url/qrcode_url/code）；非 SWEEP 或 card_id≤0 → {}；无命中 → []")
		public KaquanFrontSweepCardCodeDoc card_code;
	}

	@Schema(name = "KaquanFrontSweepCardCode", description = "SWEEP 扫码券码（非 SWEEP 时空对象 {}）")
	public static class KaquanFrontSweepCardCodeDoc {

		@Schema(description = "条形码 PNG Base64 data URI（payload CQ_{券码}；前缀恒 data:image/jpg;base64,）",
				example = "data:image/jpg;base64,iVBORw0KGgo=")
		public String barcode_url;

		@Schema(description = "二维码 PNG Base64 data URI（同 payload）",
				example = "data:image/jpg;base64,iVBORw0KGgo=")
		public String qrcode_url;

		@Schema(description = "券码原文", example = "900123456789")
		public String code;
	}
}