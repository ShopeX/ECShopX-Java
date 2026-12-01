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

package cn.shopex.ecshopx.espier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；创建配置请求字段时 radio_list 的单个选项入参（field_type=4 单选 / 5 多选时读取）。
 * 证据：{@code ConfigRequestFieldsApplicationService.makeRadioValidateCondition}（:796-816）：raw 必须为 List，
 * 每个元素必须为 Map 且 label、is_checked 非 null（缺键或 null → 422「操作失败！验证的数据格式有误！」，空字符串合法）；
 * value 被服务端覆盖为下标 i；key 等其余键原样保留（输出 radio_list 含 key/value/label/is_checked）。
 */
@Schema(
		name = "EspierRequestFieldsCreateRadioOption",
		description = "单选/多选选项入参（label、is_checked 必填非 null；value 由服务端按下标覆盖）")
public class EspierRequestFieldsCreateRadioOptionDoc {

	@Schema(description = "选项键（可选；原样保留并出现在响应 radio_list）", example = "opt1")
	public String key;

	@Schema(
			description = "选项文案（必填非 null；空字符串合法，缺键或 null → 422）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "选项一")
	public String label;

	@Schema(
			description = "是否默认选中（必填非 null；0/1，缺键或 null → 422）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "0")
	public Integer is_checked;
}