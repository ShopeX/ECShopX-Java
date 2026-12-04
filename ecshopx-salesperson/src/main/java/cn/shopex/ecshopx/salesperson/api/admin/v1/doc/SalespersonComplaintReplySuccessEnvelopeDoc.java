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
 * 仅 OpenAPI 文档；回复导购员客诉成功信封（**非 ApiResult：控制器直接返回 {"data":row}，无 code/msg 键**）。
 * data=重查行 21 键（复用列表行 schema；**reply_content 为历史回复 JSON 数组字符串**，元素 5 键：
 * reply_operator_id/reply_operator_name/reply_operator_mobile/reply_time/reply_content；reply_status=1、reply_time/updated=now）。
 * 副作用（@Transactional）：UPDATE 客诉行（历史 JSON 追加本次回复；0 行/重查消失 → 422「未查询到更新数据」）。POST 触发 @ShopLog。
 * @Activated(routeAlias="distribution.salesmancustomercomplaints.reply")。
 */
@Schema(name = "SalespersonComplaintReplySuccessEnvelope")
public class SalespersonComplaintReplySuccessEnvelopeDoc {

	@Schema(description = "更新后客诉行（21 键；reply_content 为历史回复 JSON 数组字符串）")
	public SalespersonComplaintListRowDoc data;
}
