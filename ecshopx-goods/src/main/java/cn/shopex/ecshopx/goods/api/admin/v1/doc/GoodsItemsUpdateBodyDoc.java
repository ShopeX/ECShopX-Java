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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；更新商品请求体（{@code @FlexibleBody(required=false) Map}；JSON 时 query/form + body 合并，body 覆盖；
 * 非 JSON 取 query+form 参数映射）。证据：{@code ItemsController.updateItems} +
 * {@code GoodsItemsCreateParamValidator.validateForUpdate} + {@code GoodsItemsCreateRequestGate.validateBeforeUpdate} +
 * {@code ItemsUpdateOrchestrator.updateItems} + {@code ItemProcessUpdateItemService.run} +
 * {@code PlatformItemsAddService.commonParams/mergeSku/mapToItems} + {@code SupplierItemsAddService.supplierCommonParams/mapToSupplier} +
 * {@code SupplierItemsReviewGoodsService.reviewGoods} + {@code ItemSpecParamsResolver.resolve} +
 * {@code NormalItemTypeHandler/ServicesItemTypeHandler} + {@code RequestCountryCode.resolve}。
 * 控制器强制：company_id/operator_id/merchant_id/authorizer_appid/operator_type 取自 JWT；item_id 恒为路径值；
 * origincountry_id/taxstrategy_id/taxation_num 缺省 0。
 * 三分支：operator_type=supplier（JWT）→ supplier_id=operator_id、audit_status→submitting（除非 processing）走供应商 upsert；
 * 入参 supplier_id>0 → 供应商商品审核分支（audit_status=approved 先 upsert，再 reviewGoods）；其余走平台 upsert。
 * nospec=false/0 → 多规格（spec_items 必填非空）；否则单规格（顶层即 SKU，读取顶层 approve_status/price/store 等）。
 * 金额键（price/cost_price/market_price/profit_fee/rebate/labelPrice）元转分；item_bn/goods_bn 空自动生成 KC/PC 编号。
 * 嵌套行结构复用添加商品已注册 schema（GoodsItemsCreateSkuRow/GoodsItemsSpecRow/GoodsItemsParamRow/
 * GoodsItemsTypeLabelRow/GoodsItemsSpecImageRow/GoodsItemsMaterialRow）。
 */
@Schema(name = "GoodsItemsUpdateBody", description = "更新商品请求体（item_name/pics/sort 必填；normal 另需 templates_id/brand_id/分类；多规格用 spec_items）")
public class GoodsItemsUpdateBodyDoc {

	@Schema(description = "商品名称（必填；非空白，否则 HTTP 200 data.status_code=422「商品名称必填」）", example = "口罩")
	public String item_name;

	@Schema(description = "商品 URL 别名（可选三态：不传键保持原值；传 null/空串显式清空为 NULL；传非空串校验 [a-z0-9-]、非纯数字、长度 1..100、非保留词且同公司唯一后写入 goods_ext_config；非法/重复 → 422）", example = "openmove")
	public String url_key;

	@Schema(description = "商品描述列表（可选三态：不传键保持原值；传 null/空数组 [] 清空为 NULL；传非空数组校验 ≤20 项且每项 pic/desc 不同时为空后覆盖写入 goods_ext_config；非法/超限 → 422）")
	public java.util.List<GoodsItemsCreateBodyDoc.GoodsItemsDescriptionRowDoc> item_descriptions;

	@Schema(description = "商品卖点（可选三态：不传键保持原值；传 null/[] 清空；非空 ≤10 条且单条 ≤100 字。默认语写入 goods_ext_config，其它语种只写多语言分表；非法/超限 → 422）", example = "[\"开放双耳设计\",\"轻量舒适佩戴\"]")
	public java.util.List<String> selling_points;

	@Schema(description = "分享图 URL（可选三态：不传键保持原值；传 null/空串置 NULL；非空 ≤500 字符写入 goods_ext_config；超长 → 422）", example = "https://img/share.jpg")
	public String share_pic;

	@Schema(description = "分享标题（可选三态：不传键保持原值；传 null/空串置 NULL；非空 ≤255 字符写入 goods_ext_config；超长 → 422）", example = "OpenMove 骨传导运动耳机")
	public String share_title;

	@Schema(description = "分享描述（可选三态：不传键保持原值；传 null/空串置 NULL；非空 ≤500 字符写入 goods_ext_config；超长 → 422）", example = "轻量舒适，开放双耳")
	public String share_desc;

	@Schema(description = "商品图片（必填；JSON 数组或字符串；缺失/空白 → 422「请上传商品图片」）", example = "[\"https://img/1.jpg\"]")
	public Object pics;

	@Schema(description = "排序（必填；整数，否则 422「排序值必须为整数」；落库缺省 1）", example = "1")
	public Object sort;

	@Schema(description = "商品 ID（可选；非 0 时须与路径 item_id 一致，否则 422「请确认您所编辑的商品是否存在」；控制器最终强制为路径值；goods_id 缺省/0 时触发更新前清理）", example = "101")
	public Object item_id;

	@Schema(description = "商品类型（可选，缺省 services；normal 普通商品需 templates_id/brand_id/分类）", example = "normal")
	public String item_type;

	@Schema(description = "核销类型（可选，缺省 every；仅 every/all/notconsume，否则 422「核销类型参数不正确」）", example = "every")
	public String consume_type;

	@Schema(description = "其他产品资料（可选；对象数组或 JSON 串，≤20 项，每项 url 必填；格式/超限/空 url → 422）")
	@ArraySchema(schema = @Schema(ref = "#/components/schemas/GoodsItemsMaterialRow"))
	public List<Object> other_product_materials;

	@Schema(description = "运费模板 ID（normal 必填，否则 422「运费模板必填」；不存在 → 422「您选中的运费模板不存在」）", example = "1")
	public Object templates_id;

	@Schema(description = "品牌 ID（normal 必填，否则 422「请选择品牌」；须 brand 类型属性，否则 422「您选中的品牌不存在」）", example = "1")
	public Object brand_id;

	@Schema(description = "销售分类 ID（可选；列表/单值；须非主类目且存在，否则 422「选中的分类不存在 或 错误」；关联解析失败 → 「请选择销售分类」）", example = "[10]")
	public Object item_category;

	@Schema(description = "主类目 ID（可选；normal 非供应商商品时 item_category/item_main_cat_id 至少其一，否则 422「请选择销售分类」；须主类目且存在 → 422「您选中的主类目不存在」；落库 items.item_category）", example = "1")
	public Object item_main_cat_id;

	@Schema(description = "是否单规格（可选，缺省 \"true\"；false/0 → 多规格，spec_items 必填；更新前清理按库中 nospec 或本键判定多规格）", example = "true")
	public Object nospec;

	@Schema(description = "多规格 SKU 列表（nospec=false/0 时必填；数组或 JSON 串；空 → 422「请填写正确的规格数据」；行结构同添加商品；未出现在行 item_id 列表中的既有 SKU 将被删除）")
	@ArraySchema(schema = @Schema(ref = "#/components/schemas/GoodsItemsCreateSkuRow"))
	public List<Object> spec_items;

	@Schema(description = "规格图（可选；数组或 JSON 串，行 {spec_value_id,item_image_url}；按 spec_value_id 关联规格关系图）")
	@ArraySchema(schema = @Schema(ref = "#/components/schemas/GoodsItemsSpecImageRow"))
	public List<Object> spec_images;

	@Schema(description = "商品规格（可选；行 {spec_id,spec_value_id,spec_custom_value_name}；规格/值不存在 → 422「您选中的规格不存在」/「您选中的规格值不存在」；更新前清理会先删除既有规格/参数关系）")
	@ArraySchema(schema = @Schema(ref = "#/components/schemas/GoodsItemsSpecRow"))
	public List<Object> item_spec;

	@Schema(description = "商品参数（可选；行 {attribute_id,attribute_value_id,attribute_value_name}；参数/值不存在 → 422「您选中的参数不存在」/「您选中的参数值不存在」）")
	@ArraySchema(schema = @Schema(ref = "#/components/schemas/GoodsItemsParamRow"))
	public List<Object> item_params;

	@Schema(description = "商品内容标签（services 必填；数组或 JSON 串；缺失/空 → 422「请选择商品内容」；行缺 labelId → 「缺少参数数值属性ID」；services 更新前清理会先删除既有内容标签）")
	@ArraySchema(schema = @Schema(ref = "#/components/schemas/GoodsItemsTypeLabelRow"))
	public List<Object> type_labels;

	@Schema(description = "计量单位（可选，缺省落库 \"个\"）", example = "个")
	public String item_unit;

	@Schema(description = "简洁描述（可选；多语言切片字段，按 country_code 写入语言分片）", example = "")
	public String brief;

	@Schema(description = "图文详情（可选；data-image URL 自动替换上传；多语言切片字段）", example = "")
	public String intro;

	@Schema(description = "特殊类型（可选，缺省 normal；drug 处方药）", example = "normal")
	public String special_type;

	@Schema(description = "购买协议（可选）", example = "")
	public String purchase_agreement;

	@Schema(description = "开启购买协议（可选；真值 true/1）", example = "false")
	public Object enable_agreement;

	@Schema(description = "详情页显示规格图片（可选；真值 true/1）", example = "false")
	public Object is_show_specimg;

	@Schema(description = "视频（可选；JSON 列序列化存储）", example = "")
	public Object videos;

	@Schema(description = "视频类型（可选，缺省 local；tencent 腾讯视频）", example = "local")
	public String video_type;

	@Schema(description = "视频封面图（可选）", example = "")
	public String video_pic_url;

	@Schema(description = "图片生成小程序码标记（可选；JSON boolean 数组，缺省 []）", example = "[]")
	public Object pics_create_qrcode;

	@Schema(description = "tdk 详情（可选；缺省 {\"title\":\"\",\"mate_description\":\"\",\"mate_keywords\":\"\"}）", example = "")
	public String tdk_content;

	@Schema(description = "供应商可售控制（可选，缺省 1；0 不可售/1 可售；supplier 操作员据此强制 approve_status=onsale/instock）", example = "1")
	public Object is_market;

	@Schema(description = "产品编号（可选；空自动生成 PC 编号）", example = "")
	public String goods_bn;

	@Schema(description = "商品货号（可选；空自动生成 KC 编号；重复 → 422「SKU编码重复: {bn}」/「SKU编码不能重复: {bn}」/供应商「该货号商品已存在: {bn}」）", example = "")
	public String item_bn;

	@Schema(description = "是否默认商品（可选；SKU 级缺省 true）", example = "true")
	public Object is_default;

	@Schema(description = "默认商品 ID（可选；多规格缺省取最低价 SKU）", example = "0")
	public Object default_item_id;

	@Schema(description = "产品 SPU ID（可选；>0 跳过更新前清理直接 upsert；缺省/0 → 走 ItemProcessUpdateItemService（商品须存在且 distributor_id 与库一致，否则 422「更新的商品无效」）；缺省落库取默认商品 ID）", example = "0")
	public Object goods_id;

	@Schema(description = "商品来源（可选，缺省 mall；distributor/openapi）", example = "mall")
	public String item_source;

	@Schema(description = "商品类型（可选，缺省 0；0 普通/1 跨境）", example = "0")
	public Object type;

	@Schema(description = "是否支持分润（可选；真值 true/1）", example = "false")
	public Object is_profit;

	@Schema(description = "分润类型（可选，缺省 0；0 配置/1 主类目/2 比例/3 金额）", example = "0")
	public Object profit_type;

	@Schema(description = "跨境税率（可选；百分比字符串）", example = "")
	public String crossborder_tax_rate;

	@Schema(description = "产地地区 ID（可选；列表 → 逗号 CSV）", example = "")
	public Object regions_id;

	@Schema(description = "产地地区（可选；列表 → 逗号 CSV）", example = "")
	public Object regions;

	@Schema(description = "有效期类型（可选；DATE_TYPE_FIX_TIME_RANGE/DATE_TYPE_FIX_TERM）", example = "")
	public String date_type;

	@Schema(description = "有效期开始时间（可选；Unix 秒）", example = "1700000000")
	public Object begin_date;

	@Schema(description = "有效期结束时间（可选；Unix 秒）", example = "1700086400")
	public Object end_date;

	@Schema(description = "有效期固定天数（可选）", example = "30")
	public Object fixed_term;

	@Schema(description = "产地省（可选）", example = "")
	public String item_address_province;

	@Schema(description = "产地市（可选）", example = "")
	public String item_address_city;

	@Schema(description = "税率（可选，平台缺省 13/供应商缺省 0；百分之～/100）", example = "13")
	public Object tax_rate;

	@Schema(description = "店铺 ID（可选；distributor 操作员取 JWT 选店并校验权限；staff 限授权店铺；越权 → HTTP 200 data.status_code=403「您没有权限管理此店铺」；更新前清理要求与库中商品 distributor_id 一致，否则 422「更新的商品无效」）", example = "0")
	public Object distributor_id;

	@Schema(description = "是否赠品（可选；真值 true/1；赠品跳过售价>0 校验；参与未结束活动 → 422「无法被设置为赠品」）", example = "false")
	public Object is_gift;

	@Schema(description = "产地国 ID（可选，控制器缺省 0）", example = "0")
	public Object origincountry_id;

	@Schema(description = "税费策略 ID（可选，控制器缺省 0）", example = "0")
	public Object taxstrategy_id;

	@Schema(description = "计税单位份数（可选，控制器缺省 0）", example = "0")
	public Object taxation_num;

	@Schema(description = "是否药品（可选；1 → 启用药品数据，is_prescription 落库）", example = "0")
	public Object is_medicine;

	@Schema(description = "是否处方药（可选；is_medicine=1 时落库，0 否/1 是）", example = "0")
	public Object is_prescription;

	@Schema(description = "是否创建关联数据（可选，缺省 true；false 跳过销售分类/品牌/参数关联）", example = "true")
	public Object isCreateRelData;

	@Schema(description = "供应商 ID（可选；>0 → 供应商商品分支：audit_status=approved 先供应商 upsert，再 reviewGoods 写审核；供应商归属不符 → 422「无权更新该供应商商品」；商品不存在/跨公司 → 422「商品不存在或无权」；supplier 操作员由控制器强制为 operator_id）", example = "0")
	public Object supplier_id;

	@Schema(description = "审核状态（可选；normal 供应商商品必填非空否则 422「审核状态不能为空」；supplier 操作员强制 submitting（除非 processing）；供应商商品分支据此写审核（rejected 重置已同步副本）；平台路径忽略本键，固定 approved，店铺/门店开启商品审核 → processing）", example = "approved")
	public String audit_status;

	@Schema(description = "审核原因（可选；仅供应商商品分支 reviewGoods 读取并写入审核记录；平台路径 mergeSku 跳过本键）", example = "")
	public String audit_reason;

	@Schema(description = "语言国家码（可选；决定 item_name/brief/intro 多语言分片写入的语言切片；缺省取请求语言/公司默认语言）", example = "zh-CN")
	public String country_code;

	@Schema(description = "商品状态（单规格时顶层即 SKU 读取本键；仅 onsale/offline_sale/instock/only_show，否则 422「请选择正确的商品状态」；多规格见 spec_items 行）", example = "onsale")
	public String approve_status;

	@Schema(description = "销售价（单规格顶层读取；元转分；非赠品 ≤0 → 422「非赠品商品销售价必须大于0」；格式错误 → 「价格格式错误：{值}」；多规格见 spec_items 行）", example = "100")
	public Object price;

	@Schema(description = "成本价（单规格顶层读取；可选；元转分，缺省 0）", example = "50")
	public Object cost_price;

	@Schema(description = "原价（单规格顶层读取；可选；元转分，缺省 0）", example = "120")
	public Object market_price;

	@Schema(description = "分润金额（单规格顶层读取；可选；元转分，缺省 0）", example = "0")
	public Object profit_fee;

	@Schema(description = "库存（单规格顶层读取；normal 必填；0..999999999 整数，否则 422「库存为0-999999999的整数」）", example = "100")
	public Object store;

	@Schema(description = "重量（单规格顶层读取；可选；数字，格式错误 → 422「数值格式错误：{值}」）", example = "0")
	public Object weight;

	@Schema(description = "体积（单规格顶层读取；可选；数字）", example = "0")
	public Object volume;

	@Schema(description = "条形码（单规格顶层读取；可选）", example = "")
	public String barcode;

	@Schema(description = "积分个数（单规格顶层读取；可选，缺省 0；落库 items.point）", example = "0")
	public Object point;

	@Schema(description = "积分（单规格顶层读取；关联表点值，可选；point_access=items 时优先取 point_num）", example = "0")
	public Object point_num;

	@Schema(description = "起订量（单规格顶层读取；可选；供应商同步平台副本时须非负整数，否则 422「起订量格式错误」）", example = "0")
	public Object start_num;

	@Schema(description = "发货时间（单规格顶层读取；可选；非负整数天数，否则 422「发货时间格式错误，请填写非负整数天数（如 2）」）", example = "2")
	public Object delivery_time;

	@Schema(description = "分销佣金（单规格顶层读取；可选；normal ≥0，否则 422「请输入正确的分销佣金」；元转分）", example = "0")
	public Object rebate;

	@Schema(description = "分佣计算方式（单规格顶层读取；可选，缺省 default）", example = "default")
	public String rebate_type;
}