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
 * 仅 OpenAPI 文档；编辑会员任务成功信封（标准 ApiResult，MemberTaskSaveService.toSaveResponse）。
 * data 恒 8 键（复用 PromotionsMemberTaskSaveData；**config_version=旧值+1、display_status 恒 draft**）。
 * 副作用（@Transactional）：UPDATE member_task 全量业务列 + config_version+1 + updated=now（WHERE 含 config_version 乐观锁）；
 * 类型列不改；无异步任务。PUT 触发 @ShopLog。@Activated(routeAlias="promotions.member_task.update.put")。
 */
@Schema(name = "PromotionsMemberTaskUpdateSuccessEnvelope")
public class PromotionsMemberTaskUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新结果（恒 8 键；config_version+1、draft）")
	public PromotionsMemberTaskCreateSuccessEnvelopeDoc.PromotionsMemberTaskSaveDataDoc data;
}