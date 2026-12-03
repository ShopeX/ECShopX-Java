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
 * 仅 OpenAPI 文档；结束拼团成功信封（标准 ApiResult，PromotionGroupsActivityFinishWritesService.applyFinishWrites）。
 * data = 内存实体（end_time=now-1、updated=now）经 assembler.toRow → **恒 24 键（无 goods）**，见 PromotionsGroupsUpdateRow。
 * show_status 恒 noend、remaining_time=last_seconds=0；items 为清理前 rel_goods 快照。
 * 副作用（@Transactional）：UPDATE 活动 end_time=now-1/updated=now（**不过滤 disabled、不校验活动状态，可重复结束**）；
 * DELETE promotions_items_tag(single_group)；UPDATE 全部团 end_time=now-1/updated=now（**不改 team_status**）；
 * DELETE rel_goods + Redis DEL group_item_store 键。事务外：全公司扫描 team_status=1 且 end_time≤now 的团 →
 * teamFail（team_status=3）+ 逐成员 ASYNC Redis default 队列 job:116 RefundByOrderUpdateOrderStatus（延迟 5s，order_type=service_groups/normal_groups，异常吞掉）；
 * + job:138 SalespersonItemsShelvesJob（group）。PUT 触发 @ShopLog。@Activated(routeAlias="promotions.groups.finish")。
 */
@Schema(name = "PromotionsGroupsFinishSuccessEnvelope")
public class PromotionsGroupsFinishSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结束后活动行（恒 24 键；end_time=now-1、show_status=noend、remaining_time=0）")
	public PromotionsGroupsUpdateRowDoc data;
}