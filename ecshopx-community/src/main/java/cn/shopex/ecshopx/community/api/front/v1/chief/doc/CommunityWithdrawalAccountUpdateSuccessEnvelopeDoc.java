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


package cn.shopex.ecshopx.community.api.front.v1.chief.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新提现账户成功信封（标准 ApiResult；data 恒 {status:true}）。
 * **全空/全 0 提交也返回 true（不访问 DB）**；副作用：UPDATE community_chief 提供的 truthy 字段（trim）+ updated_at；**仅按 chief_id 条件（无 company_id 二次校验，但 chiefId 来自本租户解析）**。
 */
@Schema(name = "CommunityWithdrawalAccountUpdateSuccessEnvelope")
public class CommunityWithdrawalAccountUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "恒 {status:true}")
	public CommunityWithdrawalAccountUpdateDataDoc data;
}
