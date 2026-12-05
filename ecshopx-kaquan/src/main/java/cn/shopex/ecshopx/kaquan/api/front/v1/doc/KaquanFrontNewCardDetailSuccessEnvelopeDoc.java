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
 * 仅 OpenAPI 文档；H5 用户券详情（含币种）成功信封（标准 ApiResult，front UserDiscountController.newGetCardDetail）。
 * 证据：{@code UserDiscountGetCardDetailService.buildWithCur} = build（同 /wxapp/user/getCardDetail 四键）+ **cur 恒在**
 * （toCurResponseMap，snake_case 8 键，null 值省略；无币种行 → {}）。
 * **与 getCardDetail 鉴权差异**：本端点不校验 claims.user_id 正数（宽松 Long，0 时查 user_id=0 通常无命中 → 四键 []）、
 * 不解析手机号（无「获取优惠券失败，信息有误」分支）；claims/company 缺失仍 → 嵌入 422 删除卡券失败，信息有误。
 */
@Schema(name = "KaquanFrontNewCardDetailSuccessEnvelope")
public class KaquanFrontNewCardDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "用户券详情（5 键；无命中时前四键 []，cur 仍返回）")
	public KaquanFrontNewCardDetailDataDoc data;

	@Schema(name = "KaquanFrontNewCardDetailData")
	public static class KaquanFrontNewCardDetailDataDoc {

		@Schema(description = "用户券记录 19 键（KaquanFrontUserCardRecord）；无命中 → []",
				oneOf = {KaquanFrontUserCardRecordDoc.class})
		public Object detail;

		@Schema(description = "微信门店分页 5 键（KaquanFrontWxShopList）；无命中 → []",
				oneOf = {KaquanFrontWxShopListDoc.class})
		public Object shop_list;

		@Schema(description = "券模板全量详情 83 键（KaquanFrontCardDetailData，保留 user_tag_ids）；card_id≤0 → {}；无命中 → []",
				oneOf = {KaquanFrontCardDetailDataDoc.class})
		public Object card_info;

		@Schema(description = "扫码券码信息：SWEEP → 3 键；非 SWEEP 或 card_id≤0 → {}；无命中 → []")
		public KaquanFrontUserCardDetailSuccessEnvelopeDoc.KaquanFrontSweepCardCodeDoc card_code;

		@Schema(description = "公司默认币种（恒在；snake_case 8 键 null 省略；无币种行 → {}）")
		public KaquanFrontCurDoc cur;
	}
}