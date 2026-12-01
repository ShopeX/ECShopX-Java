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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；会员价列表成功信封（标准 ApiResult，MemberPriceController.getMemberPriceList）。
 * 证据：{@code MemberPriceListQueryService.getMemberPriceList} →
 * {@code GoodsItemsListFacadeService.buildAdminPlatformSkuListForMemberPrice}——data 恒 2 键 total_count/list；
 * 多规格（nospec false/0）按 default_item_id=seedItemId 取全部 SKU，单规格按 item_id=seedItemId；不分页（limit -1）；
 * 行附 memberGrade（见 GoodsMemberPriceListRow）。只读，无写库。
 */
@Schema(name = "GoodsMemberPriceListSuccessEnvelope")
public class GoodsMemberPriceListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public GoodsMemberPriceListDataDoc data;

	@Schema(name = "GoodsMemberPriceListData")
	public static class GoodsMemberPriceListDataDoc {

		@Schema(description = "总条数（Long；SKU 行数）", example = "1")
		public Long total_count;

		@Schema(description = "商品行（基础行 + 富化 + 药品条件键 + item_spec/item_spec_desc + memberGrade，见 GoodsMemberPriceListRow）")
		public List<GoodsMemberPriceListRowDoc> list;
	}
}