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
 * 仅 OpenAPI 文档；更新平台菜单请求体（**@FlexibleBody(required=false) Map**；合并规则同新增：JSON query+body（body 优先），非 JSON 仅 body）。
 * company_id 恒强制 0。**逐键 has-key 语义：键存在才更新对应列**；updated 恒置 now。
 * 失败经控制器 catch → HTTP 200 {data:{message,status_code:422}}。副作用（TransactionTemplate）：UPDATE shop_menu +
 * alias 非空白时 rel_type 先删后插 + name 键存在时多语言 UPSERT；成功后写操作员日志（失败静默）。PUT 触发 @ShopLog。
 */
@Schema(name = "ShopmenuBorderUpdateBody")
public class ShopmenuBorderUpdateBodyDoc {

	@Schema(description = "菜单ID（**必填>0**；缺失/null/空白/非整数/≤0 → 422「缺少必填字段: shopmenu_id」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "101")
	public Long shopmenu_id;

	@Schema(description = "路由别名（可选；**非空白时触发类型重建与冲突校验**：同 version+alias 类型相交（排除自身）→ 422「已经相同的菜单唯一标识」；记录不存在 → 422「无此菜单可更改」；此时 **version 键必须提供且非空白**（否则 422「缺少必填字段: version」）；新类型须在父类型范围内且覆盖全部子级类型（各 422 文案））", example = "goods.manage")
	public String alias_name;

	@Schema(description = "菜单版本（alias_name 非空白时**必填**；整数解析失败 → 422「version 格式错误」；键存在即更新）", example = "1")
	public Integer version;

	@Schema(description = "菜单类型名数组（仅 alias_name 非空白时解析并**整体重建 rel_type**（先删后插）；须 JSON 字符串数组；值域同新增；空 → [all]）")
	public java.util.List<String> menu_type;

	@Schema(description = "菜单名称（键存在即更新多语言表；**仅默认语种同时更新主表 name**（非默认语种主表不变））", example = "商品管理（改）")
	public String name;

	@Schema(description = "菜单 URL（键存在即更新（null 落 null））", example = "/goods-v2")
	public String url;

	@Schema(description = "排序（键存在时整数解析；失败 → 422「sort 格式错误」）", example = "2")
	public Integer sort;

	@Schema(description = "父菜单ID（键存在即更新；整数解析失败 → 422「pid 格式错误」；null → 0；**不校验新父存在性/类型（实现如此）**）", example = "0")
	public Long pid;

	@Schema(description = "关联 API（键存在即更新 toString 文本；null 落 null）", example = "goods.list")
	public Object apis;

	@Schema(description = "图标（键存在即更新）", example = "goods-new")
	public String icon;

	@Schema(description = "是否显示（键存在即更新；真值 true/非零/1/yes；**由显示改隐藏时追加审计日志文件**）", example = "true")
	public Object is_show;

	@Schema(description = "是否菜单项（键存在即更新；真值判定同 is_show）", example = "true")
	public Object is_menu;

	@Schema(description = "是否禁用（键存在即更新；仅 trim 后字符串 true 才禁用）", example = "false")
	public Object disabled;

	@Schema(description = "语言标签（决定名称写入语言分表与是否更新主表）", example = "zh-CN")
	public String country_code;
}
