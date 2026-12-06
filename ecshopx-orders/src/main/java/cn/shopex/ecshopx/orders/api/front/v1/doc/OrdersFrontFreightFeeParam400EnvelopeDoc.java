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
 * 仅 OpenAPI 文档；H5 运费优惠信息参数失败信封（**HTTP 仍 200**，orders front DINGO_400：
 * BadRequestException → {"data":{message,status_code:400}}，无 code/msg/errors 键）。
 * 可证文案：身份证格式错误（WxappNormalOrderCreateOrchestrator.applyCrossBorderIdentityAfterFormatForTempInfo：iscrossborder=1 且 identity_id 非 18 位身份证）；
 * 推荐加购系列（GoodsRecommendCheckoutMergeService，i18n 默认中文）：商品 ID 无效 / 当前订单类型暂不支持加购推荐商品 /
 * 结算信息已失效，请刷新后重试 / 缺少店铺信息 / 店铺信息无效 / 无法加入结算，请稍后重试。
 */
@Schema(
		name = "OrdersFrontFreightFeeParam400Envelope",
		description = "运费优惠信息参数失败信封（HTTP 200，data.status_code=400）")
public class OrdersFrontFreightFeeParam400EnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontFreightFeeParam400DataDoc data;

	@Schema(name = "OrdersFrontFreightFeeParam400Data")
	public static class OrdersFrontFreightFeeParam400DataDoc {

		@Schema(description = "错误文案（身份证格式错误 / 推荐加购系列，见类注释）", example = "身份证格式错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}