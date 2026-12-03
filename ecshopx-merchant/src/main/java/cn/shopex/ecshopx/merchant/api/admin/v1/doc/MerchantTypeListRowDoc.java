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

package cn.shopex.ecshopx.merchant.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；商户类型树行（12 属性；children 为条件键）。
 * 证据：{@code MerchantTypeListQueryService.toRowMap}（:99-112，10 键，类型来自 {@code MerchantType} 域）
 * + getTree（:114-156）：追加 cur_level（树深 0 起）、sort 转 int；**level==2 恒移除 children 键**；
 * is_show_children=false 且 children 为空时移除 children 键；其余保留（可为 []）。
 * name 经多语言解析（MerchantTypeOutsideLangReadService.resolveName：译文非空取译文，否则原名；语言优先级 country_code → Accept-Language → zh-CN）。
 * is_show 输出 Integer 1/0（布尔转换）。children 自引用 → 字段用 List&lt;Object&gt; + ref 指向本 schema（避免 Jackson/springdoc 栈溢出）。
 */
@Schema(name = "MerchantTypeListRow")
public class MerchantTypeListRowDoc {

	@Schema(description = "类型 ID", example = "1")
	public Long id;

	@Schema(description = "公司 ID（nullable）", example = "1")
	public Long company_id;

	@Schema(description = "类型名称（多语言译文非空时取译文，否则库内原名）", example = "示例类型")
	public String name;

	@Schema(description = "父级 ID（0 为顶级）", example = "0")
	public Long parent_id;

	@Schema(description = "路径（null → \"0\"；顶级=自身 ID，子级=父 path+\",\"+自身 ID）", example = "1")
	public String path;

	@Schema(description = "排序（Integer；null → 0；getTree 统一转 int）", example = "0")
	public Integer sort;

	@Schema(description = "层级（Integer；null → 1；顶级 1 / 二级 2）", example = "1")
	public Integer level;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒；null → 0）", example = "1700000000")
	public Integer updated;

	@Schema(description = "是否显示（Integer 1/0，布尔转换）", example = "1")
	public Integer is_show;

	@Schema(description = "当前树深（0 起；顶级 0，子级递增）", example = "0")
	public Integer cur_level;

	@Schema(
			description =
					"**条件键**：子类型数组（元素同本行结构）。level==2 恒无此键；is_show_children=false 且无子级时无此键；其余保留（可为 []）")
	@ArraySchema(schema = @Schema(ref = "#/components/schemas/MerchantTypeListRow"))
	public List<Object> children;
}