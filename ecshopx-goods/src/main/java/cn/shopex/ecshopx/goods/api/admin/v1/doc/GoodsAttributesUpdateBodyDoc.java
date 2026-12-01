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
 * 仅 OpenAPI 文档；更新属性请求体（{@code @FlexibleBody(required=false) Map}，白名单差量）。
 * 证据：{@code ItemsAttributesController.updateItemsAttributes}：mergeInputLikeFlexibleResolver（JSON 时 query/form + body，
 * body 覆盖；非 JSON 取 form 映射）；白名单 UPDATE_WHITELIST_KEYS = attribute_type/attribute_name/attribute_memo/
 * attribute_sort/is_show/image_url/is_image + attribute_values（其余键忽略）；
 * attribute_name 必填非空白（否则 BadRequest「请填写名称」）；attribute_id 非数字 → 「attribute_id 无效」；
 * attribute_values 可为 JSON 字符串（须为对象数组，否则「attribute_values 格式无效」）或数组（normalizeAttributeValues）。
 * {@code ItemsAttributesUpdateService.updateAttr}：行不存在 → 422「更新的数据不存在」；brand 类型名称重复 → 422「品牌名称不能重复」
 * 且跳过属性值处理；非 brand：键缺失且已有旧值 → 400「attribute_values 不能为空」；>60 行 → 422「参数或规格值不能超过60个」；
 * 空值列表且 is_show="true" → 422「请添加参数或者规格值」；行 attribute_value 空白 → 422「参数值不能为空」（trim 去重）；
 * 删除旧值有关联商品 → 422「数值有关联商品，请先处理关联的商品」；新增无 id → 422「创建属性值失败」。
 * country_code 经 RequestCountryCode.resolve（多语言切片同步，缺省回落请求语种/zh-CN）。
 * 本 Controller 无类级 @DingoResponse：BadRequest → 真实 400、ResourceException → 真实 422（plain ApiResult）。
 */
@Schema(
		name = "GoodsAttributesUpdateBody",
		description = "更新属性请求体（attribute_name 必填；白名单 7 键 + attribute_values 差量；其余键忽略）")
public class GoodsAttributesUpdateBodyDoc {

	@Schema(description = "属性类型（可选差量；\"brand\" 触发品牌名称查重且跳过属性值处理）", example = "spec")
	public String attribute_type;

	@Schema(
			description = "属性名称（**必填非空白**，否则真实 400「请填写名称」；trim；brand 类型同公司不可重复 → 422「品牌名称不能重复」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "颜色")
	public String attribute_name;

	@Schema(description = "属性备注（可选差量；多语言同步字段）", example = "")
	public String attribute_memo;

	@Schema(description = "排序（可选差量；字符串化存储）", example = "0")
	public String attribute_sort;

	@Schema(description = "是否显示（可选差量；字符串化；\"true\" 且属性值列表为空 → 422「请添加参数或者规格值」）", example = "true")
	public String is_show;

	@Schema(description = "属性图片（可选差量）", example = "")
	public String image_url;

	@Schema(description = "是否图片属性（可选差量；字符串化）", example = "false")
	public String is_image;

	@ArraySchema(
			schema = @Schema(implementation = GoodsAttributesUpdateValueRowDoc.class),
			arraySchema =
					@Schema(description = "属性值全量列表（JSON 字符串或数组均可；非 brand 且已有旧值时键必填，否则真实 400「attribute_values 不能为空」；"
							+ "≤60 行；差量同步：带 attribute_value_id 更新、无则新增、旧值不在列表删除（有关联商品 → 422）；trim 重复值跳过）"))
	public List<GoodsAttributesUpdateValueRowDoc> attribute_values;

	@Schema(description = "语言标签（可选；多语言切片同步；缺省回落请求语种/zh-CN）", example = "zh-CN")
	public String country_code;

	@Schema(name = "GoodsAttributesUpdateValueRow")
	public static class GoodsAttributesUpdateValueRowDoc {

		@Schema(
				description = "属性值文本（行内必填非空白，否则真实 422「参数值不能为空」；trim 后同列表重复跳过）",
				requiredMode = Schema.RequiredMode.REQUIRED,
				example = "红色")
		public String attribute_value;

		@Schema(description = "属性值 ID（可选；有则更新该行，无则新增；须可解析为 long）", example = "1")
		public Object attribute_value_id;

		@Schema(description = "属性值图片（可选；缺省空串）", example = "")
		public String image_url;

		@Schema(description = "OMS 值 ID（可选；非 0 时写入）", example = "0")
		public Object oms_value_id;
	}
}