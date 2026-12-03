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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；会员签到阶梯券候选成功信封（标准 ApiResult，MemberSignInController.listCouponCandidates）。
 * data 恒 4 键 list/total_count/page/page_size；行恒 5 键。
 * **total_count=当前页过滤后行数（list.size()），非 DB 总数**——库存≤0 的卡在分页后剔除，页内可少于 page_size。
 * SQL 过滤：company + kq_status=0 + end_date null/0/>now + title LIKE（转义）；card_id DESC；DB 分页后再按剩余库存过滤。
 * 副作用：无（只读 + 已发放数 COUNT）；GET 不触发 @ShopLog。@Activated(routeAlias="promotions.member_signin.coupons.candidates")。
 */
@Schema(name = "PromotionsMemberSigninCouponCandidateSuccessEnvelope")
public class PromotionsMemberSigninCouponCandidateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "候选数据（恒 4 键）")
	public PromotionsMemberSigninCouponCandidateDataDoc data;

	@Schema(name = "PromotionsMemberSigninCouponCandidateData")
	public static class PromotionsMemberSigninCouponCandidateDataDoc {

		@Schema(description = "候选券行数组（恒 5 键；库存≤0 已剔除；无数据 []）")
		public List<PromotionsMemberSigninCouponCandidateRowDoc> list;

		@Schema(description = "**当前页过滤后行数（list.size()，非 DB 总数）**", example = "1")
		public Integer total_count;

		@Schema(description = "页码回显（解析后 ≥1）", example = "1")
		public Integer page;

		@Schema(description = "每页条数回显（解析后 1-100，缺省 20）", example = "20")
		public Integer page_size;
	}
}