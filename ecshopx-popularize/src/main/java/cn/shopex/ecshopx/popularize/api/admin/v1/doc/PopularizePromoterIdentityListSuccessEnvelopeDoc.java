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
 * 仅 OpenAPI 文档；获取推广员身份列表成功信封（**标准 ApiResult**，PromoterIdentityController.getPromoteridentityList）。
 * data 恒 2 键 total_count（Long，COUNT 全公司）/list（行恒 7 键，与详情同形，复用 PopularizePromoterIdentityInfoRow）。
 * 分页（PromoterIdentityQueryService.getPromoteridentityList:57-96）：page/pageSize 经 request.getParameter 读取
 * （query 或 form 参数均可），LeadingNumberParser 前导数字解析（缺失→1/20，无前导数字→0）；
 * **pageSize≤0 → 不分页返回全量**；否则 LIMIT pageSize OFFSET (page-1)*pageSize（page≤0 产生负 OFFSET → DB 异常真实 500）。
 * 无显式排序。副作用：无（只读）；GET 不触发 @ShopLog；方法有 @DataPass 但本方法不做响应掩码。
 * @Activated(routeAlias="popularize.promoter.identity.list")。
 */
@Schema(name = "PopularizePromoterIdentityListSuccessEnvelope")
public class PopularizePromoterIdentityListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public PopularizePromoterIdentityListDataDoc data;

	@Schema(name = "PopularizePromoterIdentityListData")
	public static class PopularizePromoterIdentityListDataDoc {

		@Schema(description = "总条数（Long，全公司身份数，不受分页影响）", example = "1")
		public Long total_count;

		@Schema(description = "身份行数组（恒 7 键；无数据 []）")
		public List<PopularizePromoterIdentityInfoRowDoc> list;
	}
}