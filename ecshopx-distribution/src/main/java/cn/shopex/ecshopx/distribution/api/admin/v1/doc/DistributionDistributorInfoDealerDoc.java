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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；店铺详情 dealer 段（DistributorInfoQueryHandlerImpl.applyDealerSection:147-150）。
 * 仅 dealer_id&gt;0 且经销商详情非空时出现，恒 2 键 operator_id/username；同时 is_rel_dealer=true。
 */
@Schema(name = "DistributionDistributorInfoDealer", description = "关联经销商（恒 2 键，条件出现）")
public class DistributionDistributorInfoDealerDoc {

	@Schema(description = "经销商操作员 ID", example = "1")
	public Long operator_id;

	@Schema(description = "经销商用户名", example = "dealer01")
	public String username;
}