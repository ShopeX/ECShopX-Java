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

package cn.shopex.ecshopx.espier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；删除街道社区成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * SubdistrictController.delete）。data 恒 1 键 status=true（boolean）。
 * 证据：{@code SubdistrictApplicationService.delete}（**无 @Transactional**）：
 * id 经 parseLongOrNull（非法 → rowId=-1，匹配不到任何行，幂等）；
 * JWT operator_type=distributor：行不存在 → 422「数据不存在」；从行 distributor_id 列表宽松移除 query distributor_id，
 * 剩余非空 → UPDATE 编码列表（affected=0 → 422「未查询到更新数据」），剩余为空 → DELETE 本行 + 子行（parent_id=id）；
 * 其它 operator_type：直接 DELETE 本行 + 子行（无存在性检查，幂等）。
 * 收尾：Redis DEL 键 "subdistrict"（espierStringRedisTemplate）。
 * @Activated(routeAlias="espier.subdistrict.delete")。
 */
@Schema(name = "EspierSubdistrictDeleteSuccessEnvelope")
public class EspierSubdistrictDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "操作结果（恒 1 键 status）")
	public EspierSubdistrictDeleteDataDoc data;

	@Schema(name = "EspierSubdistrictDeleteData")
	public static class EspierSubdistrictDeleteDataDoc {

		@Schema(description = "操作是否成功（固定 true；非 distributor 操作员无匹配行也幂等 true）", example = "true")
		public Boolean status;
	}
}