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

package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；推广员直属下级列表成功信封（**标准 ApiResult**，PromoterController.getPromoterchildrenList:363）。
 * data 恒 2 键 total_count（Long）/list（行 30 键基础，上限 32，见 PopularizePromoterChildRow）。
 * 过滤 company_id+pid=parentPromoterId；created DESC；**内存分页**（全量 SELECT 后 subList）。
 * DataPass 属性真值 → mobile/pmobile maskMobile、username/nickname maskTruename（末位保留）。副作用：无（只读 + 会员/微信/统计批量 lookup）；GET 不触发 @ShopLog。
 * @Activated(routeAlias="popularize.promoter.children.list")。
 */
@Schema(name = "PopularizePromoterChildrenSuccessEnvelope")
public class PopularizePromoterChildrenSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public PopularizePromoterChildrenDataDoc data;

	@Schema(name = "PopularizePromoterChildrenData")
	public static class PopularizePromoterChildrenDataDoc {

		@Schema(description = "总条数（Long）", example = "1")
		public Long total_count;

		@Schema(description = "直属下级行数组（30 键基础，上限 32；无数据 []）")
		public List<PopularizePromoterChildRowDoc> list;
	}
}