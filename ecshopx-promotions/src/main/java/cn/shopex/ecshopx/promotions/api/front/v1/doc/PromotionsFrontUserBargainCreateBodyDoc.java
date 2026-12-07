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
 * 仅 OpenAPI 文档；参与砍价（POST）请求体。
 *
 * <p>证据：{@code @FlexibleBody(required = false) Map<String,Object> body} →
 * {@code merged = toObjectMap(request)} 后 {@code putAll(body)}（**body 覆盖同名 query**），
 * 随后**只读 {@code bargain_id} 一个键**：{@code String.valueOf(raw).trim()}。
 *
 * <p>其余入参不由请求提供：{@code company_id} 取请求属性；{@code authorizer_appid}/{@code wxa_appid}
 * 取 claims 的 {@code woa_appid}/{@code wxapp_appid}；{@code user_id} 取 claims.user_id。
 *
 * <p>**与「砍价详情」GET 不同**：本端点用 {@code Long.parseLong} 严格解析，
 * **非数字/≤0 一律视为查无活动**（不取前导数字），错误文案里回显原始入参串。
 */
@Schema(
		name = "PromotionsFrontUserBargainCreateBody",
		description = "参与砍价请求体（只读 bargain_id 一键；body 覆盖同名 query）")
public class PromotionsFrontUserBargainCreateBodyDoc {

	@Schema(
			description =
					"砍价活动 ID（**唯一被读取的键**；正整数或数字串，严格 Long.parseLong）。"
							+ "缺失/空白/非数字/≤0 → 嵌入 422「bargain_id为{原串}的砍价活动不存在！」。"
							+ "**同名 query 等价，body 优先**",
			example = "12")
	public Object bargain_id;
}