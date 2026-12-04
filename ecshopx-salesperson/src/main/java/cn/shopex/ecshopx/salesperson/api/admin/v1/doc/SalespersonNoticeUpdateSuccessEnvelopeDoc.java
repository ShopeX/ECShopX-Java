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
 * 仅 OpenAPI 文档；修改导购员通知成功信封（**非 ApiResult：控制器直接返回 {"data":{"success":bool}}，无 code/msg 键**）。
 * success=true 已更新；**false=查无/UPDATE 0 行（不报错）**。
 * 副作用：UPDATE salesperson_notice SET title/content（notice_id+company；entity patch 非 null 字段；**无 @Transactional**）。PUT 触发 @ShopLog。
 * @Activated(routeAlias="salesperson.notice.update")。
 */
@Schema(name = "SalespersonNoticeUpdateSuccessEnvelope")
public class SalespersonNoticeUpdateSuccessEnvelopeDoc {

	@Schema(description = "结果（恒 1 键）")
	public SalespersonNoticeUpdateDataDoc data;

	@Schema(name = "SalespersonNoticeUpdateData")
	public static class SalespersonNoticeUpdateDataDoc {

		@Schema(description = "true=已更新；false=查无/0 行", example = "true")
		public Boolean success;
	}
}
