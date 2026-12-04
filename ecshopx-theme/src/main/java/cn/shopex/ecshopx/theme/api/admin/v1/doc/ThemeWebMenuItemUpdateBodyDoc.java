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


package cn.shopex.ecshopx.theme.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；编辑 Web 菜单项请求体（@FlexibleBody(required=false) Map；JSON 与表单/query 双通道合并；body 可缺省=空更新仅刷 updated_at）。
 * **containsKey 即生效（null 值也参与归一化）**；未知键忽略。8 键：parent_id/name/image_url/link_type/link_value/link_extra/sort/status。
 * parent_id：toLong（null/非法→0）；等于自身 → 422「parent_id 不能指向自身」；>0 且同菜单无此父 → 422「父级菜单项不存在」（**不防深层环**）。
 * name：String.valueOf trim 空 → 422「菜单项名称不能为空」。image_url：trim 空→null。link_type：trim 空→url（无枚举）。link_value：空串→null（不 trim）。
 * link_extra：null→null；字符串 trim 非空白原样存否则 null；Map/List 序列化存；标量→null。sort/status：toInt（null/非法→0，无枚举校验）。
 */
@Schema(name = "ThemeWebMenuItemUpdateBody")
public class ThemeWebMenuItemUpdateBodyDoc {

	@Schema(description = "父菜单项ID（toLong null/非法→0=顶级；=自身 → 422；>0 无此父 → 422「父级菜单项不存在」）", example = "0")
	public Object parent_id;

	@Schema(description = "菜单项名称（提供键即校验：trim 空 → 422「菜单项名称不能为空」）", example = "首页（改）")
	public String name;

	@Schema(description = "菜单项图片（trim 空 → null）", example = "https://example.com/menu/home.png")
	public String image_url;

	@Schema(description = "链接类型（trim 空 → url；自由字符串无枚举）", example = "url")
	public String link_type;

	@Schema(description = "关联目标值（空串 → null；不 trim）", example = "/index")
	public String link_value;

	@Schema(description = "链接扩展信息（字符串原样/对象数组序列化；null/标量/空白串 → null）", example = "{}")
	public Object link_extra;

	@Schema(description = "排序（toInt null/非法 → 0）", example = "1")
	public Object sort;

	@Schema(description = "状态（toInt null/非法 → 0；1=启用 0=禁用，无枚举校验）", example = "1")
	public Object status;
}
