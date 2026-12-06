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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 绑定导购业务失败信封（**HTTP 仍 200**，MembersFrontV1ExceptionAdvice.handleResourceException：
 * ResourceException 无 fieldErrors/embedded 码 → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 固定文案（WxappBindSalespersonService.bindSalesperson）：
 * 导购员工编号不能为空（work_userid 缺失/空白）；未查询到更新数据（并发下 is_bind 更新影响 0 行）。
 * **软失败（导购不存在/已与当前导购员绑定）不走本信封**，返回 200 data={status:false,msg}。
 * 鉴权失败 → 真实 401/403（MembersFrontUnauthorizedDingoEnvelope / MembersFrontDisabled403Envelope）。
 */
@Schema(
		name = "MembersFrontBindSalespersonBizFailEnvelope",
		description = "绑定导购业务失败信封（HTTP 200，data.status_code=422）")
public class MembersFrontBindSalespersonBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontBindSalespersonBizFailDataDoc data;

	@Schema(name = "MembersFrontBindSalespersonBizFailData")
	public static class MembersFrontBindSalespersonBizFailDataDoc {

		@Schema(description = "错误文案（导购员工编号不能为空 / 未查询到更新数据）", example = "导购员工编号不能为空")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
