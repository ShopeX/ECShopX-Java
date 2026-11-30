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

package cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新员工内购活动成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * ActivityController:567）。data 即更新后的活动行（复用 ActivityCreateRow，多分支联合；toResponseMap）。
 * 副作用（@Transactional）：更新 employee_purchase_activities + 企业关联/配置。历史活动不支持改购买方式；购买方式创建后不可修改。
 * @Activated(routeAlias="employeepurchase.activity.update")。
 */
@Schema(name = "ActivityUpdateSuccessEnvelope")
public class ActivityUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后的活动行（多分支联合）")
	public ActivityCreateRowDoc data;
}