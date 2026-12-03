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
 * 仅 OpenAPI 文档；点商城商品详情 data（PointsmallItemsAdminDetailServiceImpl.getDetail:77-152
 * + PointsmallItemsAdminDetailActionEnricher.enrichAttributeLists:54-146）。
 * 基础 entityToDetailMap 62 键（含 6 camel 别名；regions_id 拆数组/brand_logo 恒数组/nospec 布尔）
 * + getDetail 追加 8 键（item_category_main/videos_url/distributor_sale_status/item_total_store/origincountry 2 键/
 * cross_border_tax 恒 0/tax_rate 恒 0 覆写）+ 条件 tencent_vid
 * + normal 分支 6 键（type_labels/item_params/item_spec_desc/spec_images/spec_items/spec_pics；services 分支仅 type_labels）
 * + enricher item_params_list 恒在、item_spec_list 条件（**attribute_ids/attr_values_custom 临时键最终移除**）。
 * normal 上限 62+8+1+6+2=79 键；services 62+8+1+1+1=73 键上限。**恒对象**（查无/公司不符控制器抛 422）。
 */
@Schema(name = "PointsmallItemsDetailData", description = "商品详情（normal 79 键上限 / services 73 键上限）")
public class PointsmallItemsDetailDataDoc {

	@Schema(description = "商品 ID", example = "1")
	public Long item_id;

	@Schema(description = "商品类型（**归一 normal/services**；其他值 → 422「获取商品信息有误，请确认商品ID.」）", example = "normal")
	public String item_type;

	@Schema(description = "核销类型（null → 空串）", example = "every")
	public String consume_type;

	@Schema(description = "显示规格图", example = "true")
	public Boolean is_show_specimg;

	@Schema(description = "库存", example = "100")
	public Integer store;

	@Schema(description = "条形码", example = "")
	public String barcode;

	@Schema(description = "销量（可 null）", example = "10")
	public Integer sales;

	@Schema(description = "上架状态（**多规格聚合**：任一 onsale → onsale > only_show > offline_sale > instock）", example = "onsale")
	public String approve_status;

	@Schema(description = "成本价（分）", example = "0")
	public Integer cost_price;

	@Schema(description = "兑换积分", example = "100")
	public Integer point;

	@Schema(description = "商品组 ID", example = "1")
	public Long goods_id;

	@Schema(description = "品牌 ID（**属性关联 brand 覆写**）", example = "1")
	public Long brand_id;

	@Schema(description = "商品名", example = "示例商品")
	public String item_name;

	@Schema(description = "计量单位", example = "件")
	public String item_unit;

	@Schema(description = "货号", example = "BN001")
	public String item_bn;

	@Schema(description = "简述", example = "")
	public String brief;

	@Schema(description = "图文详情（JSON 解码 + **IntroArticleService.pro 组件补全**〔authorizer_appid〕）", example = "[]")
	public Object intro;

	@Schema(description = "价格（分）", example = "9900")
	public Integer price;

	@Schema(description = "原价（分）", example = "9900")
	public Integer market_price;

	@Schema(description = "特殊类型", example = "normal")
	public String special_type;

	@Schema(description = "功能", example = "")
	public String goods_function;

	@Schema(description = "系列", example = "")
	public String goods_series;

	@Schema(description = "体积", example = "0.0")
	public Double volume;

	@Schema(description = "颜色", example = "")
	public String goods_color;

	@Schema(description = "品牌名（属性关联覆写）", example = "")
	public String goods_brand;

	@Schema(description = "产地省", example = "")
	public String item_address_province;

	@Schema(description = "产地市", example = "")
	public String item_address_city;

	@Schema(description = "产地地区（**非空白时逗号拆分数组**，否则存储字符串）", example = "[\"1\"]")
	public Object regions_id;

	@Schema(description = "品牌图（**恒数组**：空 []，JSON 数组/单 URL 列表；属性关联覆写）", example = "[]")
	public List<Object> brand_logo;

	@Schema(description = "排序", example = "1")
	public Integer sort;

	@Schema(description = "运费模板 ID（可 null）", example = "1")
	public Integer templates_id;

	@Schema(description = "是否默认商品", example = "true")
	public Boolean is_default;

	@Schema(description = "是否单规格（存储归一 Boolean）", example = "false")
	public Boolean nospec;

	@Schema(description = "默认商品 ID", example = "1")
	public Long default_item_id;

	@Schema(description = "图片（JSON 解码结构化）", example = "[]")
	public Object pics;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "开启购买协议", example = "false")
	public Boolean enable_agreement;

	@Schema(description = "购买协议", example = "")
	public String purchase_agreement;

	@Schema(description = "有效期类型", example = "")
	public String date_type;

	@Schema(description = "类目（**normal 分支覆写为 rel_cats ID 数组**；services 分支保留存储字符串）", example = "[1]")
	public Object item_category;

	@Schema(description = "重量", example = "0.0")
	public Double weight;

	@Schema(description = "有效期起", example = "0")
	public Integer begin_date;

	@Schema(description = "有效期止", example = "0")
	public Integer end_date;

	@Schema(description = "有效天数", example = "0")
	public Integer fixed_term;

	@Schema(description = "税率（**控制器服务层恒覆写 0**）", example = "0")
	public Integer tax_rate;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
	public Integer updated;

	@Schema(description = "视频类型", example = "local")
	public String video_type;

	@Schema(description = "视频", example = "")
	public String videos;

	@Schema(description = "视频封面", example = "")
	public String video_pic_url;

	@Schema(description = "审核状态", example = "approved")
	public String audit_status;

	@Schema(description = "审核原因", example = "")
	public String audit_reason;

	@Schema(description = "跨境税率", example = "")
	public String crossborder_tax_rate;

	@Schema(description = "产地国 ID", example = "0")
	public Long origincountry_id;

	@Schema(description = "商品类型标记", example = "0")
	public Integer type;

	@Schema(description = "支付方式", example = "point")
	public String pay_class;

	@Schema(description = "camel 别名", example = "1")
	public Long itemId;

	@Schema(description = "camel 别名", example = "every")
	public String consumeType;

	@Schema(description = "camel 别名", example = "示例商品")
	public String itemName;

	@Schema(description = "camel 别名", example = "BN001")
	public String itemBn;

	@Schema(description = "camel 别名", example = "1")
	public Long companyId;

	@Schema(description = "主类目 ID（=item_category 原值；**主类目路径空时覆写空串**）", example = "1")
	public Object item_main_cat_id;

	@Schema(description = "主类目路径树（节点 27 键上限见 PointsmallItemsDetailCategoryNode；非主类目/查无 []）", example = "[]")
	public List<PointsmallItemsDetailCategoryNodeDoc> item_category_main;

	@Schema(description = "视频 URL（videos 含 http(s) 且 JWT authorizer_appid 非空且非 tencent 才透出，否则空串）", example = "")
	public String videos_url;

	@Schema(description = "【条件键：video_type=tencent】腾讯视频 VID（=videos 原值）", example = "")
	public Object tencent_vid;

	@Schema(description = "店铺可售（approve_status ∈ instock/offline_sale/only_show → false，否则 true）", example = "true")
	public Boolean distributor_sale_status;

	@Schema(description = "总库存（多规格 ΣSKU store；否则 fallback 主商品 store）", example = "100")
	public Integer item_total_store;

	@Schema(description = "产地国名（origincountry_id≤0/查无 → 空串）", example = "")
	public String origincountry_name;

	@Schema(description = "产地国旗图（同上空串）", example = "")
	public String origincountry_img_url;

	@Schema(description = "跨境税（**恒 0**）", example = "0")
	public Integer cross_border_tax;

	@Schema(description = "恒空数组", example = "[]")
	public List<Object> type_labels;

	@Schema(description = "【normal 分支】商品参数（属性关联；空时品牌/颜色/功能/系列 fallback 2 键行）", example = "[]")
	public List<Map<String, Object>> item_params;

	@Schema(description = "【normal 分支】规格描述数组（元素 spec_id/spec_name/is_image/spec_values；services 分支无本键）", example = "[]")
	public List<Map<String, Object>> item_spec_desc;

	@Schema(description = "【normal 分支】规格图数组（is_image=true 规格值）", example = "[]")
	public List<Map<String, Object>> spec_images;

	@Schema(description = "【normal 分支】SKU 数组（元素恒 15 键见 PointsmallItemsDetailSpecItem；单规格 []）", example = "[]")
	public List<PointsmallItemsDetailSpecItemDoc> spec_items;

	@Schema(description = "【normal 分支】主商品规格图（rel image_url 字符串；缺省 []）", example = "[]")
	public Object spec_pics;

	@Schema(description = "属性参数列表（enricher 恒写入；attribute 行 16 键 + attribute_values{total_count,list}；上限 100 属性）", example = "[]")
	public List<Map<String, Object>> item_params_list;

	@Schema(description = "【条件键：enricher 有非 item_params 属性】规格属性列表（同构 + attr_values_custom 回填；无移除）", example = "[]")
	public List<Map<String, Object>> item_spec_list;

}
