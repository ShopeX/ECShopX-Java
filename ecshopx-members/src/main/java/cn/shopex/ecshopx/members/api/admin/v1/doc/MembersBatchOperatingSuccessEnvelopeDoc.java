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

package cn.shopex.ecshopx.members.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；批量操作会员成功信封（**标准 ApiResult**，{@code ApiResult.ok({status,msg})}，
 * ExportDataController.batchProcessMemberData:141-142）。data 恒 2 键 status=true + msg（三态文案）。
 * 证据：{@code AdminMemberBatchOperatingService.batchProcessMemberData}（:97-209）：
 * ≤100 同步执行 → msg「已经处理成功」；>100 分片入队 → msg「由于数据较多，已经加入队列处理」；
 * give_coupon 标签交集空 → msg「根据标签未找到符合条件的会员」；vip_delay filter=expired → 「已经处理成功」。
 * 副作用：同步逐会员执行动作（关联标签/发券/短信/延期/设等级）或异步分片队列；@ShopLog 写操作员日志。
 * @Activated(routeAlias="member.batch.operating")。
 */
@Schema(name = "MembersBatchOperatingSuccessEnvelope")
public class MembersBatchOperatingSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "操作结果（恒 2 键 status + msg）")
	public MembersBatchOperatingDataDoc data;

	@Schema(name = "MembersBatchOperatingData")
	public static class MembersBatchOperatingDataDoc {

		@Schema(description = "操作是否成功（固定 true）", example = "true")
		public Boolean status;

		@Schema(description = "结果文案：已经处理成功 / 由于数据较多，已经加入队列处理 / 根据标签未找到符合条件的会员",
				example = "已经处理成功")
		public String msg;
	}
}