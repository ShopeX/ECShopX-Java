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
 * 仅 OpenAPI 文档；更新限购成功信封（标准 ApiResult，LimitPromotionUpdateWritesService.applyUpdateWrites）。
 * data = 重查 DB 行经 buildResponseMap → **恒 19 键（同创建返回形态）**，复用 PromotionsLimitCreateRow。
 * global：error_desc=""/total_item_num=0/valid_item_num=0 清零，商品行全删重建（items 为新写入行）；
 * shop/goods_import：不清零、items []（不重建商品行），shop 另同步全部商品行起止时间。
 * 副作用（@Transactional writes + 外层 shop 补充写）：UPDATE promotions_limit 主列 + 多语言 limit_name UPSERT +
 * DELETE/INSERT limit_category + global 全删重建 promotions_limit_item + shop DELETE 平台行/UPDATE 全部行时间；
 * 跨活动冲突校验失败 422 回滚（writes 内）。无异步任务。PUT 触发 @ShopLog。@Activated(routeAlias="promotions.limit.update")。
 */
@Schema(name = "PromotionsLimitUpdateSuccessEnvelope")
public class PromotionsLimitUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新结果行（恒 19 键；global items 为重建行，shop/goods_import items []）")
	public PromotionsLimitCreateRowDoc data;
}