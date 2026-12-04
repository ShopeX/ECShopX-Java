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
 * 仅 OpenAPI 文档；发送导购员通知成功信封（**非 ApiResult：控制器直接返回 {"data":{"status":true}}，无 code/msg 键**）。
 * 副作用（@Transactional）：UPDATE 通知（all_distributor=1/0、distributor_id=ID JSON、last_sent_time=now、**status=2 已发送**；查无 0 行不报错）
 * + 全删重建 salesperson_notice_log（每店铺一行）+ 全删 salesperson_rel_notice（已读关系清空）。POST 触发 @ShopLog。
 * @Activated(routeAlias="salesperson.notice.send")。
 */
@Schema(name = "SalespersonNoticeSendSuccessEnvelope")
public class SalespersonNoticeSendSuccessEnvelopeDoc {

	@Schema(description = "结果（恒 1 键）")
	public SalespersonNoticeSendDataDoc data;

	@Schema(name = "SalespersonNoticeSendData")
	public static class SalespersonNoticeSendDataDoc {

		@Schema(description = "发送成功，恒 true", example = "true")
		public Boolean status;
	}
}
