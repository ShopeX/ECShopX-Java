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
 * 仅 OpenAPI 文档；设置默认门店成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * DistributorController:1881）。data 恒 1 键 status=true。
 * 副作用（{@code DistributorDefaultSetService.setDefaultDistributor}，@Transactional）：先清空公司主店铺 is_default，
 * 再置目标店铺 is_default=1（店铺不存在/无权限 → ResourceException → 控制器转 200 {data:{message:distributor_id=X的店铺不存在,status_code:422}}）；
 * 成功后写操作日志（{@code operatorLogsWriteService.addLogs}，log_type=operator，operator_name=设置默认门店）。
 */
@Schema(name = "DistributionDefaultSetSuccessEnvelope")
public class DistributionDefaultSetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "设置结果（恒 1 键）")
	public DistributionDefaultSetDataDoc data;

	@Schema(name = "DistributionDefaultSetData")
	public static class DistributionDefaultSetDataDoc {

		@Schema(description = "固定 true", example = "true")
		public Boolean status;
	}
}