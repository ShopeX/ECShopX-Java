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
 * 仅 OpenAPI 文档；表单元素配置项详情行（toDataInfoRow，恒 12 键；**较列表行少 created/updated**）。
 * field_title 多语言非空覆盖（country_code 缺省 zh-CN）；options DB JSON 解析（textual → 字符串；空数组/非法 → null）。
 */
@Schema(name = "SelfserviceFormSettingInfoRow")
public class SelfserviceFormSettingInfoRowDoc {

	@Schema(description = "配置 ID", example = "2")
	public Long id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "店铺 ID（缺省 0）", example = "0")
	public Long distributor_id;

	@Schema(description = "字段标题（多语言非空覆盖）", example = "就餐人数")
	public String field_title;

	@Schema(description = "字段名", example = "diners")
	public String field_name;

	@Schema(description = "图片字段名（可 null）", example = "null")
	public String pic_name;

	@Schema(description = "表单元素类型", example = "select")
	public String form_element;

	@Schema(description = "状态（缺省 1）", example = "1")
	public Integer status;

	@Schema(description = "排序（缺省 1）", example = "1")
	public Integer sort;

	@Schema(description = "是否必填（Boolean）", example = "false")
	public Boolean is_required;

	@Schema(description = "图片 URL（null → 空串）", example = "")
	public String image_url;

	@Schema(description = "选项（DB JSON 解析；选择类 [{value,image_url}]；textual → 字符串；空数组/非法 → null）", example = "null")
	public Object options;
}
