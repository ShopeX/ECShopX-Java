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
 * 仅 OpenAPI 文档；H5 绑定导购 200 信封（标准 ApiResult，front MembersController.bindSalesperson）。
 * 证据：{@code WxappBindSalespersonService.bindSalesperson}——
 * **双形态**：绑定成功 data={status:true}（1 键）；软失败 data={status:false,msg:"..."}（2 键，
 * softFail 固定文案：导购不存在（lookup 空/salesperson_id 非法或 ≤0）/ 已与当前导购员绑定（is_bind=true 行已存在））。
 * work_userid 空与并发更新 0 行走 ResourceException → HTTP 200 嵌入 422（见 MembersFrontBindSalespersonBizFailEnvelope）。
 * 副作用：work_wechat_rel 插入或 is_bind 置 true；job:194 异步 Redis slow 队列（消费侧营销中心绑定/数云 CRM 同步）。
 */
@Schema(name = "MembersFrontBindSalespersonSuccessEnvelope")
public class MembersFrontBindSalespersonSuccessEnvelopeDoc {

	@Schema(description = "业务码，固定 200（软失败也为 200）", example = "200")
	public Integer code;

	@Schema(description = "提示文案，固定 success", example = "success")
	public String msg;

	@Schema(description = "绑定结果（成功 1 键 / 软失败 2 键）")
	public MembersFrontBindSalespersonDataDoc data;

	@Schema(name = "MembersFrontBindSalespersonData")
	public static class MembersFrontBindSalespersonDataDoc {

		@Schema(description = "绑定结果：true=绑定成功；false=软失败（见 msg）", example = "true")
		public Boolean status;

		@Schema(description = "软失败文案（仅 status=false 时出现：导购不存在 / 已与当前导购员绑定；成功时无此键）",
				example = "导购不存在")
		public String msg;
	}
}
