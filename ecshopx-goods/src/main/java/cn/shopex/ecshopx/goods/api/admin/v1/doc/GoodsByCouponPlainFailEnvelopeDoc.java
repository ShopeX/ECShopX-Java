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
 * 仅 OpenAPI 文档；优惠券商品真实 HTTP 400/401/422 失败信封（标准 ApiResult，NON_NULL，无 data 键）。
 * 证据：goods admin ItemsController 类级与方法级均**无 @DingoResponse**（本方法），GlobalExceptionHandler 走默认分支：
 * 真实 401：UnauthorizedException「未登录」（JWT 属性缺失）；
 * 真实 400（BadRequest）：「company_id 缺失或无效」；
 * @Activated(getGoodsByCoupon.get) 失败亦走默认分支 → 真实 422 plain（嵌入 500+业务码不体现）。
 * coupon_id 非法不报错 → 成功空列表形态。
 */
@Schema(
		name = "GoodsByCouponPlainFailEnvelope",
		description = "真实 HTTP 400/401/422 标准 ApiResult（无 data；本方法无 Dingo 包装）")
public class GoodsByCouponPlainFailEnvelopeDoc {

	@Schema(description = "与真实 HTTP 状态一致：400 JWT company_id / 401 未登录 / 422 @Activated 失败", example = "401")
	public Integer code;

	@Schema(
			description = "错误文案（company_id 缺失或无效 / 未登录 / 您没有操作权限【getGoodsByCoupon.get】 / 未激活 /"
					+ " 未激活或者被禁止登入 / 权限信息有误 / 您没有权限管理此店铺 / 帐号没有绑定角色，请联系管理员添加）",
			example = "未登录")
	public String msg;
}