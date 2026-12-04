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
 * 仅 OpenAPI 文档；新增平台菜单请求体（**@FlexibleBody(required=false) Map**）。
 * 合并规则：JSON 请求 = 非空 query 单值参数 + body（**body 覆盖同名 query**）；非 JSON 请求仅 body（扁平解析）。
 * company_id 恒强制 0（平台级，请求传入被覆盖）。失败经控制器 catch 转 **HTTP 200 {data:{message,status_code:422}}**。
 * 副作用（TransactionTemplate）：INSERT shop_menu + 逐类型 INSERT shop_menu_rel_type + name 键存在时 UPSERT 多语言表；
 * 成功后写操作员日志（operator_logs，失败静默）。POST 触发 @ShopLog。
 */
@Schema(name = "ShopmenuBorderAddBody")
public class ShopmenuBorderAddBodyDoc {

	@Schema(description = "菜单ID（可选；提供时**作为指定主键插入**（重复主键 DB 异常 → 500）；缺省取公司内最大 ID+1（无行则 1）；非整数文本 → 422「shopmenu_id 格式错误」）")
	public Long shopmenu_id;

	@Schema(description = "父菜单ID（缺省 0=顶级；解析失败静默回退 0；非 0 时父须存在（422「上级菜单不存在」）且 is_menu=true（422「功能菜单下不能有子菜单」），且子类型须在父类型范围内（父含 all/无类型记录跳过；422「子类菜单类型范围不能超过父类」/「子类菜单类型需在父类范围内」））", example = "0")
	public Long pid;

	@Schema(description = "排序（整数；缺省/解析失败 → 1）", example = "1")
	public Integer sort;

	@Schema(description = "菜单版本（整数；缺省/解析失败 → 1；参与 alias 唯一性判定）", example = "1")
	public Integer version;

	@Schema(description = "路由别名（**必填非空** → 否则 422「菜单唯一标识不能为空」；同 version+alias 且菜单类型集合相交（任一侧含 all 即相交）→ 422「已经相同的菜单唯一标识」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "goods.manage")
	public String alias_name;

	@Schema(description = "菜单类型名数组（**须为 JSON 字符串数组**（元素非字符串/整体非数组 → 422「menu_type 须为 JSON 字符串数组」）；值域 all/b2c/platform/standard/in_purchase（未知名称映射 all）；空/缺省 → [all]；逐类型 INSERT shop_menu_rel_type）")
	public java.util.List<String> menu_type;

	@Schema(description = "菜单名称（键存在即写多语言表（请求语言）；**仅默认语种且非空白时写主表 name**（非默认语种主表 name 为 null，实现如此））", example = "商品管理")
	public String name;

	@Schema(description = "菜单 URL（键存在且非空白才落库）", example = "/goods")
	public String url;

	@Schema(description = "关联 API（键存在即落库 **toString 文本**（数组/对象亦转字符串）；null → null）", example = "goods.list,goods.get")
	public Object apis;

	@Schema(description = "图标（键存在且非空白才落库）", example = "goods")
	public String icon;

	@Schema(description = "是否显示（缺省 true；真值=布尔 true/非零数值/true/1/yes（忽略大小写）；**显式假值时追加 is_show 隐藏审计日志文件**（失败静默））", example = "true")
	public Object is_show;

	@Schema(description = "是否菜单项（缺省 true；真值判定同 is_show；false=功能项（不可挂子菜单））", example = "true")
	public Object is_menu;

	@Schema(description = "是否禁用（缺省 false；**仅字符串形式 trim 后等于 true 才禁用**（大小写敏感，1/yes 不算））", example = "false")
	public Object disabled;

	@Schema(description = "语言标签（决定名称写入的语言分表与是否写主表；缺省回退请求语言/默认）", example = "zh-CN")
	public String country_code;
}
