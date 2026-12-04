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
 * 仅 OpenAPI 文档；更新侧边栏请求体（@FlexibleBody(required=false) Map；JSON 与表单/query 双通道合并，body 可缺省=空更新）。
 * 白名单列（键存在且非 null 才生效）：regionauth_id/name/pages/disabled/setting；company_id 恒强制为 JWT 值（body 传值被覆盖）；未知键忽略。
 * name：String.valueOf 后 trim 空白 → 422「名称不能为空」（i18n theme.pages_sidebar.name_required）。
 * pages：数组（元素仅字符串/整数，null 跳过；全空 → 422「关联页面不能为空」；非法元素 → 422「关联页面数组元素须为字符串或整数」）或逗号串（全空白 → 同「不能为空」）；其他类型 → 422「关联页面须为数组或字符串」。
 * 数组归一化存「,tok1,tok2,」；非空 pages 触发同公司+区域启用行冲突校验（排除自身）→ 422「{页面token列表}不可以重复配置」。
 * disabled：字符串 true（忽略大小写）/Boolean/Number!=0 → true，其余 parseBoolean。regionauth_id：>0 取值否则 0。
 */
@Schema(name = "ThemeSideBarUpdateBody")
public class ThemeSideBarUpdateBodyDoc {

	@Schema(description = "名称（提供且非 null 时 trim 必填；空白 → 422「名称不能为空」）", example = "首页侧边栏（改）")
	public String name;

	@Schema(description = "关联页面（字符串数组或逗号串；数组存「,a,b,」；非空触发同区域冲突校验）", example = "[\"index\",\"goods_detail\"]")
	public Object pages;

	@Schema(description = "是否禁用（true/\"true\"/非0数字 → true；其余 parseBoolean）", example = "false")
	public Object disabled;

	@Schema(description = "区域ID（>0 取值，否则/非法 → 0）", example = "0")
	public Object regionauth_id;

	@Schema(description = "设置 JSON 文本（String.valueOf 原样存；null 键不更新）", example = "{\"items\":[{\"text\":\"客服\",\"type\":\"contact\"}]}")
	public Object setting;

	@Schema(description = "公司ID（**恒被 JWT company_id 覆盖**，body 传值无效）", example = "1")
	public Long company_id;
}
