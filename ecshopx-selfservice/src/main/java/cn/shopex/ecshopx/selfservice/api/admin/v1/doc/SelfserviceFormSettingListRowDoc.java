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
 * 仅 OpenAPI 文档；表单元素配置项列表行（toRow，恒 14 键）。类型证据 FormSetting 域。
 * field_title 多语言非空覆盖（country_code 缺省 zh-CN）；options DB JSON 解析（textual → 字符串；空数组/非法 → null）；image_url null → 空串。
 */
@Schema(name = "SelfserviceFormSettingListRow")
public class SelfserviceFormSettingListRowDoc {

	@Schema(description = "配置 ID", example = "1")
	public Long id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "店铺 ID（缺省 0）", example = "0")
	public Long distributor_id;

	@Schema(description = "字段标题（多语言非空覆盖）", example = "姓名")
	public String field_title;

	@Schema(description = "字段名", example = "name")
	public String field_name;

	@Schema(description = "图片字段名（可 null）", example = "null")
	public String pic_name;

	@Schema(description = "表单元素类型（text/select/radio/checkbox 等，缺省 text）", example = "text")
	public String form_element;

	@Schema(description = "状态（缺省 1；is_valid 筛选目标列）", example = "1")
	public Integer status;

	@Schema(description = "排序（缺省 1）", example = "1")
	public Integer sort;

	@Schema(description = "是否必填（Boolean，缺省 false）", example = "false")
	public Boolean is_required;

	@Schema(description = "图片 URL（null → 空串）", example = "")
	public String image_url;

	@Schema(description = "选项（DB JSON 解析：选择类为 [{value,image_url}]；textual → 字符串；空数组/非法/空白 → null）", example = "null")
	public Object options;

	@Schema(description = "创建时间（Unix 秒）", example = "1764806400")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，可 null）", example = "null")
	public Integer updated;
}
