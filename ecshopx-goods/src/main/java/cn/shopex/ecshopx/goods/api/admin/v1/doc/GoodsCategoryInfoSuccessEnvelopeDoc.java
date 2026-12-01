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
 * 仅 OpenAPI 文档；分类详情成功信封（**标准 ApiResult**，ItemsCategoryController.getCategoryInfo）。
 * **data 双形态**：分类不存在 → **空数组 []**；存在 → 详情对象（{@code ItemsCategoryRowMaps.fromEntity} 24 键
 * + id/label + taobao_category_info 解码 + goods_params/goods_spec 双形态 + 多语言覆盖 category_name 后 label 同步）。
 * 证据：{@code ItemsCategoryInfoService.getCategoryInfo}：goods_params/goods_spec 未引用属性 ID → 原样 JSON 数组透传；
 * 引用属性 ID → 属性行数组（{@code ItemsAttributesRowMaps.toAttributeRowMap} 15 键 + attribute_values{total_count,list}，
 * goods_spec 按 attribute_id 倒序）；传 item_id 时叠加商品自定义属性值（custom_attribute_value/attribute_value 条件键）。
 * @Activated(routeAlias="goods.category.get")。
 */
@Schema(name = "GoodsCategoryInfoSuccessEnvelope")
public class GoodsCategoryInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "分类详情（存在 → 详情对象；不存在 → 空数组 []）",
			oneOf = {
				GoodsCategoryInfoDetailDoc.class,
				GoodsCategoryInfoEmptyDoc.class
			})
	public Object data;

	@Schema(name = "GoodsCategoryInfoEmpty", type = "array", description = "空数组 []（分类不存在/跨租户）")
	public static class GoodsCategoryInfoEmptyDoc {
	}

	@Schema(name = "GoodsCategoryInfoDetail")
	public static class GoodsCategoryInfoDetailDoc {

		@Schema(description = "分类 ID（字符串化）", example = "1")
		public String category_id;

		@Schema(description = "公司 ID（字符串化）", example = "1")
		public String company_id;

		@Schema(description = "分类名称（country_code 多语言覆盖）", example = "服装")
		public String category_name;

		@Schema(description = "分类编码（可空）", nullable = true)
		public String category_code;

		@Schema(description = "父分类 ID（字符串化）", example = "0")
		public String parent_id;

		@Schema(description = "分类层级（整数；null → 1）", example = "1")
		public Integer category_level;

		@Schema(description = "是否主类目（**Boolean**，与列表的字符串化不同；null → false）", example = "false")
		public Boolean is_main_category;

		@Schema(description = "前台是否显示（字符串化；null → \"1\"）", example = "1")
		public String is_show_front;

		@Schema(description = "分类路径（null → \"0\"）", example = "0")
		public String path;

		@Schema(description = "门店 ID（字符串化）", example = "0")
		public String distributor_id;

		@Schema(description = "排序（**Long 数值**；null → 0）", example = "0")
		public Long sort;

		@ArraySchema(
				schema = @Schema(ref = "#/components/schemas/GoodsCategoryInfoAttrRow"),
				arraySchema = @Schema(description = "商品参数（双形态：引用属性 ID → 属性行数组（元素结构见 GoodsCategoryInfoAttrRow）；"
						+ "未引用 → 客户端自定义原始 JSON 数组透传（元素不保证为属性行）；空/解析失败 → []）"))
		public List<Object> goods_params;

		@ArraySchema(
				schema = @Schema(ref = "#/components/schemas/GoodsCategoryInfoAttrRow"),
				arraySchema = @Schema(description = "商品规格（双形态同 goods_params；富化形态按 attribute_id 倒序）"))
		public List<Object> goods_spec;

		@Schema(description = "分类图片（可空）", nullable = true)
		public String image_url;

		@Schema(description = "跨境税率（可空）", nullable = true)
		public String crossborder_tax_rate;

		@Schema(description = "创建时间（Unix 秒，整数）", example = "1764500000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒，整数）", example = "1764500000")
		public Integer updated;

		@Schema(description = "自定义页面 ID（Long，可空）", nullable = true, example = "0")
		public Long customize_page_id;

		@Schema(description = "淘宝分类 ID（字符串化）", example = "0")
		public String category_id_taobao;

		@Schema(description = "淘宝父分类 ID（字符串化）", example = "0")
		public String parent_id_taobao;

		@Schema(description = "淘宝分类信息（JSON 解码对象/数组；空/非法 → []）", example = "[]")
		public Object taobao_category_info;

		@Schema(description = "发票税率 ID（Long，可空）", nullable = true)
		public Long invoice_tax_rate_id;

		@Schema(description = "发票税率（可空）", nullable = true)
		public String invoice_tax_rate;

		@Schema(description = "区域授权 ID（字符串化）", example = "0")
		public String regionauth_id;

		@Schema(description = "分类 ID 别名（= category_id）", example = "1")
		public String id;

		@Schema(description = "分类名称别名（= 多语言覆盖后的 category_name；null → 空串）", example = "服装")
		public String label;
	}

	@Schema(name = "GoodsCategoryInfoAttrRow", description = "富化属性行（goods_params/goods_spec 引用属性 ID 时的元素）")
	public static class GoodsCategoryInfoAttrRowDoc {

		@Schema(description = "属性 ID（Long）", example = "1")
		public Long attribute_id;

		@Schema(description = "公司 ID（Long）", example = "1")
		public Long company_id;

		@Schema(description = "门店 ID（Long；null → 0）", example = "0")
		public Long shop_id;

		@Schema(description = "属性类型（item_params → 进 goods_params，其余进 goods_spec）", example = "item_params")
		public String attribute_type;

		@Schema(description = "属性名称", example = "颜色")
		public String attribute_name;

		@Schema(description = "属性备注（可空）", nullable = true)
		public String attribute_memo;

		@Schema(description = "属性排序（null → 空串）", example = "")
		public String attribute_sort;

		@Schema(description = "门店 ID（null → 0）", example = "0")
		public Long distributor_id;

		@Schema(description = "是否显示（null → 空串）", example = "")
		public String is_show;

		@Schema(description = "是否图片属性（null → 空串）", example = "")
		public String is_image;

		@Schema(description = "属性图片（可空）", nullable = true)
		public String image_url;

		@Schema(description = "创建时间（Unix 秒；null → 0）", example = "1764500000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒；null → 0）", example = "1764500000")
		public Integer updated;

		@Schema(description = "属性编码（可空）", nullable = true)
		public String attribute_code;

		@Schema(description = "属性展示形式（null → select）", example = "select")
		public String attribute_show;

		@Schema(description = "属性值分页对象（恒 2 键 total_count/list）")
		public GoodsCategoryInfoAttrValuesDoc attribute_values;

		@Schema(description = "商品自定义属性值（**条件键：传 item_id 且命中自定义值时**）", example = "自定义值")
		public String custom_attribute_value;

		@Schema(description = "属性值（条件键：传 item_id 命中时被自定义值覆盖）", example = "红色")
		public String attribute_value;
	}

	@Schema(name = "GoodsCategoryInfoAttrValues")
	public static class GoodsCategoryInfoAttrValuesDoc {

		@Schema(description = "属性值条数（≤100，仓储 LIMIT 100）", example = "2")
		public Integer total_count;

		@ArraySchema(
				schema = @Schema(implementation = GoodsCategoryInfoAttrValueRowDoc.class),
				arraySchema = @Schema(description = "属性值行数组（sort 升序）"))
		public List<GoodsCategoryInfoAttrValueRowDoc> list;
	}

	@Schema(name = "GoodsCategoryInfoAttrValueRow")
	public static class GoodsCategoryInfoAttrValueRowDoc {

		@Schema(description = "属性值 ID（Long）", example = "1")
		public Long attribute_value_id;

		@Schema(description = "所属属性 ID（Long）", example = "1")
		public Long attribute_id;

		@Schema(description = "公司 ID（Long）", example = "1")
		public Long company_id;

		@Schema(description = "门店 ID（Long；null → 0）", example = "0")
		public Long shop_id;

		@Schema(description = "属性值文本", example = "红色")
		public String attribute_value;

		@Schema(description = "排序（null → 空串）", example = "0")
		public String sort;

		@Schema(description = "属性值图片（可空）", nullable = true)
		public String image_url;

		@Schema(description = "创建时间（Unix 秒；null → 0）", example = "1764500000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒；null → 0）", example = "1764500000")
		public Integer updated;

		@Schema(description = "OMS 值 ID（Long，可空）", nullable = true, example = "0")
		public Long oms_value_id;

		@Schema(description = "商品自定义属性值（**条件键：传 item_id 且命中自定义值时**，同时覆盖 attribute_value）", example = "自定义值")
		public String custom_attribute_value;
	}
}