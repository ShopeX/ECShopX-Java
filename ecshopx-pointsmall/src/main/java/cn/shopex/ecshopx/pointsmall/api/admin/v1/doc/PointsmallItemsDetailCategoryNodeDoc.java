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
 * 仅 OpenAPI 文档；商品详情 item_category_main 树节点（ItemsCategoryRowMaps.putListRow 25 键〔字符串标量〕
 * + ItemsCategoryPathByItemService.buildTree level + 条件 children，**27 键上限**）。
 * **children 树形键用 List&lt;Object&gt; 防自引用**（元素结构同本 schema，见 description）。
 * 主类目路径（requireMainCategory=true）：锚点非主类目 → item_category_main=[]。
 */
@Schema(name = "PointsmallItemsDetailCategoryNode")
public class PointsmallItemsDetailCategoryNodeDoc {

	@Schema(description = "类目 ID（字符串化）", example = "1")
	public String category_id;

	@Schema(description = "公司 ID（字符串化）", example = "1")
	public String company_id;

	@Schema(description = "类目名", example = "示例类目")
	public String category_name;

	@Schema(description = "类目编码", example = "")
	public String category_code;

	@Schema(description = "父类目 ID（字符串化）", example = "0")
	public String parent_id;

	@Schema(description = "类目层级（字符串化；缺省 1）", example = "1")
	public String category_level;

	@Schema(description = "是否主类目（0/1 字符串）", example = "1")
	public String is_main_category;

	@Schema(description = "前台显示（0/1 字符串；缺省 1）", example = "1")
	public String is_show_front;

	@Schema(description = "路径（逗号祖先链；缺省 0）", example = "0")
	public String path;

	@Schema(description = "店铺 ID（字符串化）", example = "0")
	public String distributor_id;

	@Schema(description = "排序（字符串化）", example = "0")
	public String sort;

	@Schema(description = "参数模板", example = "")
	public String goods_params;

	@Schema(description = "规格模板", example = "")
	public String goods_spec;

	@Schema(description = "类目图", example = "")
	public String image_url;

	@Schema(description = "跨境税率", example = "")
	public String crossborder_tax_rate;

	@Schema(description = "创建时间（字符串化；缺省 0）", example = "1700000000")
	public String created;

	@Schema(description = "更新时间（字符串化；缺省 0）", example = "1700000000")
	public String updated;

	@Schema(description = "自定义页 ID", example = "")
	public String customize_page_id;

	@Schema(description = "佣金比例（字符串化；缺省 0）", example = "0")
	public String commission_ratio;

	@Schema(description = "淘宝类目 ID", example = "0")
	public String category_id_taobao;

	@Schema(description = "淘宝父类目 ID", example = "0")
	public String parent_id_taobao;

	@Schema(description = "淘宝类目信息", example = "")
	public String taobao_category_info;

	@Schema(description = "发票税率 ID（可 null）", example = "null")
	public String invoice_tax_rate_id;

	@Schema(description = "发票税率", example = "")
	public String invoice_tax_rate;

	@Schema(description = "区域授权 ID", example = "0")
	public String regionauth_id;

	@Schema(description = "树层级（int，根 0）", example = "0")
	public Integer level;

	@Schema(description = "【条件键】子类目数组（元素同构本 schema；level=3 类目移除本键；空子且非主类目条件移除）", example = "[]")
	public List<Object> children;

}
