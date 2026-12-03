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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；创建限购成功信封（标准 ApiResult，LimitPromotionsController.create）。
 * data 恒 19 键（buildResponseMap，见 PromotionsLimitCreateRow）。
 * 副作用（@Transactional）：INSERT promotions_limit + 多语言 limit_name UPSERT（请求语种表）+
 * use_bound=2 时 INSERT limit_category 行 + global 限购逐商品/类目/标签/品牌 INSERT promotions_limit_item（distributor_id=0）；
 * 跨活动冲突校验（团购/秒杀 normal/砍价/既有限购）失败 → 422 回滚。**无异步任务派发**。POST 触发 @ShopLog。
 * @Activated(routeAlias="promotions.limit.create")。
 */
@Schema(name = "PromotionsLimitCreateSuccessEnvelope")
public class PromotionsLimitCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "创建结果行（恒 19 键）")
	public PromotionsLimitCreateRowDoc data;
}