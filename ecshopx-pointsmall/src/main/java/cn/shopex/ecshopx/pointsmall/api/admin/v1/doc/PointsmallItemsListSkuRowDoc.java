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
 * 仅 OpenAPI 文档；点商城商品列表 SKU 分支行（**恒 69 键**，is_sku=true；entityToListRow 62 键
 * + applySkuSpecAndStore:352-406 is_gift 恒 0/goods_store 主商品库存合计/item_spec 规格数组/item_spec_desc/type_labels
 * + item_type 空白归 services、default_item_id≤0 回填自身 + itemName/itemMainCatName/itemCatName〔恒 []〕）。
 * **无 item_cat_id**（区别于主分支）。is_sku=true 且 item_id 过滤非空 → 转 default_item_id 过滤且**不分页全量**。
 */
@Schema(name = "PointsmallItemsListSkuRow")
public class PointsmallItemsListSkuRowDoc {

	@Schema(description = "商品 ID", example = "1")
	public Long item_id;

	@Schema(description = "商品类型（services/normal；SKU 分支空白归 services）", example = "services")
	public String item_type;

	@Schema(description = "核销类型（null → every）", example = "every")
	public String consume_type;

	@Schema(description = "详情页显示规格图", example = "true")
	public Boolean is_show_specimg;

	@Schema(description = "库存", example = "100")
	public Integer store;

	@Schema(description = "条形码（null → 空串）", example = "")
	public String barcode;

	@Schema(description = "销量（可 null）", example = "10")
	public Integer sales;

	@Schema(description = "上架状态（null → 空串）", example = "onsale")
	public String approve_status;

	@Schema(description = "成本价（分）", example = "0")
	public Integer cost_price;

	@Schema(description = "兑换积分", example = "100")
	public Integer point;

	@Schema(description = "产品 ID", example = "1")
	public Long goods_id;

	@Schema(description = "品牌 ID", example = "0")
	public Integer brand_id;

	@Schema(description = "商品名（多语言切片覆写；null → 空串）", example = "示例商品")
	public String item_name;

	@Schema(description = "计量单位", example = "件")
	public String item_unit;

	@Schema(description = "商品货号", example = "BN001")
	public String item_bn;

	@Schema(description = "简述（多语言切片覆写）", example = "")
	public String brief;

	@Schema(description = "图文详情（JSON 数组/对象解码为结构化，否则原文；多语言切片覆写）", example = "")
	public Object intro;

	@Schema(description = "价格（分）", example = "9900")
	public Integer price;

	@Schema(description = "原价（分）", example = "9900")
	public Integer market_price;

	@Schema(description = "特殊类型（normal/drug）", example = "normal")
	public String special_type;

	@Schema(description = "商品功能", example = "")
	public String goods_function;

	@Schema(description = "商品系列", example = "")
	public String goods_series;

	@Schema(description = "体积", example = "0.0")
	public Double volume;

	@Schema(description = "颜色", example = "")
	public String goods_color;

	@Schema(description = "品牌名", example = "")
	public String goods_brand;

	@Schema(description = "产地省", example = "")
	public String item_address_province;

	@Schema(description = "产地市", example = "")
	public String item_address_city;

	@Schema(description = "产地地区 ID", example = "")
	public String regions_id;

	@Schema(description = "品牌图", example = "")
	public String brand_logo;

	@Schema(description = "排序", example = "0")
	public Integer sort;

	@Schema(description = "运费模板 ID（可 null）", example = "0")
	public Integer templates_id;

	@Schema(description = "是否默认商品", example = "true")
	public Boolean is_default;

	@Schema(description = "是否单规格（**存储字符串归一 Boolean**：true/1 忽略大小写）", example = "true")
	public Boolean nospec;

	@Schema(description = "默认商品 ID（SKU 分支 ≤0 时回填自身 item_id）", example = "0")
	public Long default_item_id;

	@Schema(description = "图片（**多层 JSON 解码**：数组/对象结构化，JSON 字符串解包，最多 8 层；空 → 空串）", example = "[]")
	public Object pics;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "开启购买协议", example = "false")
	public Boolean enable_agreement;

	@Schema(description = "购买协议", example = "")
	public String purchase_agreement;

	@Schema(description = "有效期类型", example = "")
	public String date_type;

	@Schema(description = "主类目 ID（存储字符串）", example = "1")
	public String item_category;

	@Schema(description = "重量", example = "0.0")
	public Double weight;

	@Schema(description = "有效期起（Unix 秒）", example = "0")
	public Integer begin_date;

	@Schema(description = "有效期止（Unix 秒）", example = "0")
	public Integer end_date;

	@Schema(description = "有效天数", example = "0")
	public Integer fixed_term;

	@Schema(description = "税率", example = "0")
	public Integer tax_rate;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
	public Integer updated;

	@Schema(description = "视频类型", example = "")
	public String video_type;

	@Schema(description = "视频", example = "")
	public String videos;

	@Schema(description = "视频封面", example = "")
	public String video_pic_url;

	@Schema(description = "审核状态", example = "approved")
	public String audit_status;

	@Schema(description = "审核拒绝原因", example = "")
	public String audit_reason;

	@Schema(description = "跨境税率", example = "")
	public String crossborder_tax_rate;

	@Schema(description = "产地国 ID", example = "0")
	public Long origincountry_id;

	@Schema(description = "商品类型（0 普通 1 跨境）", example = "0")
	public Integer type;

	@Schema(description = "支付方式（point/online/mix）", example = "point")
	public String pay_class;

	@Schema(description = "商品 ID camel 别名（=item_id）", example = "1")
	public Long itemId;

	@Schema(description = "核销类型 camel 别名", example = "every")
	public String consumeType;

	@Schema(description = "商品名 camel 别名（多语言后覆写；null → 空串）", example = "示例商品")
	public String itemName;

	@Schema(description = "货号 camel 别名", example = "BN001")
	public String itemBn;

	@Schema(description = "公司 ID camel 别名", example = "1")
	public Long companyId;

	@Schema(description = "主类目 ID 别名（=item_category 存储字符串）", example = "1")
	public String item_main_cat_id;

	@Schema(description = "【SKU 分支】恒 0", example = "0")
	public Integer is_gift;

	@Schema(description = "【SKU 分支】主商品库存合计（sumStoreByDefaultItemIds；查无 0）", example = "100")
	public Integer goods_store;

	@Schema(description = "【SKU 分支】规格数组（元素 8 键：item_id/spec_id/spec_value_id/spec_name/spec_custom_value_name/spec_value_name/item_image_url/spec_image_url；无 []）", example = "[]")
	public List<Map<String, Object>> item_spec;

	@Schema(description = "【SKU 分支】规格描述（name:value 逗号串；无规格空串）", example = "")
	public String item_spec_desc;

	@Schema(description = "恒空数组（占位）", example = "[]")
	public List<Object> type_labels;

	@Schema(description = "主类目名（多语言；查无空串）", example = "")
	public String itemMainCatName;

	@Schema(description = "关联类目名数组（SKU 分支无 item_cat_id → 恒 []）", example = "[]")
	public List<String> itemCatName;

}
