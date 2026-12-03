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


package cn.shopex.ecshopx.pointsmall.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；商品详情 spec_items 元素（**恒 15 键**，PointsmallItemsAdminDetailServiceImpl:246-262）。
 * 多规格时逐 SKU（listSkusByCompanyAndDefaultItemId）；单规格 spec_items 恒 []。
 */
@Schema(name = "PointsmallItemsDetailSpecItem")
public class PointsmallItemsDetailSpecItemDoc {

	@Schema(description = "SKU 商品 ID", example = "2")
	public Long item_id;

	@Schema(description = "价格（分）", example = "9900")
	public Integer price;

	@Schema(description = "库存", example = "50")
	public Integer store;

	@Schema(description = "成本价（分）", example = "0")
	public Integer cost_price;

	@Schema(description = "货号（null → 空串）", example = "")
	public String item_bn;

	@Schema(description = "条形码（null → 空串）", example = "")
	public String barcode;

	@Schema(description = "原价（分）", example = "9900")
	public Integer market_price;

	@Schema(description = "兑换积分", example = "100")
	public Integer point;

	@Schema(description = "支付方式", example = "point")
	public String pay_class;

	@Schema(description = "计量单位", example = "")
	public String item_unit;

	@Schema(description = "体积", example = "0.0")
	public Double volume;

	@Schema(description = "上架状态", example = "onsale")
	public String approve_status;

	@Schema(description = "是否默认 SKU", example = "false")
	public Boolean is_default;

	@Schema(description = "重量", example = "0.0")
	public Double weight;

	@Schema(description = "规格数组（元素 8 键：item_id/spec_id/spec_value_id/spec_name/spec_custom_value_name/spec_value_name/item_image_url/spec_image_url）", example = "[]")
	public List<Map<String, Object>> item_spec;

}
