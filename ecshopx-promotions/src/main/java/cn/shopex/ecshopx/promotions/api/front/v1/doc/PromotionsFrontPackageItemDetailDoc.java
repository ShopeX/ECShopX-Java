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
 * 仅 OpenAPI 文档；组合商品详情内嵌的**商品详情对象**（mainItem 与 itemLists 元素同构）。
 *
 * <p>证据链：{@code PackagePromotionFrontGoodsItemsDetailPortImpl.loadFrontItemsDetail}
 * → {@code PlatformItemsDetailCoreService.build}（基础行 {@code GoodsItemsListRowMapper.toRow}
 * + 详情覆盖/新增键 + 药品 17 条件键）→ {@code PackagePromotionFrontItemsDetailWireService.apply}
 * （{@code ItemsDetailSpecDisplayService} 规格展示 + **剔除 13 键** + 若干标量归一）。
 *
 * <p>**被剔除的 13 键**（基础行有、本对象没有）：promotion_activity / activity_price / tagList /
 * operator_name / distributor_name / item_holder / supplier_name / gross_profit_rate /
 * commission_ratio / itemMainCatName / itemCatName / item_cat_id / data_source。
 *
 * <p>**与管理端 GoodsItemsDetailRow 的差异**：本路径**不经过** {@code GoodsItemsDetailFacadeService}
 * 与 {@code ItemsDetailAttributeIdsEnricher}，故 **没有 item_params_list / item_spec_list**，
 * intro 也不做 JSON 化（由 ItemsDetailIntroArticleService 处理）。
 *
 * <p>**线格式归一**（wire service）：brand_logo → **数组**；spec_pics → **字符串数组**；
 * rebate / weight 数字串 → **数值**；rebate_conf 为 null/空白 → **[]**；
 * point_num 为 0 或存在 spec_items 时**删除该键**；分类节点 customize_page_id 为 0 → **null**。
 *
 * <p>**外层还会覆写价格**：mainItem 的 {@code price} 取各主 SKU 售价最小值、{@code package_price} 取组合价最小值；
 * itemLists 元素按 default_item_id 聚合后同样覆写 price / package_price。
 *
 * <p>**商品查无时该对象为 {}**（root item_id ≤0 或 items 表无行）。
 */
@Schema(
		name = "PromotionsFrontPackageItemDetail",
		description = "组合详情内嵌商品详情（126 键上限 + 4 条件键 + 外层 price/package_price 覆写；商品查无 → {}）")
public class PromotionsFrontPackageItemDetailDoc {

	// ── 基础商品行（GoodsItemsListRowMapper.toRow，已剔除 13 键与关联侧专属键） ──

	@Schema(description = "规格描述（**详情覆盖**：规格定义数组，spec_id 倒序；元素见 PromotionsFrontPackageItemSpecDesc）")
	@ArraySchema(
			arraySchema = @Schema(description = "规格定义数组（spec_id 倒序）"),
			schema = @Schema(implementation = PromotionsFrontPackageItemDetailDoc.PromotionsFrontPackageItemSpecDescDoc.class))
	public List<PromotionsFrontPackageItemSpecDescDoc> item_spec_desc;

	@Schema(description = "商品 ID", example = "1001")
	public Long item_id;

	@Schema(description = "货品 ID", example = "2001")
	public Long goods_id;

	@Schema(description = "商品名称", example = "示例商品")
	public String item_name;

	@Schema(description = "售价（**分**）", example = "9900")
	public Long price;

	@Schema(
			description =
					"展示库存：先按 goods_id 汇总 SKU 库存覆盖，供应商商品再按归属店配送方式合成"
							+ "（LOGISTICS_ONLY 取 logistics_store / LOCAL_ONLY 取本地 / SUM 相加）",
			example = "100")
	public Long store;

	@Schema(description = "物流库存（**详情路径不富化，通常不出现该键**）", example = "0")
	public Integer logistics_store;

	@Schema(description = "是否无规格（\"true\"/\"1\" → true，其余/空 → false）", example = "true")
	public Boolean nospec;

	@Schema(description = "主类目 ID（数字串 → Long；非数字 → 原串；空 → \"\"）", example = "1")
	public Object item_main_cat_id;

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
			schema = @Schema(implementation = PromotionsFrontPackageItemDetailDoc.PromotionsFrontPackageItemMaterialDoc.class))
	public List<PromotionsFrontPackageItemMaterialDoc> other_product_materials;

	@Schema(description = "类型标签（**详情恒 []**：PlatformItemsDetailCoreService 覆写为空数组）")
	@ArraySchema(
			arraySchema = @Schema(description = "类型标签（**详情恒 []**：PlatformItemsDetailCoreService 覆写为空数组）"),
			schema = @Schema(implementation = PromotionsFrontPackageItemDetailDoc.PromotionsFrontPackageItemTypeLabelDoc.class))
	public List<PromotionsFrontPackageItemTypeLabelDoc> type_labels;

	@Schema(description = "品牌 logo（**wire 归一为数组**：JSON 数组串 → 数组；单串 → 单元素数组；空 → []）", example = "[\"https://cdn.example.com/logo.png\"]")
	public List<Object> brand_logo;

	@Schema(description = "品牌名", example = "")
	public String goods_brand;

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

	@Schema(description = "简介", example = "")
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

	@Schema(description = "排序", example = "0")
	public Long sort;

	@Schema(description = "重量（列表行为十进制字符串，**wire 把数字串归一为数值**：含小数点 → Double，否则 Long；非数字串保持原样）", example = "0")
	public Object weight;

	@Schema(description = "体积（JSON 数字，可 null）", example = "0", nullable = true)
	public Double volume;

	@Schema(description = "推广商品（1已选择/0未选择/2申请加入/3拒绝；null → \"\"；**wire 把数字串归一为数值**）", example = "0")
	public Object rebate;

	@Schema(
			description =
					"分销配置（items.rebate_conf JSON 列解析；**wire 把 null/空白归一为 []**）。"
							+ "**键由调用方在返利配置写入时决定，无固定枚举**（写入侧去除 item_id 后原样序列化）；"
							+ "样例为写入接口使用过的键",
			example = "{\"profit\":10,\"popularize_profit\":5}")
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

	@Schema(description = "图文详情（**详情覆盖**：ItemsDetailIntroArticleService 处理；JSON 数组 → 富化后的组件数组，非数组原样）", example = "")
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

	@Schema(description = "公司 ID", example = "38")
	public Long company_id;

	@Schema(description = "审核时间（可 null）", example = "0", nullable = true)
	public Integer audit_date;

	@Schema(description = "是否淘宝商品", example = "0")
	public Long is_taobao;

	@Schema(description = "item_id 的 camelCase 镜像", example = "1001")
	public Long itemId;

	@Schema(description = "consume_type 的 camelCase 镜像", example = "every")
	public String consumeType;

	@Schema(description = "item_name 的 camelCase 镜像", example = "示例商品")
	public String itemName;

	@Schema(description = "item_bn 的 camelCase 镜像", example = "BN1001")
	public String itemBn;

	@Schema(description = "company_id 的 camelCase 镜像", example = "38")
	public Long companyId;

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

	// ── 详情覆盖 / 新增键（PlatformItemsDetailCoreService） ──

	@Schema(description = "销售分类 ID 数组（**详情覆盖**：items_rel_cats；基础行为主类目串）", example = "[10]")
	public List<Long> item_category;

	@Schema(description = "主类目路径树（无主类目 → []；节点见 PromotionsFrontPackageItemCategoryNode）")
	@ArraySchema(
			arraySchema = @Schema(description = "主类目路径树（无 → []）"),
			schema = @Schema(implementation = PromotionsFrontPackageItemDetailDoc.PromotionsFrontPackageItemCategoryNodeDoc.class))
	public List<PromotionsFrontPackageItemCategoryNodeDoc> item_category_main;

	@Schema(description = "销售分类路径树（取 item_category 首个；无 → []）")
	@ArraySchema(
			arraySchema = @Schema(description = "销售分类路径树（无 → []）"),
			schema = @Schema(implementation = PromotionsFrontPackageItemDetailDoc.PromotionsFrontPackageItemCategoryNodeDoc.class))
	public List<PromotionsFrontPackageItemCategoryNodeDoc> item_category_info;

	@Schema(description = "多规格 SKU 行（单规格 / services 恒 []；元素见 PromotionsFrontPackageItemSpecRow）")
	@ArraySchema(
			arraySchema = @Schema(description = "多规格 SKU 行（单规格/services 恒 []）"),
			schema = @Schema(implementation = PromotionsFrontPackageItemDetailDoc.PromotionsFrontPackageItemSpecRowDoc.class))
	public List<PromotionsFrontPackageItemSpecRowDoc> spec_items;

	@Schema(description = "规格图（**wire 归一为字符串数组**；主商品 item_spec 关系图；无 → []）", example = "[\"https://cdn.example.com/spec.jpg\"]")
	public List<String> spec_pics;

	@Schema(description = "属性 ID 列表（品牌/参数/规格关联去重）", example = "[1,2]")
	public List<Long> attribute_ids;

	@Schema(
			description = "自定义属性值映射（**动态键 = attribute_value_id**，值为自定义文本；无 → {}）",
			example = "{\"101\":\"自定义红色\"}")
	public Object attr_values_custom;

	@Schema(description = "商品参数行（无关联参数时回退品牌/颜色/功能/系列简单参数）")
	@ArraySchema(
			arraySchema = @Schema(description = "商品参数行"),
			schema = @Schema(implementation = PromotionsFrontPackageItemDetailDoc.PromotionsFrontPackageItemParamDoc.class))
	public List<PromotionsFrontPackageItemParamDoc> item_params;

	@Schema(description = "规格图值列表（is_image 规格的 spec_values；无 → []）")
	@ArraySchema(
			arraySchema = @Schema(description = "规格图值列表（无 → []）"),
			schema = @Schema(implementation = PromotionsFrontPackageItemDetailDoc.PromotionsFrontPackageItemSpecValueDoc.class))
	public List<PromotionsFrontPackageItemSpecValueDoc> spec_images;

	@Schema(description = "视频播放地址（有 videos 且有 authorizer appid 且非 tencent 时解析；否则恒空串）", example = "")
	public String videos_url;

	@Schema(description = "店铺可售（approve_status 为 instock/only_show → false，否则 true）", example = "true")
	public Boolean distributor_sale_status;

	@Schema(description = "总库存（多规格为各 SKU 汇总；单规格取 items.store）", example = "100")
	public Integer item_total_store;

	@Schema(description = "总销量（多规格为各 SKU 汇总；单规格取 items.sales，null → 0）", example = "0")
	public Integer item_total_sales;

	@Schema(
			description =
					"店铺信息：distributor_id ≤0 或查无 → **空数组 []**；否则为店铺行对象"
							+ "（DistributorRowMaps.toApiRow 73 键 + formatted 覆盖 store_address/store_name/phone/selfDeliveryRule/rate，"
							+ "**再移除 merchant_name/source_from/show_mobile/show_salesperson/distributor_category_id**，"
							+ "键集见 OrdersOrderDetailDistributorInfo）",
			example = "{\"distributor_id\":12,\"name\":\"示例店铺\",\"store_name\":\"示例店铺\"}")
	public Object distributor_info;

	@Schema(description = "产地国名称（origincountry_id ≤0 或查无 → 空串）", example = "")
	public String origincountry_name;

	@Schema(description = "产地国国旗图（同上规则 → 空串）", example = "")
	public String origincountry_img_url;

	@Schema(description = "运费模板名（templates_id ≤0 或查无 → 空串）", example = "")
	public String templates_name;

	@Schema(description = "跨境税额（**分**；type≠1 恒 0；type=1 按有效税率向下取整）", example = "0")
	public Integer cross_border_tax;

	// ── 条件键 ──

	@Schema(description = "腾讯视频 VID（**条件键**：video_type=tencent 时写入，值同 videos）", example = "")
	public String tencent_vid;

	@Schema(
			description = "积分兑换数（**条件键**：单规格且非 supplier_goods 且积分规则 access≠order 时写入；"
					+ "**wire 会在值为 0 或存在 spec_items 时删除该键**）",
			example = "100")
	public Integer point_num;

	@Schema(description = "跨境税率百分比（**条件键**：type=1 时写入，覆盖基础行的字符串税率）", example = "9.1")
	public Object cross_border_tax_rate;

	@Schema(description = "税则内容（**条件键**：type=1 且 taxstrategy_id>0 且内容非空；JSON 解析成功为对象，否则原串）", example = "{}")
	public Object tax_strategy;

	// ── 外层覆写（PackagePromotionFrontPackageInfoService） ──

	@Schema(description = "组合内该商品的最低售价（**外层覆写**：mainItem 取各主 SKU price 最小值；itemLists 按 default_item_id 聚合取最小）", example = "9900")
	public Integer package_price;

	/** 多规格 SKU 行：{@code PlatformItemsDetailCoreService.applyItemSpecBlock} 16 键 + 规格展示 2 键。 */
	@Schema(name = "PromotionsFrontPackageItemSpecRow", description = "多规格 SKU 行（18 键）")
	public static class PromotionsFrontPackageItemSpecRowDoc {

		@Schema(description = "SKU 商品 ID", example = "1002")
		public Long item_id;

		@Schema(description = "售价（**分**）", example = "9900")
		public Integer price;

		@Schema(description = "库存", example = "50")
		public Integer store;

		@Schema(description = "成本价（**分**）", example = "4950")
		public Integer cost_price;

		@Schema(description = "商品编号", example = "BN1002")
		public String item_bn;

		@Schema(description = "条码", example = "")
		public String barcode;

		@Schema(description = "市场价（**分**）", example = "19900")
		public Integer market_price;

		@Schema(description = "单位", example = "个")
		public String item_unit;

		@Schema(description = "体积", example = "0")
		public Double volume;

		@Schema(description = "上架状态（null → 空串）", example = "onsale")
		public String approve_status;

		@Schema(description = "是否默认 SKU", example = "false")
		public Boolean is_default;

		@Schema(description = "重量（**十进制字符串**，取列表行归一值）", example = "0")
		public String weight;

		@Schema(description = "该 SKU 的规格值（spec_id 倒序；元素见 PromotionsFrontPackageItemSpecEntry）")
		@ArraySchema(
				arraySchema = @Schema(description = "该 SKU 的规格值（spec_id 倒序）"),
				schema = @Schema(implementation = PromotionsFrontPackageItemDetailDoc.PromotionsFrontPackageItemSpecEntryDoc.class))
		public List<PromotionsFrontPackageItemSpecEntryDoc> item_spec;

		@Schema(description = "积分兑换数（积分规则 access=order 或 supplier_goods 时恒 0）", example = "0")
		public Integer point_num;

		@Schema(description = "起购数", example = "1")
		public Integer start_num;

		@Schema(description = "发货时间（null → 0）", example = "0")
		public Integer delivery_time;

		@Schema(description = "规格值 ID 拼接（**规格展示追加**：spec_value_id 按 spec_id 倒序以 \"-\" 连接）", example = "101-201")
		public String custom_spec_id;

		@Schema(description = "规格值名拼接（**规格展示追加**：同上顺序以 \"、\" 连接）", example = "红色、L")
		public String custom_spec_name;
	}

	/** SKU 的单个规格值：{@code ItemsRelAttrValuesQueryService} itemSpecNested 8 键。 */
	@Schema(name = "PromotionsFrontPackageItemSpecEntry", description = "SKU 规格值（8 键）")
	public static class PromotionsFrontPackageItemSpecEntryDoc {

		@Schema(description = "所属 SKU 商品 ID", example = "1002")
		public Long item_id;

		@Schema(description = "规格属性 ID", example = "1")
		public Long spec_id;

		@Schema(description = "规格值 ID", example = "101")
		public Long spec_value_id;

		@Schema(description = "规格名（属性定义缺失 → \"-\"）", example = "颜色")
		public String spec_name;

		@Schema(description = "自定义规格值名（无自定义 → null）", example = "自定义红色", nullable = true)
		public String spec_custom_value_name;

		@Schema(description = "展示规格值名（自定义优先，否则属性值）", example = "红色")
		public String spec_value_name;

		@Schema(description = "SKU 规格图 URL 数组（无 → []）", example = "[]")
		public List<String> item_image_url;

		@Schema(description = "规格图 URL（有 SKU 图取首张，否则属性值图；无 → 空串）", example = "")
		public String spec_image_url;
	}

	/** 规格定义：{@code ItemSpecDescBuilder} 4 键。 */
	@Schema(name = "PromotionsFrontPackageItemSpecDesc", description = "规格定义（4 键，spec_id 倒序）")
	public static class PromotionsFrontPackageItemSpecDescDoc {

		@Schema(description = "规格属性 ID", example = "1")
		public Long spec_id;

		@Schema(description = "规格名", example = "颜色")
		public String spec_name;

		@Schema(description = "是否图片规格（属性 is_image=\"true\"）", example = "false")
		public Boolean is_image;

		@Schema(description = "规格值列表（按 spec_value_id 字符串升序）")
		@ArraySchema(
				arraySchema = @Schema(description = "规格值列表（spec_value_id 字符串升序）"),
				schema = @Schema(implementation = PromotionsFrontPackageItemDetailDoc.PromotionsFrontPackageItemSpecValueDoc.class))
		public List<PromotionsFrontPackageItemSpecValueDoc> spec_values;
	}

	/** 规格值：{@code ItemsRelAttrValuesQueryService} sv 5 键。 */
	@Schema(name = "PromotionsFrontPackageItemSpecValue", description = "规格值（5 键）")
	public static class PromotionsFrontPackageItemSpecValueDoc {

		@Schema(description = "规格值 ID", example = "101")
		public Long spec_value_id;

		@Schema(description = "自定义规格值名（无 → null）", example = "自定义红色", nullable = true)
		public String spec_custom_value_name;

		@Schema(description = "展示规格值名", example = "红色")
		public String spec_value_name;

		@Schema(description = "SKU 规格图 URL 数组（无 → []）", example = "[]")
		public List<String> item_image_url;

		@Schema(description = "规格图 URL（无 → 空串）", example = "")
		public String spec_image_url;
	}

	/** 商品参数行：关联参数 4 键；回退简单参数仅 attribute_name/attribute_value_name 2 键。 */
	@Schema(name = "PromotionsFrontPackageItemParam", description = "商品参数行（关联参数 4 键；回退参数仅 2 键）")
	public static class PromotionsFrontPackageItemParamDoc {

		@Schema(description = "属性 ID（**回退简单参数时无此键**）", example = "1")
		public Long attribute_id;

		@Schema(description = "参数名（回退参数为 品牌/颜色/功能/系列）", example = "材质")
		public String attribute_name;

		@Schema(description = "属性值 ID（**回退简单参数时无此键**）", example = "101")
		public Long attribute_value_id;

		@Schema(description = "参数值（自定义优先）", example = "纯棉")
		public String attribute_value_name;
	}

	/** 分类树节点：{@code ItemsCategoryRowMaps.fromListEntity} 25 键 + level + 条件 children。 */
	@Schema(name = "PromotionsFrontPackageItemCategoryNode", description = "分类树节点（25 键 + level；children 条件出现）")
	public static class PromotionsFrontPackageItemCategoryNodeDoc {

		@Schema(description = "分类 ID（**字符串**）", example = "10")
		public String category_id;

		@Schema(description = "公司 ID（**字符串**）", example = "38")
		public String company_id;

		@Schema(description = "分类名", example = "服饰")
		public String category_name;

		@Schema(description = "分类编码", example = "")
		public String category_code;

		@Schema(description = "父分类 ID（**字符串**）", example = "0")
		public String parent_id;

		@Schema(description = "分类层级（**字符串**，缺省 1）", example = "1")
		public String category_level;

		@Schema(description = "是否主类目（**字符串 \"0\"/\"1\"**）", example = "0")
		public String is_main_category;

		@Schema(description = "是否前台展示（**字符串**，缺省 1）", example = "1")
		public String is_show_front;

		@Schema(description = "分类路径（逗号串；null → \"0\"）", example = "0,1")
		public String path;

		@Schema(description = "门店 ID（**字符串**）", example = "0")
		public String distributor_id;

		@Schema(description = "排序（**字符串**，缺省 0）", example = "0")
		public String sort;

		@Schema(description = "关联商品参数（原始串）", example = "")
		public String goods_params;

		@Schema(description = "关联商品规格（原始串）", example = "")
		public String goods_spec;

		@Schema(description = "分类图", example = "")
		public String image_url;

		@Schema(description = "跨境税率（原始串）", example = "")
		public String crossborder_tax_rate;

		@Schema(description = "创建时间（**字符串**，缺省 0）", example = "1764806400")
		public String created;

		@Schema(description = "更新时间（**字符串**，缺省 0）", example = "1764806400")
		public String updated;

		@Schema(description = "自定义页面 ID（**wire 归一：0 → null**）", example = "0", nullable = true)
		public Object customize_page_id;

		@Schema(description = "佣金比例（**字符串**，缺省 0）", example = "0")
		public String commission_ratio;

		@Schema(description = "淘宝分类 ID（**字符串**）", example = "0")
		public String category_id_taobao;

		@Schema(description = "淘宝父分类 ID（**字符串**）", example = "0")
		public String parent_id_taobao;

		@Schema(description = "淘宝分类信息（原始串）", example = "")
		public String taobao_category_info;

		@Schema(description = "发票税率 ID（**字符串**；null → null）", example = "0", nullable = true)
		public String invoice_tax_rate_id;

		@Schema(description = "发票税率（原始串）", example = "")
		public String invoice_tax_rate;

		@Schema(description = "区域授权 ID（**字符串**）", example = "0")
		public String regionauth_id;

		@Schema(description = "树深度（buildTree 追加，从 0 起）", example = "0")
		public Integer level;

		@Schema(
				description =
						"子分类（**条件键**：category_level=3 时移除；有子节点为数组；"
								+ "无子节点为 []，但 requireMainCategory=false 且非主类目时也移除）",
				example = "[]")
		public List<Object> children;
	}

	/** 其他产品资料行：JSON 对象原样透传。 */
	@Schema(name = "PromotionsFrontPackageItemMaterial", description = "其他产品资料行")
	public static class PromotionsFrontPackageItemMaterialDoc {

		@Schema(description = "文件名", example = "说明书.pdf")
		public String name;

		@Schema(description = "文件地址", example = "https://cdn.example.com/file.pdf")
		public String url;

		@Schema(description = "文件大小", example = "1024")
		public Object size;
	}

	/** 类型标签：详情路径恒 []，元素结构保留自 ItemsSkuListAssembler。 */
	@Schema(name = "PromotionsFrontPackageItemTypeLabel", description = "商品类型标签（详情路径恒 []）")
	public static class PromotionsFrontPackageItemTypeLabelDoc {

		@Schema(description = "商品 ID（**字符串**）", example = "1001")
		public String itemId;

		@Schema(description = "标签 ID（**字符串**）", example = "5")
		public String labelId;

		@Schema(description = "标签名", example = "限时购")
		public String labelName;

		@Schema(description = "标签价（分）", example = "9900")
		public Integer labelPrice;

		@Schema(description = "数量类型", example = "fixed")
		public String numType;

		@Schema(description = "数量（**字符串**）", example = "10")
		public String num;

		@Schema(description = "是否不限购", example = "2")
		public Integer isNotLimitNum;

		@Schema(description = "限购时间（**字符串**）", example = "0")
		public String limitTime;

		@Schema(description = "公司 ID（**字符串**）", example = "38")
		public String companyId;

		@Schema(description = "创建时间（Unix 秒）", example = "1764720000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1764720000")
		public Integer updated;
	}
}
