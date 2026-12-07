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

package cn.shopex.ecshopx.promotions.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；秒杀详情商品行 = 关联商品配置行（{@code SeckillActivityCreateService.relGoodsToMap} 21 键）
 * 再 {@code merged.putAll(enrich)} 叠加 C 端商品列表行
 * （{@code GoodsItemsListRowMapper.toRow} 105 键 + {@code logistics_store} + 药品 17 条件键）。
 *
 * <p>**同名列一律以商品列表行为准**：{@code item_id / item_type / company_id / sort / created / updated} 被覆盖；
 * **{@code activity_price} 被列表行的 {@code null} 覆盖**（{@code toRow} 恒 {@code put("activity_price", null)}），
 * 因此秒杀价**不在本行**，须读 {@code price} 或活动侧配置；
 * {@code store} 先被 {@code dealListStore}（按 goods_id 汇总 SKU 库存）覆盖，供应商商品再按归属店配送方式合成。
 *
 * <p>关联侧独有并保留的键：{@code id / seckill_id / seckill_type / is_show / item_spec_desc /
 * activity_start_time / activity_end_time / activity_release_time / item_title / item_pic /
 * activity_store / limit_num / sales_store / disabled}。
 *
 * <p>**商品列表行缺失时（该 item_id 不在默认 SKU 结果集内，或内部富化上限 50 截断）只剩关联 21 键**，
 * 此时 {@code activity_price} 为配置值（分）。
 *
 * <p>数值键经 {@code putNum} 统一为 **Long 或 null**；{@code weight / rebate / gross_profit_rate} 为字符串；
 * 多语言覆盖 {@code item_name / brief / intro}（并同步 {@code itemName}）。
 */
@Schema(
		name = "PromotionsFrontSeckillInfoItem",
		description =
				"秒杀详情商品行（关联配置 21 键 + C 端商品列表行覆盖/追加；同名以商品列表行为准，activity_price 被覆盖为 null）")
public class PromotionsFrontSeckillInfoItemDoc {

	// ── 关联商品配置侧独有键（relGoodsToMap，21 键中未被覆盖的 14 键） ──

	@Schema(description = "关联记录 ID", example = "801")
	public Long id;

	@Schema(description = "秒杀活动 ID（关联侧）", example = "12")
	public Long seckill_id;

	@Schema(description = "秒杀类型（关联侧；normal / limited_time_sale）", example = "normal")
	public String seckill_type;

	@Schema(description = "是否展示（关联侧；本查询只取 is_show=true 的行）", example = "true")
	public Boolean is_show;

	@Schema(description = "规格描述（关联侧配置值）", example = "红色 M")
	public String item_spec_desc;

	@Schema(description = "关联商品活动开始时间（Unix 秒）", example = "1764806400")
	public Integer activity_start_time;

	@Schema(description = "关联商品活动结束时间（Unix 秒）", example = "1764892800")
	public Integer activity_end_time;

	@Schema(description = "关联商品活动预告时间（Unix 秒）", example = "1764720000")
	public Integer activity_release_time;

	@Schema(description = "商品标题（关联侧配置值）", example = "秒杀商品")
	public String item_title;

	@Schema(description = "商品图（关联侧配置值）", example = "https://cdn.example.com/i.jpg")
	public String item_pic;

	@Schema(description = "活动库存（关联侧）", example = "100")
	public Integer activity_store;

	@Schema(description = "每人限购（关联侧；0 不限）", example = "1")
	public Integer limit_num;

	@Schema(description = "已售数量（关联侧）", example = "0")
	public Integer sales_store;

	@Schema(description = "是否禁用（关联侧）", example = "false")
	public Boolean disabled;

	// ── C 端商品列表行（GoodsItemsListRowMapper.toRow，同名覆盖关联侧） ──

	@Schema(description = "商品 ID（覆盖关联侧）", example = "1001")
	public Long item_id;

	@Schema(description = "货品 ID", example = "2001")
	public Long goods_id;

	@Schema(description = "商品名称（**多语言覆盖**）", example = "示例商品")
	public String item_name;

	@Schema(description = "售价（**分**）", example = "9900")
	public Long price;

	@Schema(
			description =
					"展示库存：先按 goods_id 汇总 SKU 库存覆盖，供应商商品再按归属店配送方式合成"
							+ "（LOGISTICS_ONLY 取 logistics_store / LOCAL_ONLY 取本地 / SUM 相加）",
			example = "100")
	public Long store;

	@Schema(description = "物流库存（富化追加；无记录 → 0）", example = "0")
	public Integer logistics_store;

	@Schema(description = "是否无规格（\"true\"/\"1\" → true，其余/空 → false）", example = "true")
	public Boolean nospec;

	@Schema(description = "商品分类 key", example = "1")
	public String item_category;

	@Schema(description = "主类目 ID（数字串 → Long；非数字 → 原串；空 → \"\"）", example = "1")
	public Object item_main_cat_id;

	@Schema(description = "分类 ID 列表占位（恒 []）", example = "[]")
	public List<Object> item_cat_id;

	@Schema(description = "商品类型（覆盖关联侧；normal / services 等）", example = "normal")
	public String item_type;

	@Schema(description = "核销类型（null → every）", example = "every")
	public String consume_type;

	@Schema(
			description = "商品图（JSON 数组 → 字符串数组；JSON 字符串 → 原串；空/非法 → []）",
			example = "[\"https://cdn.example.com/1.jpg\"]")
	public Object pics;

	@Schema(description = "其他产品资料（对象数组；空/非法 → []）")
	@ArraySchema(
			arraySchema = @Schema(description = "其他产品资料（对象数组；空/非法 → []）"),
			schema = @Schema(implementation = PromotionsFrontSeckillInfoItemDoc.PromotionsFrontSeckillInfoMaterialDoc.class))
	public List<PromotionsFrontSeckillInfoMaterialDoc> other_product_materials;

	@Schema(description = "类型标签（items_rel_type，created 倒序；无 → []）")
	@ArraySchema(
			arraySchema = @Schema(description = "类型标签（items_rel_type，created 倒序；无 → []）"),
			schema = @Schema(implementation = PromotionsFrontSeckillInfoItemDoc.PromotionsFrontSeckillInfoTypeLabelDoc.class))
	public List<PromotionsFrontSeckillInfoTypeLabelDoc> type_labels;

	@Schema(description = "品牌 logo", example = "")
	public String brand_logo;

	@Schema(description = "品牌名", example = "")
	public String goods_brand;

	@Schema(description = "促销活动占位（恒 []）", example = "[]")
	public List<Object> promotion_activity;

	@Schema(
			description =
					"**恒 null**（列表行 toRow 写死 null，覆盖关联侧秒杀价）；秒杀价请读 price 或活动配置",
			example = "null",
			nullable = true)
	public Object activity_price;

	@Schema(description = "标签占位（恒 []）", example = "[]")
	public List<Object> tagList;

	@Schema(description = "操作员名占位（恒空串）", example = "")
	public String operator_name;

	@Schema(description = "门店名占位（恒 []）", example = "[]")
	public List<Object> distributor_name;

	@Schema(description = "归属（supplier_id>0 → supplier，否则 self）", example = "self")
	public String item_holder;

	@Schema(description = "供应商名占位（恒空串）", example = "")
	public String supplier_name;

	@Schema(
			description = "毛利率（成本为空/0 或售价≤成本 → \"-\"；否则 (price-cost)*100/price 两位小数 DOWN + \"%\"）",
			example = "50.00%")
	public String gross_profit_rate;

	@Schema(description = "佣金比例占位（恒 0）", example = "0")
	public Integer commission_ratio;

	@Schema(description = "主分类名占位（恒空串）", example = "")
	public String itemMainCatName;

	@Schema(description = "分类名占位（恒 []）", example = "[]")
	public List<Object> itemCatName;

	@Schema(description = "供应商 ID", example = "0")
	public Long supplier_id;

	@Schema(description = "门店 ID", example = "0")
	public Long distributor_id;

	@Schema(description = "品牌 ID", example = "0")
	public Long brand_id;

	@Schema(description = "上架状态", example = "onsale")
	public String approve_status;

	@Schema(description = "审核状态（submitting/approved/processing/rejected；空串 → null）", example = "approved", nullable = true)
	public String audit_status;

	@Schema(description = "审核拒绝原因（可 null）", example = "", nullable = true)
	public String audit_reason;

	@Schema(description = "商品编号", example = "BN1001")
	public String item_bn;

	@Schema(description = "条码", example = "")
	public String barcode;

	@Schema(description = "简介（**多语言覆盖**）", example = "")
	public String brief;

	@Schema(description = "是否默认 SKU（可 null）", example = "true", nullable = true)
	public Boolean is_default;

	@Schema(description = "默认 SKU 商品 ID", example = "1001")
	public Long default_item_id;

	@Schema(description = "供应商商品 ID（null → 0）", example = "0")
	public Long supplier_item_id;

	@Schema(description = "市场价（分）", example = "19900")
	public Long market_price;

	@Schema(description = "成本价（分）", example = "4950")
	public Long cost_price;

	@Schema(description = "货品编号", example = "")
	public String goods_bn;

	@Schema(description = "运费模板 ID（可 null）", example = "1", nullable = true)
	public Long templates_id;

	@Schema(description = "排序（**覆盖关联侧 sort**；本接口分页排序仍按关联侧 sort DESC）", example = "0")
	public Long sort;

	@Schema(description = "重量（**十进制字符串**，如 \"0\"；null → null）", example = "0", nullable = true)
	public String weight;

	@Schema(description = "体积（JSON 数字，可 null）", example = "0", nullable = true)
	public Double volume;

	@Schema(description = "推广商品（1已选择/0未选择/2申请加入/3拒绝；null → \"\"）", example = "0")
	public String rebate;

	@Schema(
			description =
					"分销配置（items.rebate_conf JSON 列解析；空/非法 → null）。"
							+ "**键由调用方在返利配置写入时决定，无固定枚举**（写入侧去除 item_id 后原样序列化）；"
							+ "样例为写入接口使用过的键",
			example = "{\"profit\":10,\"popularize_profit\":5}",
			nullable = true)
	public Object rebate_conf;

	@Schema(description = "分佣计算方式（null → default）", example = "default")
	public String rebate_type;

	@Schema(description = "是否赠品（null → false）", example = "false")
	public Boolean is_gift;

	@Schema(description = "是否市售", example = "1")
	public Long is_market;

	@Schema(description = "图片是否生成小程序码（JSON boolean 数组；空/非法 → []）", example = "[false]")
	public List<Object> pics_create_qrcode;

	@Schema(description = "视频类型（local/tencent；null → local）", example = "local")
	public String video_type;

	@Schema(description = "视频地址", example = "")
	public String videos;

	@Schema(description = "视频封面", example = "")
	public String video_pic_url;

	@Schema(description = "详情（**多语言覆盖**）", example = "")
	public String intro;

	@Schema(description = "购买协议", example = "")
	public String purchase_agreement;

	@Schema(description = "是否启用协议（null → false）", example = "false")
	public Boolean enable_agreement;

	@Schema(description = "是否展示规格图（null → false）", example = "false")
	public Boolean is_show_specimg;

	@Schema(description = "有效期类型", example = "")
	public String date_type;

	@Schema(description = "开始日期（可 null）", example = "0", nullable = true)
	public Integer begin_date;

	@Schema(description = "结束日期（可 null）", example = "0", nullable = true)
	public Integer end_date;

	@Schema(description = "固定有效期（可 null）", example = "0", nullable = true)
	public Integer fixed_term;

	@Schema(description = "是否积分兑换（可 null）", example = "false", nullable = true)
	public Boolean is_point;

	@Schema(description = "积分个数（可 null）", example = "0", nullable = true)
	public Integer point;

	@Schema(description = "商品来源（null → mall）", example = "mall")
	public String item_source;

	@Schema(description = "数据来源（null → 空串）", example = "")
	public String data_source;

	@Schema(description = "税率", example = "0")
	public Long tax_rate;

	@Schema(description = "跨境税率（null → 空串）", example = "")
	public String crossborder_tax_rate;

	@Schema(description = "原产国 ID", example = "0")
	public Long origincountry_id;

	@Schema(description = "税则 ID", example = "0")
	public Long taxstrategy_id;

	@Schema(description = "税号", example = "0")
	public Long taxation_num;

	@Schema(description = "地区 ID", example = "")
	public String regions_id;

	@Schema(description = "地区", example = "")
	public String regions;

	@Schema(description = "特殊类型（null → normal）", example = "normal")
	public String special_type;

	@Schema(description = "省", example = "")
	public String item_address_province;

	@Schema(description = "市", example = "")
	public String item_address_city;

	@Schema(description = "利润类型", example = "0")
	public Long profit_type;

	@Schema(description = "利润额", example = "0")
	public Long profit_fee;

	@Schema(description = "是否分润（null → false）", example = "false")
	public Boolean is_profit;

	@Schema(description = "是否组合商品（null → false）", example = "false")
	public Boolean is_package;

	@Schema(description = "商品类型码（0 普通 / 1 跨境）", example = "0")
	public Long type;

	@Schema(description = "起购数", example = "1")
	public Long start_num;

	@Schema(description = "发货时间", example = "0")
	public Long delivery_time;

	@Schema(description = "单位", example = "个")
	public String item_unit;

	@Schema(description = "功能", example = "")
	public String goods_function;

	@Schema(description = "系列", example = "")
	public String goods_series;

	@Schema(description = "颜色", example = "")
	public String goods_color;

	@Schema(description = "销量（可 null）", example = "0", nullable = true)
	public Integer sales;

	@Schema(description = "创建时间（Unix 秒；**覆盖关联侧 created**）", example = "1764720000")
	public Long created;

	@Schema(description = "更新时间（Unix 秒；**覆盖关联侧 updated**；可 null）", example = "1764720000", nullable = true)
	public Integer updated;

	@Schema(description = "是否药品", example = "0")
	public Long is_medicine;

	@Schema(description = "是否处方药（商品表值）", example = "0")
	public Long is_prescription;

	@Schema(description = "TDK 内容", example = "")
	public String tdk_content;

	@Schema(description = "是否疫情商品", example = "0")
	public Long is_epidemic;

	@Schema(description = "公司 ID（覆盖关联侧）", example = "38")
	public Long company_id;

	@Schema(description = "审核时间（可 null）", example = "0", nullable = true)
	public Integer audit_date;

	@Schema(description = "是否淘宝商品", example = "0")
	public Long is_taobao;

	// ── camelCase 镜像（addCamelCaseMirrors，恒写入） ──

	@Schema(description = "item_id 的 camelCase 镜像", example = "1001")
	public Long itemId;

	@Schema(description = "consume_type 的 camelCase 镜像", example = "every")
	public String consumeType;

	@Schema(description = "item_name 的 camelCase 镜像（多语言覆盖时同步更新）", example = "示例商品")
	public String itemName;

	@Schema(description = "item_bn 的 camelCase 镜像", example = "BN1001")
	public String itemBn;

	@Schema(description = "company_id 的 camelCase 镜像", example = "38")
	public Long companyId;

	// ── 药品条件键（items_medicine 命中该 item_id 时整组写入，17 键） ──

	@Schema(description = "药品类型（**条件键**）", example = "1")
	public Integer medicine_type;

	@Schema(description = "通用名（**条件键**）", example = "")
	public String common_name;

	@Schema(description = "剂型（**条件键**）", example = "")
	public String dosage;

	@Schema(description = "规格（**条件键**）", example = "")
	public String spec;

	@Schema(description = "包装规格（**条件键**）", example = "")
	public String packing_spec;

	@Schema(description = "生产厂家（**条件键**）", example = "")
	public String manufacturer;

	@Schema(description = "批准文号（**条件键**）", example = "")
	public String approval_number;

	@Schema(description = "单位（**条件键**）", example = "")
	public String unit;

	@Schema(description = "是否处方药（**条件键**，药品表值）", example = "0")
	public Integer medicine_is_prescription;

	@Schema(description = "特殊通用名（**条件键**）", example = "")
	public String special_common_name;

	@Schema(description = "特殊规格（**条件键**）", example = "")
	public String special_spec;

	@Schema(description = "药品审核状态（**条件键**）", example = "1")
	public Integer medicine_audit_status;

	@Schema(description = "药品审核原因（**条件键**）", example = "")
	public String medicine_audit_reason;

	@Schema(description = "药品商品类型（**条件键**）", example = "normal")
	public String medicine_item_type;

	@Schema(description = "用法提示（**条件键**）", example = "")
	public String use_tip;

	@Schema(description = "适应症（**条件键**）", example = "")
	public String symptom;

	@Schema(description = "限购数量（**条件键**）", example = "0")
	public Integer max_num;

	/** 其他产品资料行：{@code resolveOtherProductMaterialsForRow} 原样透传 JSON 对象；写入侧字段见 GoodsItemsCreateBody。 */
	@Schema(name = "PromotionsFrontSeckillInfoMaterial", description = "其他产品资料行（JSON 对象原样透传）")
	public static class PromotionsFrontSeckillInfoMaterialDoc {

		@Schema(description = "文件名（写入侧可选）", example = "说明书.pdf")
		public String name;

		@Schema(description = "文件地址（写入侧必填）", example = "https://cdn.example.com/file.pdf")
		public String url;

		@Schema(description = "文件大小（写入侧可选）", example = "1024")
		public Object size;
	}

	/** 类型标签：{@code ItemsSkuListAssembler.relTypeToLabelMap}，11 键 camelCase。 */
	@Schema(name = "PromotionsFrontSeckillInfoTypeLabel", description = "商品类型标签（11 键，camelCase）")
	public static class PromotionsFrontSeckillInfoTypeLabelDoc {

		@Schema(description = "商品 ID（**字符串**，可 null）", example = "1001")
		public String itemId;

		@Schema(description = "标签 ID（**字符串**，可 null）", example = "5")
		public String labelId;

		@Schema(description = "标签名", example = "限时购")
		public String labelName;

		@Schema(description = "标签价（分）", example = "9900")
		public Integer labelPrice;

		@Schema(description = "数量类型", example = "fixed")
		public String numType;

		@Schema(description = "数量（**字符串**，可 null）", example = "10")
		public String num;

		@Schema(description = "是否不限购", example = "2")
		public Integer isNotLimitNum;

		@Schema(description = "限购时间（**字符串**，可 null）", example = "0")
		public String limitTime;

		@Schema(description = "公司 ID（**字符串**，可 null）", example = "38")
		public String companyId;

		@Schema(description = "创建时间（Unix 秒）", example = "1764720000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1764720000")
		public Integer updated;
	}
}