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
 * 仅 OpenAPI 文档；添加导购员通知成功信封（**非 ApiResult：控制器直接返回 {"data":{"result":bool}}，无 code/msg 键**）。
 * result=true INSERT 成功（status=1、notice_type=2、created=updated=now；**无 @Transactional**）；false=insert 0 行。POST 触发 @ShopLog。
 * @Activated(routeAlias="salesperson.notice.add")。
 */
@Schema(name = "SalespersonNoticeAddSuccessEnvelope")
public class SalespersonNoticeAddSuccessEnvelopeDoc {

	@Schema(description = "结果（恒 1 键）")
	public SalespersonNoticeAddDataDoc data;

	@Schema(name = "SalespersonNoticeAddData")
	public static class SalespersonNoticeAddDataDoc {

		@Schema(description = "true=已新增", example = "true")
		public Boolean result;
	}
}
