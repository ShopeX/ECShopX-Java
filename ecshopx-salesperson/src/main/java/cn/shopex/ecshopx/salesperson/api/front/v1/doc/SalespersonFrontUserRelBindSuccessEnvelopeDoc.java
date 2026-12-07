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

package cn.shopex.ecshopx.salesperson.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；绑定用户导购关系成功信封（salesperson front
 * SalespersonController.bindUserSalespersonRelationship → BindUserSalespersonRelationshipService）。
 *
 * <p>**外层不是标准 ApiResult**：返回 {@code Map.of("data", …)} —— **只有 data，无 code/msg**；
 * data 恒 **1 键 success（布尔）**。
 *
 * <p>**success=false 且不报错**：该会员在本公司**已存在任意 is_bind=true 的关系**（含已绑定同一导购）
 * → 短路返回，**不做任何写库**。
 *
 * <p>否则先把该会员全部关系置 is_bind=false，再对目标导购 UPDATE 或 INSERT 绑定行，
 * success = 影响行数 &gt;0。
 *
 * <p>**副作用（@Transactional rollbackFor=Exception）**：UPDATE work_wechat_rel 批量解绑 +
 * UPDATE/INSERT 目标绑定行（新建时 is_friend=false、bound_time=当前秒、unionid 取 claims）。
 */
@Schema(
		name = "SalespersonFrontUserRelBindSuccessEnvelope",
		description = "绑定用户导购关系成功信封（**外层只有 data**；data 恒 success，已绑定时 false 且不写库）")
public class SalespersonFrontUserRelBindSuccessEnvelopeDoc {

	@Schema(description = "绑定结果（恒 1 键）")
	public SalespersonFrontUserRelBindDataDoc data;

	@Schema(name = "SalespersonFrontUserRelBindData")
	public static class SalespersonFrontUserRelBindDataDoc {

		@Schema(
				description = "是否绑定成功：**已有任意绑定关系 → false 且短路不写库**；否则为绑定写入影响行数 >0",
				example = "true")
		public Boolean success;
	}
}