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


package cn.shopex.ecshopx.salesperson.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；撤回导购员通知成功信封（**非 ApiResult：控制器直接返回 {"data":{"stauts":true}}，无 code/msg 键；
 * **响应键源码拼写原样 stauts（typo）**）。副作用（@Transactional）：UPDATE 通知（distributor_id=逗号、**status=3 已撤回**；0 行不报错）
 * + 全删 notice_log + 全删 rel_notice。POST 触发 @ShopLog。@Activated(routeAlias="salesperson.notice.withdraw")。
 */
@Schema(name = "SalespersonNoticeWithdrawSuccessEnvelope")
public class SalespersonNoticeWithdrawSuccessEnvelopeDoc {

	@Schema(description = "结果（恒 1 键，**键名 stauts 源码原样**）")
	public SalespersonNoticeWithdrawDataDoc data;

	@Schema(name = "SalespersonNoticeWithdrawData")
	public static class SalespersonNoticeWithdrawDataDoc {

		@Schema(description = "撤回成功，恒 true（**键名 stauts，源码拼写原样**）", example = "true")
		public Boolean stauts;
	}
}
