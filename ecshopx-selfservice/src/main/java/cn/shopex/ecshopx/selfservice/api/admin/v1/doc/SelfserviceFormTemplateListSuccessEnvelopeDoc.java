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
 * 仅 OpenAPI 文档；获取表单模板列表成功信封（标准 ApiResult，FormTemplateDatalistService.getDatalist）。
 * data 恒 2 键 total_count（COUNT，Integer 钳制）+ list（14 键行，id DESC，LIMIT/OFFSET：page 空白/0 → 0 offset 钳 0；
 * **pageSize 缺省/非正/非数字 → 10**）。tem_name/tem_type：**空/0 忽略，否则原样精确 eq（非 like）**；
 * is_valid 空白/0 忽略，其他宽松前导数字 eq status。country_code 缺省 zh-CN（5 字段多语言覆盖）。只读。
 * @Activated(routeAlias="selfhelp.template.list")。
 */
@Schema(name = "SelfserviceFormTemplateListSuccessEnvelope")
public class SelfserviceFormTemplateListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 2 键）")
	public SelfserviceFormTemplateListDataDoc data;

	@Schema(name = "SelfserviceFormTemplateListData")
	public static class SelfserviceFormTemplateListDataDoc {

		@Schema(description = "总条数（COUNT）", example = "1")
		public Integer total_count;

		@Schema(description = "模板行数组（14 键；空 []）")
		public java.util.List<SelfserviceFormTemplateListRowDoc> list;
	}
}
