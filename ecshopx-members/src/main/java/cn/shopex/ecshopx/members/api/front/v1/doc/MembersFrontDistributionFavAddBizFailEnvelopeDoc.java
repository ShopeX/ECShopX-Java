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
 * 仅 OpenAPI 文档；H5 收藏店铺业务失败信封（**HTTP 仍 200**，MembersFrontV1ExceptionAdvice：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 固定文案（证据 MembersController.addDistributionFav / MemberDistributionFavAddService.addDistributionFav）：
 * 没有选择收藏的店铺（path distributor_id trim 后空白）；
 * 店铺信息有误（非 Long 数字串，或 distribution_distributor 主键未命中——不按 company 过滤、不校验 is_valid）。
 * 鉴权失败 → 真实 401/403（MembersFrontUnauthorizedDingoEnvelope / MembersFrontDisabled403Envelope）。
 */
@Schema(
		name = "MembersFrontDistributionFavAddBizFailEnvelope",
		description = "收藏店铺业务失败信封（HTTP 200，data.status_code=422）")
public class MembersFrontDistributionFavAddBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontDistributionFavAddBizFailDataDoc data;

	@Schema(name = "MembersFrontDistributionFavAddBizFailData")
	public static class MembersFrontDistributionFavAddBizFailDataDoc {

		@Schema(description = "错误文案：没有选择收藏的店铺 / 店铺信息有误", example = "店铺信息有误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
