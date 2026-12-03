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
 * 仅 OpenAPI 文档；更新拼团成功信封（标准 ApiResult，PromotionGroupsActivityUpdateWritesService.applyUpdateWrites）。
 * data = 重查 DB 行经 PromotionGroupsActivityAdminRowAssembler.toRow → **恒 24 键（无 goods 键，与详情 25 键不同）**，见 PromotionsGroupsUpdateRow。
 * act_name/pics/share_desc 已写多语言表（请求 langTag 语种）；返回行不做多语言覆盖（DB 原值）。
 * 副作用（@Transactional）：UPDATE 活动行 + rel_goods（进行中仅改价/库存，未开始整组替换）+ Redis SET group_item_store:{actId}:{itemId}、DEL legacy 键；
 * ASYNC Redis slow 队列 job:143 SavePromotionItemTag（tag_type=single_group、价格元 map）+ default 队列 job:138 SalespersonItemsShelvesJob（activityType=group）；
 * AFTER_COMMIT 事件监听器仅日志占位。PUT 触发 @ShopLog。@Activated(routeAlias="promotions.groups.update")。
 */
@Schema(name = "PromotionsGroupsUpdateSuccessEnvelope")
public class PromotionsGroupsUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后活动行（恒 24 键；无 goods；items 恒非空）")
	public PromotionsGroupsUpdateRowDoc data;
}