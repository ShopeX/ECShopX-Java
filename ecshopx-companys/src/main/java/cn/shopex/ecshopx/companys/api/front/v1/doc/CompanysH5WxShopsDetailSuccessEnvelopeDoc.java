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


package cn.shopex.ecshopx.companys.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 门店详情成功响应（**非标准 ApiResult：仅 {data:...}**）。类级 @FrontNoAuth（security=[]）；**不校验 H5_COMPANY_ID/shop_ids 白名单（与 admin 详情不同）**。只读。
 */
@Schema(name = "CompanysH5WxShopsDetailSuccessEnvelope")
public class CompanysH5WxShopsDetailSuccessEnvelopeDoc {

	@Schema(description = "详情（32 键上限或 resource_id=null 形态）")
	public CompanysH5WxShopsDetailDataDoc data;
}
