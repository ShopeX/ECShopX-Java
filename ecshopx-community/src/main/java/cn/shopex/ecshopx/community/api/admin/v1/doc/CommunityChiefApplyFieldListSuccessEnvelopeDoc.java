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

package cn.shopex.ecshopx.community.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；配置字段列表成功信封，对应
 * {@code ConfigRequestFieldsApplicationService.listPaginatedForAdmin}：
 * data={total_count,list:[行 24 键（同创建/修改，见 CommunityChiefApplyFieldRow）]}；
 * id 倒序；行文案按语言切片（item_multi_lang_mod_lang_{lang} 覆盖 label/validate_condition/alert_required_message）。
 */
@Schema(name = "CommunityChiefApplyFieldListSuccessEnvelope")
public class CommunityChiefApplyFieldListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分页结果（total_count + list 两键）")
	public CommunityChiefApplyFieldListDataDoc data;

	@Schema(name = "CommunityChiefApplyFieldListData")
	public static class CommunityChiefApplyFieldListDataDoc {

		@Schema(description = "匹配总数（company+module_type=2+distributor 维度全量）", example = "1")
		public Long total_count;

		@ArraySchema(
				schema = @Schema(implementation = CommunityChiefApplyFieldWriteSuccessEnvelopeDoc.CommunityChiefApplyFieldRowDoc.class),
				arraySchema = @Schema(description = "配置字段行（24 键；id 倒序；文案按语言切片覆盖）"))
		public List<CommunityChiefApplyFieldWriteSuccessEnvelopeDoc.CommunityChiefApplyFieldRowDoc> list;
	}
}