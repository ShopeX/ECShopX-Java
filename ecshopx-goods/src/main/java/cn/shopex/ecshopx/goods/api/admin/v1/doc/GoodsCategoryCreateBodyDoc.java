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
 * 仅 OpenAPI 文档；添加分类请求体（{@code @FlexibleBody Map}，仅读取 form 键）。
 * 证据：{@code ItemsCategoryController.createCategory}：form 须为 String（否则 BadRequest「form 须为 JSON 字符串」），
 * JSON 解析失败 → 「form JSON 无法解析」；root null → 「form 须为分类节点数组」；非数组 → 「分类名称必填」；
 * {@code CategoryTreeNode.fromJsonArray} 节点 14 键（category_id/category_name/category_code/is_main_category/is_show_front/
 * sort/goods_params/goods_spec/image_url/category_id_taobao/parent_id_taobao/taobao_category_info/customize_page_id/children）。
 * {@code ItemsCategorySaveService.saveItemsCategory}（@Transactional）：逐节点 category_name 必填（「分类名称必填」）、
 * category_id 键存在时须 >0（「category_id 无效」）、名称 ≤50 UTF-8 字节（「分类名称长度最多16个汉字或50个字符」）；
 * customize_page_id 空值归 0；category_code 命中已有分类 → 转为更新该 id；category_id>0 更新否则新增；
 * level/parent_id/path 由树结构计算；序列化失败 → 「goods 参数序列化失败」；无 id 回写 → 「保存失败」。
 * 本 Controller 无类级 @DingoResponse：BadRequest → 真实 400、ResourceException → 真实 422（plain ApiResult）。
 */
@Schema(
		name = "GoodsCategoryCreateBody",
		description = "添加分类请求体（仅 form 键生效：分类节点数组的 JSON 字符串）")
public class GoodsCategoryCreateBodyDoc {

	@Schema(
			description = "分类节点数组的 **JSON 字符串**（必填；非字符串 → 真实 400「form 须为 JSON 字符串」；解析失败 → 「form JSON 无法解析」；"
					+ "非数组 → 「分类名称必填」；节点结构见 GoodsCategoryCreateNode，children 递归）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[{\"category_name\":\"服装\",\"is_main_category\":false,\"children\":[{\"category_name\":\"男装\"}]}]")
	public String form;

	@Schema(name = "GoodsCategoryCreateNode", description = "分类节点（form JSON 数组元素；children 递归同构）")
	public static class GoodsCategoryCreateNodeDoc {

		@Schema(description = "分类 ID（可选；键存在时须 >0，否则真实 400「category_id 无效」；>0 → 更新该分类，缺省 → 新增）", example = "1")
		public Long category_id;

		@Schema(
				description = "分类名称（必填非空白；≤50 UTF-8 字节，否则真实 400「分类名称长度最多16个汉字或50个字符」）",
				requiredMode = Schema.RequiredMode.REQUIRED,
				example = "服装")
		public String category_name;

		@Schema(description = "分类编码（可选；命中本公司已有分类 → 转为更新该分类）", example = "")
		public String category_code;

		@Schema(description = "是否主类目（可选 Boolean；缺省 false）", example = "false")
		public Boolean is_main_category;

		@Schema(description = "前台是否显示（可选整数；缺省不写入）", example = "1")
		public Integer is_show_front;

		@Schema(description = "排序（可选 long；缺省 0）", example = "0")
		public Long sort;

		@Schema(description = "商品参数（可选任意 JSON；序列化存储，失败 → 真实 422「goods 参数序列化失败」）")
		public Object goods_params;

		@Schema(description = "商品规格（可选任意 JSON；序列化存储）")
		public Object goods_spec;

		@Schema(description = "分类图片（可选）", example = "")
		public String image_url;

		@Schema(description = "淘宝分类 ID（可选 long；缺省 0）", example = "0")
		public Long category_id_taobao;

		@Schema(description = "淘宝父分类 ID（可选 long；缺省 0）", example = "0")
		public Long parent_id_taobao;

		@Schema(description = "淘宝分类信息（可选任意 JSON；序列化存储）")
		public Object taobao_category_info;

		@Schema(description = "自定义页面 ID（可选 long；键存在且空值 → 归 0）", example = "0")
		public Long customize_page_id;

		@ArraySchema(
				schema = @Schema(ref = "#/components/schemas/GoodsCategoryCreateNode"),
				arraySchema = @Schema(description = "子分类节点数组（可选；递归保存，level/parent_id/path 由树结构计算）"))
		public List<Object> children;
	}
}