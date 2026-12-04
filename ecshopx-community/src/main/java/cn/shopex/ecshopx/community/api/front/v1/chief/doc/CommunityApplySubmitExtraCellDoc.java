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
 * 仅 OpenAPI 文档；extra_data 单元（每个提交且非默认的自定义字段一项）。
 */
@Schema(name = "CommunityApplySubmitExtraCell")
public class CommunityApplySubmitExtraCellDoc {

	@Schema(description = "字段显示名（配置 label）", example = "微信号")
	public String label;

	@Schema(description = "提交值（radio 已归一）", example = "wx_zhangsan")
	public Object value;

	@Schema(description = "字段类型（配置 field_type int）", example = "1")
	public Integer type;
}
