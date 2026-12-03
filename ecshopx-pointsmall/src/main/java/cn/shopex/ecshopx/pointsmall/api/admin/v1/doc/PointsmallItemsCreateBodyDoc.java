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

/**
 * 仅 OpenAPI 文档；添加商品请求体（ItemsController.createItems:144，JSON CT → query+body 覆盖，否则 body 优先）。
 * 控制器强制：company_id=JWT、operator_type 透传、origincountry_id 缺省 0、**item_id 移除**（创建恒新建）。
 * 校验 PointsmallItemsCreateParamValidator.validate:30-35（item_name/pics/sort/templates_id/brand_id/item_category 必填 +
 * consume_type 枚举 + item_type 仅 normal）→ 422；服务层 PointsmallItemsCreateServiceImpl.addItems:87-201
 * （goods_id/spec_items/spec_images/pics 格式校验；药品校验；异常统一转 Resource 原文 422）。
 * 多规格（nospec 非 true）逐 spec_items 建 SKU，最低价（或首个 onsale/首个）为默认；统一回写 default_item_id/goods_id/is_default。
 * 副作用：INSERT pointsmall_items（多行）+ Redis 库存 + 规格/参数/品牌/分类关联 + 多语言写入 + 药品数据；@ShopLog。
 */
@Schema(name = "PointsmallItemsCreateBody")
public class PointsmallItemsCreateBodyDoc {

	@Schema(description = "商品名称（**必填**非空白，否则 422「商品名称必填」；多语言写入）", example = "示例商品")
	public Object item_name;

	@Schema(description = "商品图片（**必填**；数组/JSON 串归一 JSON 列，单串包装 [s]；格式错误 → 422「图片数据格式错误」）", example = "[\"https://example.com/p.jpg\"]")
	public Object pics;

	@Schema(description = "排序（**必填整数**，否则 422「排序值必须为整数」；缺省服务层 1）", example = "1")
	public Object sort;

	@Schema(description = "商品类型（**归一缺省 normal，且仅 normal 有效**否则 422「商品类型无效」）", example = "normal")
	public Object item_type;

	@Schema(description = "运费模板（**必填**非空白，否则 422「运费模板必填」）", example = "1")
	public Object templates_id;

	@Schema(description = "品牌（**必填**非空白，否则 422「请选择品牌」；int 化，另写品牌关联）", example = "1")
	public Object brand_id;

	@Schema(description = "商品分类（**必填**：非空 List 或非空白字符串，否则 422「请选择商品分类」；写 rel_cats）", example = "[1]")
	public Object item_category;

	@Schema(description = "核销类型（可选；every/all/notconsume，非法 → 422「核销类型参数不正确」；缺省 every）", example = "every")
	public Object consume_type;

	@Schema(description = "是否单规格（false/多规格 → **spec_items 必填**走多 SKU；否则单 SKU nospec=true）", example = "true")
	public Object nospec;

	@Schema(description = "【多规格必填】SKU 数组（List 或 JSON 数组串；空/缺失 → 422「请填写规格商品数据」；格式错误 → 422「规格商品数据格式错误」；元素消费 price/approve_status/item_id/store/point/pay_class/barcode/item_bn/item_spec/max_num 等 SKU 级键；最低价 SKU 为默认）", example = "[]")
	public Object spec_items;

	@Schema(description = "规格图（数组/JSON 串：元素 spec_value_id/item_image_url → 值 ID→图映射；格式错误 → 422「规格图片数据格式错误」）", example = "[]")
	public Object spec_images;

	@Schema(description = "规格关联数组（元素 spec_id/spec_value_id/spec_name/spec_custom_value_name/item_image_url/attribute_* 等；写 item_rel_attributes）", example = "[]")
	public Object item_spec;

	@Schema(description = "商品参数数组（元素 attribute_id/attribute_value_id/attribute_value_name/attribute_sort；写 item_params 关联）", example = "[]")
	public Object item_params;

	@Schema(description = "商品组 ID（真值须正整数，否则 422「商品组ID格式错误」；缺省用默认 SKU item_id）", example = "0")
	public Object goods_id;

	@Schema(description = "主类目 ID（写入 item_category 列）", example = "1")
	public Object item_main_cat_id;

	@Schema(description = "兑换积分（Number 才取 intValue，否则 0）", example = "100")
	public Object point;

	@Schema(description = "价格（分；SKU 级可覆盖）", example = "9900")
	public Object price;

	@Schema(description = "原价（分）", example = "9900")
	public Object market_price;

	@Schema(description = "成本价（分）", example = "0")
	public Object cost_price;

	@Schema(description = "库存（>0 时另写 Redis 库存）", example = "100")
	public Object store;

	@Schema(description = "支付方式（缺省 point）", example = "point")
	public Object pay_class;

	@Schema(description = "上架状态（缺省 onsale）", example = "onsale")
	public Object approve_status;

	@Schema(description = "条形码", example = "")
	public Object barcode;

	@Schema(description = "商品货号", example = "")
	public Object item_bn;

	@Schema(description = "计量单位（缺省空串）", example = "")
	public Object item_unit;

	@Schema(description = "简述（缺省空串；多语言写入）", example = "")
	public Object brief;

	@Schema(description = "图文详情（缺省空串；多语言写入）", example = "")
	public Object intro;

	@Schema(description = "特殊类型（缺省 normal）", example = "normal")
	public Object special_type;

	@Schema(description = "视频类型（缺省 local；tencent 时 videos 取 tencent_vid）", example = "local")
	public Object video_type;

	@Schema(description = "视频（local 分支）", example = "")
	public Object videos;

	@Schema(description = "腾讯视频 VID（video_type=tencent 时写入 videos）", example = "")
	public Object tencent_vid;

	@Schema(description = "显示规格图（truthy 归一 Boolean）", example = "false")
	public Object is_show_specimg;

	@Schema(description = "开启购买协议（truthy）", example = "false")
	public Object enable_agreement;

	@Schema(description = "购买协议（缺省空串）", example = "")
	public Object purchase_agreement;

	@Schema(description = "有效期类型", example = "")
	public Object date_type;

	@Schema(description = "有效期起", example = "")
	public Object begin_date;

	@Schema(description = "有效期止", example = "")
	public Object end_date;

	@Schema(description = "有效天数", example = "")
	public Object fixed_term;

	@Schema(description = "体积", example = "0")
	public Object volume;

	@Schema(description = "重量", example = "0")
	public Object weight;

	@Schema(description = "产地省", example = "")
	public Object item_address_province;

	@Schema(description = "产地市", example = "")
	public Object item_address_city;

	@Schema(description = "产地地区（数组逗号拼接）", example = "")
	public Object regions_id;

	@Schema(description = "税率（**缺省 13**）", example = "13")
	public Object tax_rate;

	@Schema(description = "跨境税率", example = "")
	public Object crossborder_tax_rate;

	@Schema(description = "产地国 ID（**控制器缺省补 0**）", example = "0")
	public Object origincountry_id;

	@Schema(description = "商品类型标记（0 普通 1 跨境；缺省 0）", example = "0")
	public Object type;

	@Schema(description = "是否药品（=1 时校验药品设置并写药品数据；相关失败 → 422 商品非药品/药品数据缺失等）", example = "0")
	public Object is_medicine;

	@Schema(description = "是否处方药（缺省 0）", example = "0")
	public Object is_prescription;

	@Schema(description = "【药品】单次最大购买数（SKU 级缺省 0）", example = "0")
	public Object max_num;

	@Schema(description = "是否默认 SKU（resolver 消费）", example = "true")
	public Object is_default;

	@Schema(description = "是否写关联数据（**仅显式 Boolean false 跳过**分类/品牌/参数关联写入）", example = "true")
	public Object isCreateRelData;

	@Schema(description = "多语言写入语言（resolveRequestLang）", example = "zh-CN")
	public Object country_code;

}
