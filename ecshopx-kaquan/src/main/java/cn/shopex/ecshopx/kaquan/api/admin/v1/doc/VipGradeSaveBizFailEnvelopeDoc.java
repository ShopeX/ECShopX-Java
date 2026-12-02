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
 * 仅 OpenAPI 文档；保存付费会员等级卡业务失败包装信封（**HTTP 仍 200**）。
 * 证据：{@code VipGradeCreateService} ResourceException——该等级下仍有会员，无法删除（vip_grade_rel_user 计数>0）/
 * 要更新的等级不存在 / 等级保存失败（insert 后无有效 ID）/ JSON 序列化失败消息；经 {@code GlobalExceptionHandler}
 * 类级 @DingoResponse(resource=DINGO) → {"data":{message,status_code:422}}（无嵌入码缺省 422，无 errors 键）。
 */
@Schema(
		name = "VipGradeSaveBizFailEnvelope",
		description = "业务失败包装信封（HTTP 200，data.status_code=422；全局 Dingo resource=DINGO）")
public class VipGradeSaveBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public VipGradeSaveBizFailDataDoc data;

	@Schema(name = "VipGradeSaveBizFailData")
	public static class VipGradeSaveBizFailDataDoc {

		@Schema(
				description = "错误文案：该等级下仍有会员，无法删除 / 要更新的等级不存在 / 等级保存失败 / JSON 序列化失败消息",
				example = "该等级下仍有会员，无法删除")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}