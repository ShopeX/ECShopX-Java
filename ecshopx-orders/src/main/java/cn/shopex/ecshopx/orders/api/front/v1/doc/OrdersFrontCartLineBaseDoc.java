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
 * 仅 OpenAPI 文档；H5 购物车行基础 25 键（OrdersCartColumnNamesMapSupport.toColumnNamesMap，cart 表列名映射）。
 * 证据：Cart 域类型；items_id 为 splitItemsId 逗号拆分字符串数组（空 → []）。
 * SKU 窄键覆盖（cartToLineMap）：所有 shop_type 覆盖 item_name/pics/approve_status/brief；
 * distributor/drug 另覆盖 store/market_price/goods_id/item_category/type/crossborder_tax_rate/taxstrategy_id/
 * taxation_num/origincountry_id/is_medicine/start_num/item_spec_desc/logistics_store/supplier_id/supplier_item_id；
 * pointsmall 另覆盖 store/market_price/goods_id/item_category/item_bn/templates_id/weight/default_item_id/type/
 * crossborder_tax_rate/taxstrategy_id/taxation_num/origincountry_id/is_medicine/start_num/item_spec_desc。
 * pics：规格图 spec_image_url 非空时覆盖为单 URL 字符串。
 */
@Schema(name = "OrdersFrontCartLineBase", description = "购物车行基础 25 键（cart 表列名；SKU/富化键见 OrdersFrontCartLine）")
public class OrdersFrontCartLineBaseDoc {

	@Schema(description = "购物车行 ID", example = "9001")
	public Long cart_id;

	@Schema(description = "公司 ID", example = "38")
	public Long company_id;

	@Schema(description = "会员 ID", example = "101")
	public Long user_id;

	@Schema(description = "推广人会员 ID（可 null）", example = "0")
	public Long promoter_user_id;

	@Schema(description = "来源类型（DB 缺省 normal）", example = "normal")
	public String source_type;

	@Schema(description = "用户标识（可 null）", example = "null")
	public String user_ident;

	@Schema(description = "店铺类型（DB 缺省 distributor）", example = "distributor")
	public String shop_type;

	@Schema(description = "店铺 ID（null → 0）", example = "9")
	public Long shop_id;

	@Schema(description = "活动类型（package=组合商品；可 null）", example = "null")
	public String activity_type;

	@Schema(description = "活动 ID（可 null）", example = "0")
	public Long activity_id;

	@Schema(description = "营销类型（可 null；命中加价购勾选后覆写 plus_price_buy）", example = "null")
	public String marketing_type;

	@Schema(description = "营销 ID（可 null）", example = "0")
	public Long marketing_id;

	@Schema(description = "商品类型（DB 缺省 normal；SKU 命中时覆盖为 SKU item_type）", example = "normal")
	public String item_type;

	@Schema(description = "SKU ID", example = "1001")
	public Long item_id;

	@Schema(description = "组合商品子 SKU ID 数组（items_id 逗号拆分；空 []）")
	public List<String> items_id;

	@Schema(description = "商品名（SKU 命中覆盖）", example = "示例商品")
	public String item_name;

	@Schema(description = "图片（cart 原值字符串；SKU 规格图命中 → 单 URL；后续按分支归一，见 OrdersFrontCartLine.pics）", example = "https://cdn.example.com/a.jpg")
	public String pics;

	@Schema(description = "单价（分；SKU 门店价 >0 覆盖，会员价/限时价再覆写）", example = "10000")
	public Integer price;

	@Schema(description = "购买数量（组合商品库存不足时内存下调，不回写）", example = "2")
	public Integer num;

	@Schema(description = "积分（DB 缺省 0）", example = "0")
	public Integer point;

	@Schema(description = "小程序 appid（可 null）", example = "null")
	public String wxa_appid;

	@Schema(description = "是否勾选（DB 缺省 true；失效行会被回写 false）", example = "true")
	public Boolean is_checked;

	@Schema(description = "是否加价购行（DB 缺省 false）", example = "false")
	public Boolean is_plus_buy;

	@Schema(description = "创建时间（Unix 秒）", example = "1764892800")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", example = "1764892800")
	public Integer updated;
}