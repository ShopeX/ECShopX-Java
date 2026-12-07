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

package cn.shopex.ecshopx.theme.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；C 端 Web 菜单树节点（WebMenuFrontReadService.toFrontNode，**恒 8 键**，
 * 比后管节点少 parent_id/status）。
 *
 * <p>树构建（WebMenuTreeBuilder）：parent_id null/0 → 根；父在本菜单 ID 集内 → 挂 children；
 * **父缺失的孤儿节点被丢弃**；仅 status=1 的菜单项参与，排序 parent_id → sort → id 升序。
 *
 * <p>children 为同构节点数组（**文档 schema 禁自引用**：Java 类型 List&lt;Object&gt; + ref，样例含嵌套）。
 * link_extra 为 DB JSON 文本解码的对象/数组；空白/非法 JSON/标量 → []。
 */
@Schema(name = "ThemeFrontWebMenuNode", description = "C 端 Web 菜单树节点（恒 8 键，children 递归同构）")
public class ThemeFrontWebMenuNodeDoc {

	@Schema(description = "菜单项 ID", example = "101")
	public Long id;

	@Schema(description = "菜单项显示名称", example = "首页")
	public String name;

	@Schema(description = "菜单项图片（可 null）", example = "https://example.com/menu/home.png")
	public String image_url;

	@Schema(description = "链接类型（自由字符串，缺省 url；无枚举校验）", example = "url")
	public String link_type;

	@Schema(description = "关联目标值（可 null）", example = "/index")
	public String link_value;

	@Schema(description = "链接扩展信息（DB JSON 解码为对象/数组；空白/非法/标量 → []）", example = "{}")
	public Object link_extra;

	@Schema(description = "排序（缺省 0）", example = "0")
	public Integer sort;

	@ArraySchema(
			schema = @Schema(ref = "#/components/schemas/ThemeFrontWebMenuNode"),
			arraySchema = @Schema(description = "子节点数组（同构 8 键节点；叶子为 []）"))
	public List<Object> children;
}
