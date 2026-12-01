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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；佣金配置获取成功信封（标准 ApiResult，ItemsCommissionController.getItemsCommission）。
 * 证据：{@code ItemsCommissionGetService.getItemsCommission}——data 固定 5 键；
 * SPU 配置取 items_commission（type=goods，rel_id=goods_id），SKU 配置（type=item，rel_id=各 sku item_id）
 * 仅在 SPU 配置存在时回填。commission_type 语义见 {@code ItemsCommission}（1:按照比例,2:按照填写金额）；
 * type=2 时 commission 由分转元（/100，2 位小数 HALF_UP，{@code scaleAmountType2}）。
 * price/cost_price 单位为分（{@code Items.price}/{@code Items.costPrice}，Integer，可空）。
 */
@Schema(name = "GoodsCommissionGetSuccessEnvelope")
public class GoodsCommissionGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "佣金配置")
	public GoodsCommissionGetDataDoc data;

	@Schema(name = "GoodsCommissionGetData", description = "佣金配置（固定 5 键）")
	public static class GoodsCommissionGetDataDoc {

		@Schema(description = "请求的商品 ID（字符串形态）", example = "101")
		public String item_id;

		@Schema(description = "商品 SPU ID（字符串形态）", example = "11")
		public String goods_id;

		@Schema(
				description = "佣金计算方式：1 按照比例 / 2 按照填写金额；SPU 未配置或配置值为 null 时缺省 \"1\"",
				example = "1")
		public String commission_type;

		@Schema(
				description =
						"SPU 佣金显示值（字符串）：未配置恒 \"\"；type=1 返回 commission_conf.commission 原值（比例）；"
								+ "type=2 由分转元（/100，2 位小数 HALF_UP，非数字原样返回）",
				example = "")
		public String commission;

		@Schema(description = "SKU 佣金行（单规格 1 行；多规格按 spec_items 展开；无 SKU 时可为 []）")
		public List<GoodsCommissionSkuRowDoc> sku_commission;
	}

	@Schema(name = "GoodsCommissionSkuRow", description = "SKU 佣金行")
	public static class GoodsCommissionSkuRowDoc {

		@Schema(description = "SKU 商品 ID（JSON 数字；单规格即请求 item_id，多规格为各 SKU item_id）", example = "101")
		public Long item_id;

		@Schema(
				description = "规格描述：单规格固定 \"单规格\"；多规格为 custom_spec_name（spec_value_name 按 spec_id 倒序以「、」连接，缺失为 \"\"）",
				example = "单规格")
		public String item_spec_desc;

		@Schema(description = "销售价（单位分；可空 null）", example = "10000", nullable = true)
		public Long price;

		@Schema(description = "成本价（单位分；可空 null）", example = "5000", nullable = true)
		public Long cost_price;

		@Schema(
				description =
						"SKU 佣金显示值（字符串）：缺省 \"\"；仅当 SPU 配置存在且该 SKU 有 type=item 配置时回填"
								+ "（type=2 同样分转元）",
				example = "")
		public String commission;
	}
}