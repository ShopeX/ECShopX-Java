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

package cn.shopex.ecshopx.promotions.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；砍价助力请求体（promotions front UserBargainsController.createBargainLog，
 * {@code @FlexibleBody(required = false) Map}）。
 *
 * <p>证据：控制器 {@code merged = toObjectMap(request)} 后 {@code putAll(body)}（同名 body 覆盖 query），
 * **随后强制覆写 5 个键**：company_id（请求属性解析）、authorizer_appid（claims.woa_appid）、
 * wxa_appid（claims.wxapp_appid）、open_id / nickname / headimgurl（claims，见 ECX-10876：助力人身份不可伪造）。
 * 因此这些键**入参传值一律无效**。
 *
 * <p>服务真正读取的业务键只有 **bargain_id 与 user_id**（user_id 是**被助力的发起人**，不是当前登录助力人）。
 */
@Schema(
		name = "PromotionsFrontBargainLogBody",
		description = "砍价助力请求体（2 个业务键；身份/appid/company_id 由服务端从 claims 与请求属性强制覆写）")
public class PromotionsFrontBargainLogBodyDoc {

	@Schema(
			description =
					"砍价活动 ID（**必填**；trim 后须为正 long）。缺失/空白 → 422「助力活动id不能为空.」；"
							+ "非数字或 ≤0 → 422「活动id格式不正确」；多条校验失败以全角逗号拼接",
			example = "12")
	public Object bargain_id;

	@Schema(
			description =
					"**被助力的发起人会员 ID**（必填；trim 后须为正 long）。缺失/空白/非数字/≤0 → 422「发起砍价活动用户id必填」。"
							+ "注意：助力人身份取自 JWT claims，与本键无关",
			example = "102")
	public Object user_id;
}