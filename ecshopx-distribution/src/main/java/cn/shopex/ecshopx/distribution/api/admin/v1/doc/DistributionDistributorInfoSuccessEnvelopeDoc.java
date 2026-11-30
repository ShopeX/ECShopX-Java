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
 * 仅 OpenAPI 文档；获取指定店铺信息成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * DistributorController:816）。data 即店铺详情行：基础门店行（DistributionAdminListRow，89 键）+ 附加键（DistributionDistributorInfoExtra）allOf 组合。
 * 店铺无法解析 → ResourceException「请选择店铺」→ 控制器捕获写出 plain Dingo {data:{message:请选择店铺,status_code:422}}（无 code/msg 外层）。
 * 只读查询。@Activated(routeAlias="distributor.info")。
 */
@Schema(name = "DistributionDistributorInfoSuccessEnvelope")
public class DistributionDistributorInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "店铺详情行（基础门店行 89 键 + 附加键 allOf 组合）",
			allOf = {DistributionAdminListRowDoc.class, DistributionDistributorInfoExtraDoc.class})
	public Object data;
}