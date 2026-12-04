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


package cn.shopex.ecshopx.selfservice.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；表单模板列表行（toRow，恒 14 键；**无 created/updated**）。类型证据 FormTemplate 域。
 * content/key_index DB JSON 解析（数组/对象/标量透传；空白/非法 → []）；
 * 多语言覆盖字段：tem_name/content/header_link_title/header_bg_pic/header_title（country_code 缺省 zh-CN）。
 */
@Schema(name = "SelfserviceFormTemplateListRow")
public class SelfserviceFormTemplateListRowDoc {

	@Schema(description = "模板 ID", example = "1")
	public Long id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "店铺 ID（缺省 0）", example = "0")
	public Long distributor_id;

	@Schema(description = "头图 URL（多语言覆盖；可 null）", example = "null")
	public String header_bg_pic;

	@Schema(description = "头部高度（字符串，可 null）", example = "null")
	public String header_height;

	@Schema(description = "模板名（多语言覆盖）", example = "报名模板")
	public String tem_name;

	@Schema(description = "模板内容（DB JSON 解析：数组/对象/标量；空白/非法 → []；多语言覆盖）", example = "[]")
	public Object content;

	@Schema(description = "状态（缺省 1；is_valid 筛选目标列）", example = "1")
	public Integer status;

	@Schema(description = "表单样式（可 null）", example = "null")
	public String form_style;

	@Schema(description = "头部链接标题（多语言覆盖；可 null）", example = "null")
	public String header_link_title;

	@Schema(description = "头部标题（多语言覆盖；可 null）", example = "null")
	public String header_title;

	@Schema(description = "底部标题（可 null）", example = "null")
	public String bottom_title;

	@Schema(description = "关键索引（DB JSON 解析；空白/非法 → []）", example = "[]")
	public Object key_index;

	@Schema(description = "模板类型（可 null）", example = "registration")
	public String tem_type;
}
