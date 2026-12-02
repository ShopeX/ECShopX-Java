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
 * 仅 OpenAPI 文档；聚水潭上传商品成功响应（**非标准 ApiResult**，JushuitanController.uploadItems）。
 * 证据：方法直接返回 {@code Map.of("data", Map.of("status", true))} → 恒 {"data":{"status":true}}，**无 code/msg 键**。
 * status=true 表示同步分页查询与逐页任务入队已完成，不代表聚水潭侧上传完成。
 * 副作用：{@code JushuitanUploadItemsOrchestratorService.run} 同步分页（每页 100）查询，
 * 每非空页 → {@code UploadItemsToJushuitanJobDispatchPublisherImpl} → DispatchFacade.dispatchJob(UPLOAD_ITEMS_TO_JUSHUITAN,
 * {company_id,item_ids,distributor_id,item_type}, ASYNC/REDIS/slow 队列/平台默认重试)；
 * 增量模式（无 item_id）完成后写 Redis 游标 JushuitanLastUploadTime:sha1(companyId)=当前 Unix 秒；
 * 类级 @ShopLog 于非 GET 完成后写操作员日志。
 */
@Schema(name = "GoodsJushuitanItemsUploadSuccess", description = "上传任务受理成功（恒 {data:{status:true}}，无 code/msg）")
public class GoodsJushuitanItemsUploadSuccessDoc {

	@Schema(description = "受理结果")
	public GoodsJushuitanItemsUploadDataDoc data;

	@Schema(name = "GoodsJushuitanItemsUploadData")
	public static class GoodsJushuitanItemsUploadDataDoc {

		@Schema(description = "固定 true（分页入队完成；聚水潭侧异步上传）", example = "true")
		public Boolean status;
	}
}