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


package cn.shopex.ecshopx.shopmenuborder.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；上传菜单文件行（JSON 数组元素，须为对象；ShopMenuUploadService.doUploadMenus 读取 14 键，其余键忽略）。
 * 与「导出平台菜单」的 file 解码行兼容（导出 20 键中 level/parent_name/isChildrenMenu/company_id/created/updated 被忽略）。
 */
@Schema(name = "ShopmenuBorderUploadFileRow")
public class ShopmenuBorderUploadFileRowDoc {

	@Schema(description = "文件内菜单ID（**仅用于 pid 映射**；新 ID 一律全表 max+1 重新分配（跨公司取最大，实现如此））", example = "101")
	public Long shopmenu_id;

	@Schema(description = "父菜单的文件内ID（经映射转为新 ID；**映射不到（父行缺失或在子行之后）→ 0 顶级**）", example = "0")
	public Long pid;

	@Schema(description = "菜单名称（asText 落主表；null → null）", example = "商品管理")
	public String name;

	@Schema(description = "路由别名（**必填非空** → 否则 422「{name}菜单唯一标识不能为空」；**导入不做 alias 冲突/父子类型校验**）", requiredMode = Schema.RequiredMode.REQUIRED, example = "goods.manage")
	public String alias_name;

	@Schema(description = "菜单 URL", example = "/goods")
	public String url;

	@Schema(description = "排序（**仅 JSON 数字才落库**，字符串数字 → null）", example = "1")
	public Integer sort;

	@Schema(description = "关联 API 串（asText）", example = "goods.list")
	public String apis;

	@Schema(description = "图标", example = "goods")
	public String icon;

	@Schema(description = "是否显示（真值 true/非零/1/yes（忽略大小写）；**缺省 false（与新增接口默认 true 不同）**；假值追加隐藏审计日志）", example = "true")
	public Object is_show;

	@Schema(description = "是否菜单项（真值判定同上；缺省 false）", example = "true")
	public Object is_menu;

	@Schema(description = "是否禁用（真值判定同上；缺省 false）", example = "false")
	public Object disabled;

	@Schema(description = "菜单版本（**仅 JSON 数字生效**，否则 1；**文件中出现的版本集合会先整版删除重建**）", example = "1")
	public Integer version;

	@Schema(description = "菜单类型名数组（须 JSON 字符串数组；值域 all/b2c/platform/standard/in_purchase；空/缺省 → [all]；逐类型 INSERT rel_type）")
	public java.util.List<String> menu_type;

	@Schema(description = "名称多语言映射（**动态语言标签键**：仅配置语言列表内的键生效（默认 zh-CN/en-CN/ar-SA/zh-TW/ja-JP/ru-RU），非空白译文写对应语言分表；非对象 → 422「name_lang 须为 JSON 对象」）",
			example = "{\"zh-CN\":\"商品管理\",\"en-CN\":\"Goods\"}")
	public java.util.Map<String, String> name_lang;
}
