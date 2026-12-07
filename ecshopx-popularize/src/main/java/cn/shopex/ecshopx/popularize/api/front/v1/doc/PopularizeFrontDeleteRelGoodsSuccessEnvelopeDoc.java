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
 * 仅 OpenAPI 文档；删关联商品成功信封（标准 ApiResult，popularize front PromoterController.deleteRelPromoterGoods）。
 *
 * <p>证据：控制器恒 {@code Map.of("status", Boolean.TRUE)} —— data 恒 1 键 **status=true（布尔）**，
 * **与实际删除行数无关**（服务返回 void，删除 0 行同样返回 true）。
 *
 * <p>副作用（@Transactional）：{@code DELETE FROM popularize_promoter_goods WHERE company_id=? AND user_id=?
 * AND (goods_id=? | goods_id IS NULL)}；无异步、无第三方调用、无操作员日志。
 */
@Schema(name = "PopularizeFrontDeleteRelGoodsSuccessEnvelope")
public class PopularizeFrontDeleteRelGoodsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public PopularizeFrontDeleteRelGoodsDataDoc data;

	@Schema(name = "PopularizeFrontDeleteRelGoodsData")
	public static class PopularizeFrontDeleteRelGoodsDataDoc {

		@Schema(description = "恒布尔 true（删除 0 行也返回 true）", example = "true")
		public Boolean status;
	}
}