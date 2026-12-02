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

package cn.shopex.ecshopx.im.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；设置店铺美洽客服配置业务/参数/激活失败包装信封（**HTTP 仍 200**）。
 * 证据：**ecshopx-im 无包级 ExceptionAdvice**，{@code GlobalExceptionHandler} 类级 @DingoResponse
 * （resource=DINGO_FIXED/badRequest=DINGO_FIXED）分支：BadRequest/Resource 均 dingoStyleError(message, 422)——
 * **固定 422 且无 code 键**（DINGO_FIXED 丢弃嵌入状态码与业务码）。
 * 文案：店铺客服渠道必填（channel 缺失/空白/非 single・multi）；店铺客服链接必填（single 且 common 缺失/空白）；
 * 未开启店铺独立客服（公司 is_distributor_open 归一非 true）；
 * **@Activated(im.meiqia.distributor.set) 失败亦走此形态**（您没有操作权限【im.meiqia.distributor.set】 / 未激活 /
 * 未激活或者被禁止登入 / 权限信息有误 / 您没有权限管理此店铺 / 帐号没有绑定角色，请联系管理员添加；
 * 中间件嵌入的 500/400002・42014・400500 被 DINGO_FIXED 覆盖为 422，无 code 键）。
 * 公司未激活（JWT company_id）走 Forbidden 包装 403（见 ImMeiqiaGetForbiddenEnvelope）。不带 fieldErrors，故无 errors 键。
 */
@Schema(
		name = "ImMeiqiaDistributorSetBizFailEnvelope",
		description = "业务/参数/激活失败包装信封（HTTP 200，data.status_code=422 固定，无 code 键；类级 DINGO_FIXED）")
public class ImMeiqiaDistributorSetBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public ImMeiqiaDistributorSetBizFailDataDoc data;

	@Schema(name = "ImMeiqiaDistributorSetBizFailData")
	public static class ImMeiqiaDistributorSetBizFailDataDoc {

		@Schema(
				description =
						"错误文案：店铺客服渠道必填 / 店铺客服链接必填 / 未开启店铺独立客服 /"
								+ " 您没有操作权限【im.meiqia.distributor.set】 / 未激活 / 未激活或者被禁止登入 /"
								+ " 权限信息有误 / 您没有权限管理此店铺 / 帐号没有绑定角色，请联系管理员添加",
				example = "店铺客服渠道必填")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200；DINGO_FIXED 丢弃嵌入码，无 code 键）", example = "422")
		public Integer status_code;
	}
}