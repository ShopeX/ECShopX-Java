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
import java.util.List;

/**
 * 仅 OpenAPI 文档；删除限购商品成功信封（标准 ApiResult，LimitPromotionsController.deleteLimitItem）。
 * **data 恒 [true]（List&lt;Boolean&gt; 单元素）**——DELETE 幂等，无匹配行也返回 [true]（不校验删除行数）。
 * 副作用：DELETE promotions_limit_item WHERE company_id+distributor_id+item_id（**不含 limit_id/path**，可能跨活动误删同店铺同商品行）；
 * 无事务注解、无异步任务。DELETE 触发 @ShopLog。@Activated(routeAlias="promotions.limit_item.delete")。
 */
@Schema(name = "PromotionsLimitItemDeleteSuccessEnvelope")
public class PromotionsLimitItemDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒单元素数组 [true]；无匹配行亦然）", example = "[true]")
	public List<Boolean> data;
}