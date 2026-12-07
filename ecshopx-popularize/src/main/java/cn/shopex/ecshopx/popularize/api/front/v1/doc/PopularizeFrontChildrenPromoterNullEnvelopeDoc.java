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

package cn.shopex.ecshopx.popularize.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；下级推广员 buy_type 空载荷信封（**data 省略**）。
 * 证据：PromoterController.getChildrenpromoterList —— buy_type=buy 或 not_buy 时
 * 返回 ApiResult.ok(null) → NON_NULL 序列化 → 仅 {code:200,msg:"success"}（服务查询照常执行，结果丢弃——代码现状）。
 */
@Schema(name = "PopularizeFrontChildrenPromoterNullEnvelope", description = "下级推广员 buy_type 空载荷（仅 code/msg，data 省略）")
public class PopularizeFrontChildrenPromoterNullEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;
}