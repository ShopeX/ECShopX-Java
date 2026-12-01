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

/**
 * 仅 OpenAPI 文档；可售商品列表真实 HTTP 401 失败信封（标准 ApiResult，NON_NULL，无 data 键）。
 * 证据：DualJwtSupport.claims（POS/Operator JWT）均缺失 → UnauthorizedException「未登录」（控制器与 facade 各校验一次）；
 * 本方法与类级均无 @DingoResponse，GoodsAdminV1ExceptionAdvice 不处理 UnauthorizedException，
 * GlobalExceptionHandler.handleUnauthorized 默认分支 → 真实 401 ApiResult.fail(401,msg)。
 * 注意：业务 BadRequest/Resource 不走本形态（GoodsAdminV1ExceptionAdvice 包装为 HTTP 200，见
 * GoodsItemsOnsaleListBizFailEnvelope）；过滤器/拦截器 401 为 Dingo 信封（见 CompanysAuthFailDingoEnvelope）；
 * 公司禁用 ForbiddenException 为真实 403（见 CompanysForbiddenPlainEnvelope）。
 */
@Schema(
		name = "GoodsItemsOnsaleListPlainFailEnvelope",
		description = "真实 HTTP 401 标准 ApiResult（无 data；UnauthorizedException，无 Dingo 包装）")
public class GoodsItemsOnsaleListPlainFailEnvelopeDoc {

	@Schema(description = "与真实 HTTP 状态一致，固定 401", example = "401")
	public Integer code;

	@Schema(description = "错误文案，固定 未登录", example = "未登录")
	public String msg;
}