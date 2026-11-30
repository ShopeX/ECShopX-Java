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
 * 仅 OpenAPI 文档；获取员工内购活动详情成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * ActivityController:487）。data 即活动详情行（ActivityInfoRow，多分支联合）。
 * activityId 空白/非数字/不存在 → 422「活动不存在」。只读查询。@Activated(routeAlias="employeepurchase.activity.info")。
 */
@Schema(name = "ActivityInfoSuccessEnvelope")
public class ActivityInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "活动详情行（多分支联合）")
	public ActivityInfoRowDoc data;
}