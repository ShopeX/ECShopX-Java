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
 * 仅 OpenAPI 文档；编辑会员签到活动成功信封（标准 ApiResult，updateActivity → getActivity 回读）。
 * data 恒 8 键（**config_version=旧值+1**，tiers 为新写入行 ASC），复用 PromotionsMemberSigninActivityCreateRow。
 * 副作用（@Transactional）：UPDATE 活动（name/begin/end/config_version+1/updated=now，WHERE 含 config_version 乐观锁）+
 * DELETE 全部旧阶梯 + INSERT 新阶梯；无异步任务。PUT 触发 @ShopLog。@Activated(routeAlias="promotions.member_signin.activities.update")。
 */
@Schema(name = "PromotionsMemberSigninActivityUpdateSuccessEnvelope")
public class PromotionsMemberSigninActivityUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后活动行（恒 8 键；config_version+1、tiers 重建）")
	public PromotionsMemberSigninActivityCreateSuccessEnvelopeDoc.PromotionsMemberSigninActivityCreateRowDoc data;
}