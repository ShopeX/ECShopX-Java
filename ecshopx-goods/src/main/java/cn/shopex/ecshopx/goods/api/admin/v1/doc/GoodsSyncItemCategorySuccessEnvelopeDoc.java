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
 * 仅 OpenAPI 文档；同步分类成功信封（标准 ApiResult，SyncFromOmeController.syncItemCategory）。
 * data 固定 {status:true}（Map.of("status", true)），仅表示同步任务已入队，不代表同步完成。
 * 副作用（异步）：{@code OmeItemCategorySyncFacade.enqueueSync} → {@code GetItemsCategoryFromOmeJobDispatchPublisherImpl}
 * → DispatchFacade.dispatchJob(GET_ITEMS_CATEGORY_FROM_OME, {company_id,distributor_id=0},
 * ASYNC/REDIS/slow 队列/平台默认重试)；消费端 {@code OmeItemCategoryFromOmeSyncRunner.consumeQueuedSync}：
 * 公司未开启 is_openapi_open 时跳过；否则调 OME category.getList，成功（rsp=succ 且 count>0）时
 * 构建分类树并 {@code ItemsCategorySaveService.saveItemsCategory(companyId, 0, roots)} 持久化。
 * 本端点不同步写库；类级 @ShopLog 于非 GET 完成后写操作员日志。
 */
@Schema(name = "GoodsSyncItemCategorySuccessEnvelope")
public class GoodsSyncItemCategorySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "入队结果")
	public GoodsSyncItemCategoryDataDoc data;

	@Schema(name = "GoodsSyncItemCategoryData")
	public static class GoodsSyncItemCategoryDataDoc {

		@Schema(description = "固定 true（分类同步任务已入队）", example = "true")
		public Boolean status;
	}
}