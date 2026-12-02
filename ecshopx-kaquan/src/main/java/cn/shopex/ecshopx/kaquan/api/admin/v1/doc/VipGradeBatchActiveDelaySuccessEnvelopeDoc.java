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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；批量主动延期付费会员成功信封（标准 ApiResult，VipGradeController.batchReceiveMemberCard）。
 * data 固定 {status:true}——含无操作（filter 非 expired/users、users 空/非数组）与异步任务已入队（expired>50）情形。
 * 副作用：同步分支事务内逐用户插入 vip_grade_order（price=0、DONE、source_type=admin）+ 会员等级关系 + Redis Set；
 * expired>50 派发 job:193:KaquanBundle\Jobs\batchReceiveMemberCard 异步任务（单事务全量分页延期）；类级 @ShopLog 写操作员日志。
 */
@Schema(name = "VipGradeBatchActiveDelaySuccessEnvelope")
public class VipGradeBatchActiveDelaySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "批量延期结果")
	public VipGradeBatchActiveDelayDataDoc data;

	@Schema(name = "VipGradeBatchActiveDelayData")
	public static class VipGradeBatchActiveDelayDataDoc {

		@Schema(description = "固定 true（含无操作与异步入队情形）", example = "true")
		public Boolean status;
	}
}