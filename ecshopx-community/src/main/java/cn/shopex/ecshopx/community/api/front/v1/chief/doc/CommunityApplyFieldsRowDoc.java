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


package cn.shopex.ecshopx.community.api.front.v1.chief.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；申请字段元素（toSettingFormatFromHandledRow 恒 13 键；仅 is_open=true 行，key_name 去重，id DESC）。
 * element_type 映射：1 input/2 numeric/3 date/4 select/5 checkbox/6 mobile/7 image（未知 input）。is_default 取 is_preset。
 * range：number/date → 对象数组（{start,end}），其他 []；select：radio → {value:label} 动态键 map，其他 []；checkbox：checkbox → [{name,ischecked}]，其他 []。
 */
@Schema(name = "CommunityApplyFieldsRow")
public class CommunityApplyFieldsRowDoc {

	@Schema(description = "字段显示名（label，多语言切片后）", example = "微信号")
	public String name;

	@Schema(description = "字段键（key_name；申请提交时作为请求键）", example = "wechat_no")
	public String key;

	@Schema(description = "开启（本列表恒 true）", example = "true")
	public Boolean is_open;

	@Schema(description = "必填", example = "false")
	public Boolean is_required;

	@Schema(description = "可编辑", example = "true")
	public Boolean is_edit;

	@Schema(description = "默认字段（is_preset；true 时提交值不进 extra_data）", example = "false")
	public Boolean is_default;

	@Schema(description = "元素类型（input/numeric/date/select/checkbox/mobile/image）", example = "input")
	public String element_type;

	@Schema(description = "字段类型（1 text/2 number/3 date/4 radio/5 checkbox/6 mobile/7 image）", example = "1")
	public Integer field_type;

	@Schema(description = "必填提示（alert_required_message）", example = "")
	public String required_message;

	@Schema(description = "格式提示（alert_validate_message）", example = "")
	public String validate_message;

	@Schema(description = "范围（number/date → [{start,end}]；其他 []）", example = "[]")
	public java.util.List<Object> range;

	@Schema(description = "单选选项（radio → {value:label} 动态键 map；其他 []；样例键为配置 value）", example = "{\"1\":\"选项一\",\"2\":\"选项二\"}")
	public Object select;

	@Schema(description = "多选项（checkbox → [{name,ischecked}]；其他 []）", example = "[]")
	public java.util.List<Object> checkbox;
}
