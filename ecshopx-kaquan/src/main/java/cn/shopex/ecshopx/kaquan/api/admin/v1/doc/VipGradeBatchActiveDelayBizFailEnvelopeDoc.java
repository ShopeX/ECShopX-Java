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
 * 仅 OpenAPI 文档；批量主动延期付费会员业务失败包装信封（**HTTP 仍 200**）。
 * 证据：ResourceException——无效会员卡等级（company_id+vip_grade_id 查无）/ 没有该会员卡 / 会员卡已禁用（逐用户延期时）/
 * 同步事务内其他异常包装为 ResourceException(e.getMessage())；经 {@code GlobalExceptionHandler} 类级 @DingoResponse(resource=DINGO)
 * → {"data":{message,status_code:422}}（无嵌入码缺省 422，无 errors 键；同步事务回滚）。
 */
@Schema(
		name = "VipGradeBatchActiveDelayBizFailEnvelope",
		description = "业务失败包装信封（HTTP 200，data.status_code=422；全局 Dingo resource=DINGO）")
public class VipGradeBatchActiveDelayBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public VipGradeBatchActiveDelayBizFailDataDoc data;

	@Schema(name = "VipGradeBatchActiveDelayBizFailData")
	public static class VipGradeBatchActiveDelayBizFailDataDoc {

		@Schema(
				description = "错误文案：无效会员卡等级 / 没有该会员卡 / 会员卡已禁用 / 同步事务内异常消息",
				example = "无效会员卡等级")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}