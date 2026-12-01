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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取配置的请求字段列表成功信封（**标准 ApiResult**，{@code ApiResult.ok({total_count,list})}，
 * ConfigRequestFieldsController:122-124）。data 恒 2 键 total_count + list（字段行 24 键）。
 * 证据：{@code ConfigRequestFieldsApplicationService.listEspierAdminPaginated}（:261-303）selectCount/selectList → entityToRowMap + 多语言 + handleData；按 id DESC。
 * 副作用：checkIsNeedInit 可能初始化默认字段（写库）+ 只读分页查询。@Activated(routeAlias="espier.config.request_fields.get")。
 */
@Schema(name = "EspierRequestFieldsListSuccessEnvelope")
public class EspierRequestFieldsListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键 total_count + list）")
	public EspierRequestFieldsListDataDoc data;

	@Schema(name = "EspierRequestFieldsListData")
	public static class EspierRequestFieldsListDataDoc {

		@Schema(description = "字段总数（selectCount）", example = "1")
		public Long total_count;

		@ArraySchema(
				schema = @Schema(implementation = EspierRequestFieldsListRowDoc.class),
				arraySchema = @Schema(description = "配置字段行数组（按 id DESC；空则 []）"))
		public List<EspierRequestFieldsListRowDoc> list;
	}
}