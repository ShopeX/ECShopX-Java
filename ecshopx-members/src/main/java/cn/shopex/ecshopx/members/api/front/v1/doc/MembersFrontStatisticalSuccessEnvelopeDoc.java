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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 会员统计成功信封（标准 ApiResult，front MembersController.getMemberStatistical）。
 * 证据：{@code WxappMemberStatisticalService.getMemberStatistical}——data 恒 3 键：
 * discount_total_count（有效优惠券数，kaquan port，Integer 截断）、point_total_count（积分余额，point port，Long）、
 * fav_total_count（**商品收藏调整后总数 + 心愿单数 + 店铺收藏数**；商品收藏按本页富化剔除失效店铺行——
 * 分页参数影响调整口径）。只读（DB + 跨模块 port lookup），无副作用；无业务失败分支。
 */
@Schema(name = "MembersFrontStatisticalSuccessEnvelope")
public class MembersFrontStatisticalSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "统计结果（恒 3 键）")
	public MembersFrontStatisticalDataDoc data;

	@Schema(name = "MembersFrontStatisticalData")
	public static class MembersFrontStatisticalDataDoc {

		@Schema(description = "有效优惠券总数（Integer；超 Integer.MAX_VALUE 截断）", example = "2")
		public Integer discount_total_count;

		@Schema(description = "积分余额（Long；point port 缺失/非法 → 0）", example = "100")
		public Long point_total_count;

		@Schema(description = "收藏总数（Long）=商品收藏数（本页富化剔除失效店铺行后）+心愿单数+店铺收藏数", example = "5")
		public Long fav_total_count;
	}
}
