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
 * 仅 OpenAPI 文档；关联商品成功信封（标准 ApiResult，popularize front PromoterController.relPromoterGoods）。
 *
 * <p>证据：控制器恒 {@code Map.of("status", Boolean.TRUE)} —— data 恒 1 键 **status=true（布尔）**，
 * **与是否真的插入无关**（服务返回 void；已存在或 goods_id 无效导致未插入时同样返回 true）。
 *
 * <p>副作用（@Transactional）：查重 {@code SELECT … WHERE company_id+user_id+(goods_id=? | IS NULL) LIMIT 1}；
 * 无命中且 goods_id 解析为正 → {@code INSERT popularize_promoter_goods(company_id,user_id,goods_id,created)}。
 * 无异步、无第三方调用、无操作员日志。
 */
@Schema(name = "PopularizeFrontRelGoodsSuccessEnvelope")
public class PopularizeFrontRelGoodsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public PopularizeFrontRelGoodsDataDoc data;

	@Schema(name = "PopularizeFrontRelGoodsData")
	public static class PopularizeFrontRelGoodsDataDoc {

		@Schema(description = "恒布尔 true（已存在或 goods_id 无效未插入时同样为 true）", example = "true")
		public Boolean status;
	}
}