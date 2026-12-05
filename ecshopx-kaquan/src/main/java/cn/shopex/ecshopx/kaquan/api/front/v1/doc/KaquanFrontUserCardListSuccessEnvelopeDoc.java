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
 * 仅 OpenAPI 文档；H5 用户券列表成功信封（标准 ApiResult，front UserDiscountController.getUserCardList）。
 * 证据：{@code UserDiscountWxappUserCardListService.build}——data 恒 2 键 list/count；
 * **count=过滤后本页行数（list.size()），非总条数**（DB 总数仅用于决定是否查询分页，不透出）。
 * 查询：company+user_id+end_date>now（恒未过期）+可选过滤；status ASC,end_date ASC；shop_id 过滤在分页后按 rel_shops_ids 应用。只读。
 */
@Schema(name = "KaquanFrontUserCardListSuccessEnvelope")
public class KaquanFrontUserCardListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（2 键）")
	public KaquanFrontUserCardListDataDoc data;

	@Schema(name = "KaquanFrontUserCardListData")
	public static class KaquanFrontUserCardListDataDoc {

		@ArraySchema(arraySchema = @Schema(description = "用户券行列表（无命中 → []）"),
				schema = @Schema(implementation = KaquanFrontUserCardListRowDoc.class))
		public List<KaquanFrontUserCardListRowDoc> list;

		@Schema(description = "本页行数（**list.size()，shop 过滤后；非总条数**）", example = "1")
		public Integer count;
	}
}