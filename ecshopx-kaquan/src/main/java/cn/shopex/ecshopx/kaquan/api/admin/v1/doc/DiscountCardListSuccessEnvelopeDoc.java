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
 * 仅 OpenAPI 文档；获取卡券列表成功信封（标准 ApiResult，DiscountCardController.getDiscountCardList）。
 * data 固定 {pagers:{total}, total_count, list}（{@code DiscountCardAdminListService.query}）；
 * total 与 total_count 同值（过滤后总数）；total=0 时 list=[]；分页 created DESC，page_no <1 归一 1，page_size <1 归一 20（无上界钳制）。
 * 只读查询，无写库/异步/第三方副作用。
 */
@Schema(name = "DiscountCardListSuccessEnvelope")
public class DiscountCardListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表结果")
	public DiscountCardListDataDoc data;

	@Schema(name = "DiscountCardListData")
	public static class DiscountCardListDataDoc {

		@Schema(description = "分页信息")
		public DiscountCardListPagersDoc pagers;

		@Schema(description = "过滤后总条数（与 pagers.total 同值）", example = "1")
		public Long total_count;

		@Schema(description = "卡券列表行（无数据时空数组）")
		public List<DiscountCardListRowDoc> list;
	}

	@Schema(name = "DiscountCardListPagers")
	public static class DiscountCardListPagersDoc {

		@Schema(description = "过滤后总条数", example = "1")
		public Long total;
	}
}