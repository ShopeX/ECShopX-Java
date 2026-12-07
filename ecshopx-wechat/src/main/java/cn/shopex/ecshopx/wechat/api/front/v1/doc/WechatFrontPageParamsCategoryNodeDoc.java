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

package cn.shopex.ecshopx.wechat.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；page_name=category 且 distributor_id&gt;0 时写入首行 params.data 的分类树节点
 * （WxappCategoryTreeForPageParamsPortImpl.processingParamsNode）。
 *
 * <p>在 goods 分类树节点基础上：**去掉原 children 后重建**，
 * **有 category_name 则追加 name**、**有 image_url 则追加 img**（原键仍保留），children 递归同构。
 * 基础键来自 goods 分类白名单（category_id/category_name/category_level/parent_id/image_url/level/has_children
 * 及条件分润键），此处按动态键说明并给出真实样例。
 */
@Schema(
		name = "WechatFrontPageParamsCategoryNode",
		description = "分类树节点（goods 分类键 + 追加 name/img + 递归 children）")
public class WechatFrontPageParamsCategoryNodeDoc {

	@Schema(description = "分类 ID（goods 分类行原值，字符串）", example = "34")
	public String category_id;

	@Schema(description = "分类名（goods 原键）", example = "女装")
	public String category_name;

	@Schema(description = "分类层级（goods 原值，字符串）", example = "1")
	public String category_level;

	@Schema(description = "父分类 ID（顶级为 \"0\"）", example = "0")
	public String parent_id;

	@Schema(description = "分类图（goods 原键）", example = "https://cdn.example.com/cat/1.png")
	public String image_url;

	@Schema(description = "层级（整数）", example = "1")
	public Integer level;

	@Schema(description = "是否有子分类（goods 原值）", example = "1")
	public String has_children;

	@Schema(description = "**追加键**：等于 category_name（原键存在时才有）", example = "女装")
	public String name;

	@Schema(description = "**追加键**：等于 image_url（原键存在时才有）", example = "https://cdn.example.com/cat/1.png")
	public String img;

	@ArraySchema(
			arraySchema = @Schema(description = "子分类（同构；无子分类时不输出该键）"),
			schema = @Schema(ref = "#/components/schemas/WechatFrontPageParamsCategoryNode"))
	public List<Object> children;
}
