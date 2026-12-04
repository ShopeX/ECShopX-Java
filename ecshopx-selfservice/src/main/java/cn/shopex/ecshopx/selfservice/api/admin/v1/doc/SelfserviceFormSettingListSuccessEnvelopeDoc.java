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
 * 仅 OpenAPI 文档；获取表单元素配置项列表成功信封（标准 ApiResult，FormSettingDatalistService.getDatalist）。
 * data 恒 2 键 total_count（COUNT，Integer 钳制）+ list（14 键行，id DESC，LIMIT/OFFSET 手写分页：page 空白/0 → 0（offset 钳 0）；
 * pageSize 缺省/非正/非数字 → 20）。is_valid：空白/0 忽略；非数字 → 0 精确；其他整数精确 eq status。
 * country_code 缺省 zh-CN（field_title 多语言覆盖）。只读。@Activated(routeAlias="selfhelp.form.list")。
 */
@Schema(name = "SelfserviceFormSettingListSuccessEnvelope")
public class SelfserviceFormSettingListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 2 键）")
	public SelfserviceFormSettingListDataDoc data;

	@Schema(name = "SelfserviceFormSettingListData")
	public static class SelfserviceFormSettingListDataDoc {

		@Schema(description = "总条数（COUNT）", example = "1")
		public Integer total_count;

		@Schema(description = "配置行数组（14 键；空 []）")
		public java.util.List<SelfserviceFormSettingListRowDoc> list;
	}
}
