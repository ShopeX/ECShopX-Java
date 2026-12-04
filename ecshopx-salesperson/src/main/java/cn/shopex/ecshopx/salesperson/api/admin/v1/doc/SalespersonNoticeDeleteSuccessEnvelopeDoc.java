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
 * 仅 OpenAPI 文档；删除导购员通知成功信封（**非 ApiResult：控制器直接返回 {"data":{"success":bool}}，无 code/msg 键**）。
 * success=true 已软删（is_delete=1）；**false=查无/UPDATE 0 行（不报错）**。
 * 副作用：UPDATE salesperson_notice SET is_delete=1（notice_id+company；**不写 updated；无 @Transactional**）。DELETE 触发 @ShopLog。
 * @Activated(routeAlias="salesperson.notice.delete")。
 */
@Schema(name = "SalespersonNoticeDeleteSuccessEnvelope")
public class SalespersonNoticeDeleteSuccessEnvelopeDoc {

	@Schema(description = "结果（恒 1 键）")
	public SalespersonNoticeDeleteDataDoc data;

	@Schema(name = "SalespersonNoticeDeleteData")
	public static class SalespersonNoticeDeleteDataDoc {

		@Schema(description = "true=已软删；false=查无/0 行", example = "true")
		public Boolean success;
	}
}
