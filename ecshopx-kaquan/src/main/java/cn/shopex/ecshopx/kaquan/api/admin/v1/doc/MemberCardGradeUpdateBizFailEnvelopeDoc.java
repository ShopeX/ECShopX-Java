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
 * 仅 OpenAPI 文档；更新会员卡等级业务失败包装信封（**HTTP 仍 200**）。
 * 证据：{@code MemberCardGradeUpdateService} ResourceException——要删除的等级不存在或已变更 / 要更新的等级不存在（含非本公司）/
 * 等级保存失败（写入后无有效 grade_id）/ JSON 序列化失败消息；经 {@code GlobalExceptionHandler} 类级 @DingoResponse(resource=DINGO)
 * → {"data":{message,status_code:422}}（无嵌入码缺省 422，无 errors 键；事务回滚）。
 */
@Schema(
		name = "MemberCardGradeUpdateBizFailEnvelope",
		description = "业务失败包装信封（HTTP 200，data.status_code=422；全局 Dingo resource=DINGO）")
public class MemberCardGradeUpdateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MemberCardGradeUpdateBizFailDataDoc data;

	@Schema(name = "MemberCardGradeUpdateBizFailData")
	public static class MemberCardGradeUpdateBizFailDataDoc {

		@Schema(
				description = "错误文案：要删除的等级不存在或已变更 / 要更新的等级不存在 / 等级保存失败 / JSON 序列化失败消息",
				example = "要更新的等级不存在")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}