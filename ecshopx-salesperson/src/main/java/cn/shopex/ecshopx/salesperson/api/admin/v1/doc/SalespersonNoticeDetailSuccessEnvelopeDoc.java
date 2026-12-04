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
 * 仅 OpenAPI 文档；导购员通知详情成功信封（**非 ApiResult：控制器直接返回 {"data":inner}，无 code/msg 键**）。
 * data 四形态：命中 with_log=0 → 14 键；命中 with_log≠0 → 15 键（distributors）；
 * **查无 with_log=0 → []；查无 with_log≠0 → {distributors:[]}**。只读；GET 不触发 @ShopLog。
 * @Activated(routeAlias="salesperson.notice.info")。
 */
@Schema(name = "SalespersonNoticeDetailSuccessEnvelope")
public class SalespersonNoticeDetailSuccessEnvelopeDoc {

	@Schema(description = "详情（14/15 键）或空形态（[] / {distributors:[]}）",
			oneOf = {SalespersonNoticeDetailRowDoc.class, java.util.List.class})
	public Object data;
}
