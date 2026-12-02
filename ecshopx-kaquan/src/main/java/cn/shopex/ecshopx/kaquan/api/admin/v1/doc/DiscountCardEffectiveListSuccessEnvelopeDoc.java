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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取有效卡券列表成功信封（标准 ApiResult，DiscountCardController.getEffectiveDiscountCardList）。
 * data 固定 {total_count, list}（{@code DiscountCardEffectiveListService.query}；**无 pagers 包装**）；
 * total_count 为过滤后总数；total=0 时 list=[]；分页 created DESC，page_no <1 归一 1，page_size <1 归一 20（无上界钳制）。
 * 有效过滤：source_id=JWT distributor_id 精确匹配，且 (date_type∈{FIX_TERM,LONG} 且 end_date=0) 或 end_date>now。
 * 只读查询，无写库/异步/第三方副作用。
 */
@Schema(name = "DiscountCardEffectiveListSuccessEnvelope")
public class DiscountCardEffectiveListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表结果")
	public DiscountCardEffectiveListDataDoc data;

	@Schema(name = "DiscountCardEffectiveListData")
	public static class DiscountCardEffectiveListDataDoc {

		@Schema(description = "过滤后总条数", example = "1")
		public Long total_count;

		@Schema(description = "有效卡券列表行（无数据时空数组）")
		public List<DiscountCardEffectiveListRowDoc> list;
	}
}