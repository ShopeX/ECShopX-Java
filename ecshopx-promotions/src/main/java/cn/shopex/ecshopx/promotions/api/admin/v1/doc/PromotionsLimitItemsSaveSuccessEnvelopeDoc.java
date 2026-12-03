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
 * 仅 OpenAPI 文档；保存限购商品成功信封（标准 ApiResult，LimitPromotionsController.saveLimitItems）。
 * **data 恒 ["success"]（List&lt;String&gt; 单元素，非对象）**——即使部分行软失败也返回 success（错误进 error_desc，见错误下载端点）。
 * 副作用（@Transactional）：逐有效行 DELETE 既有同 limit+distributor+item 行 → 同时段重叠检查（跨活动）→ INSERT promotions_limit_item
 * （item_type 恒 normal、item_name/pics/spec=""、price=0、时间=活动起止）；UPDATE promotions_limit
 * error_desc（分号 join，≤101 条）/valid_item_num/updated（page=1 另写 total_item_num=total_count）。无异步任务。POST 触发 @ShopLog。
 * @Activated(routeAlias="promotions.limit_items.save")。
 */
@Schema(name = "PromotionsLimitItemsSaveSuccessEnvelope")
public class PromotionsLimitItemsSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒单元素数组 [\"success\"]；行级错误不改变此值）", example = "[\"success\"]")
	public List<String> data;
}