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

package cn.shopex.ecshopx.kaquan.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 等级绑定券列表成功信封（标准 ApiResult，front UserDiscountController.getCardListByBindType）。
 * 证据：{@code UserDiscountBindCardListQueryService.buildBindCardList}——
 * 触发配置（card_package_trigger WHERE company+association_id=grade_id+trigger_type=type）→ 券包（row_status=1）→
 * card_package_items give_num 聚合 → 券模板行（card_id 升序）。
 * data 恒 2 键：list（77 键行）+ total_count（**Integer，各行 give_num 之和**，非行数；无绑定 → 0）。只读。
 */
@Schema(name = "KaquanFrontBindCardListSuccessEnvelope")
public class KaquanFrontBindCardListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "绑定券列表数据（2 键）")
	public KaquanFrontBindCardListDataDoc data;

	@Schema(name = "KaquanFrontBindCardListData")
	public static class KaquanFrontBindCardListDataDoc {

		@ArraySchema(arraySchema = @Schema(description = "绑定券行列表（card_id 升序；无绑定 → []）"),
				schema = @Schema(implementation = KaquanFrontBindCardRowDoc.class))
		public List<KaquanFrontBindCardRowDoc> list;

		@Schema(description = "总数（**各行 give_num 之和**，Integer，非行数）", example = "3")
		public Integer total_count;
	}
}