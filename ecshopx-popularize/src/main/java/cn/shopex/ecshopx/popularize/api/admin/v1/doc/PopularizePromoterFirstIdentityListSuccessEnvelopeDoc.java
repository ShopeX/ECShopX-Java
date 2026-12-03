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
 * 仅 OpenAPI 文档；获取推广员一级身份列表成功信封（**标准 ApiResult**，PromoterController.getFirstIdentityPromoter:1692）。
 * data 恒 2 键 total_count（Long）/list（行恒 26 键，见 PopularizePromoterFirstIdentityRow）。
 * 过滤 company_id + is_subordinates=1 + is_promoter=1 + disabled=0；**DB 分页**（MP selectPage，无显式排序）。
 * page/pageSize 非法（空白/非整数/<1）→ **不报错，直接返回 total_count=0、list=[]**。
 * 副作用：无（只读 + 会员摘要/身份名批量 lookup）；GET 不触发 @ShopLog；方法虽有 @DataPass 但本方法不做响应掩码。
 * @Activated(routeAlias="popularize.promoter.firstidentitylist")。
 */
@Schema(name = "PopularizePromoterFirstIdentityListSuccessEnvelope")
public class PopularizePromoterFirstIdentityListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public PopularizePromoterFirstIdentityListDataDoc data;

	@Schema(name = "PopularizePromoterFirstIdentityListData")
	public static class PopularizePromoterFirstIdentityListDataDoc {

		@Schema(description = "总条数（Long；分页参数非法时恒 0）", example = "1")
		public Long total_count;

		@Schema(description = "一级身份推广员行数组（恒 26 键；无数据/参数非法 []）")
		public List<PopularizePromoterFirstIdentityRowDoc> list;
	}
}